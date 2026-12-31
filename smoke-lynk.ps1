#requires -Version 5.1
$ErrorActionPreference = "Stop"

$baseUrl = "http://localhost:8080"
$runSuffix = [Guid]::NewGuid().ToString("N").Substring(0, 12)
$runId = "lynk-smoke-$runSuffix"
$usernamePrefix = "lynk_smoke_$runSuffix"
$failure = $null

function Invoke-JsonCurl {
    param(
        [Parameter(Mandatory = $true)][string]$Method,
        [Parameter(Mandatory = $true)][string]$Path,
        [string]$Token = "",
        [AllowNull()][string]$BodyJson = $null
    )

    $tmpBody = [System.IO.Path]::GetTempFileName()
    $tmpOut = [System.IO.Path]::GetTempFileName()
    try {
        $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
        if ($null -ne $BodyJson) {
            [System.IO.File]::WriteAllText($tmpBody, $BodyJson, $utf8NoBom)
        }

        $curlArgs = @(
            "-sS", "-o", $tmpOut, "-w", "%{http_code}",
            "-X", $Method, "$baseUrl$Path",
            "-H", "Accept: application/json",
            "-H", "Content-Type: application/json; charset=utf-8"
        )
        if (-not [string]::IsNullOrWhiteSpace($Token)) {
            $curlArgs += @("-H", "Authorization: Bearer $Token")
        }
        if ($null -ne $BodyJson) {
            $curlArgs += @("--data-binary", "@$tmpBody")
        }

        $statusCode = & curl.exe @curlArgs
        if ($LASTEXITCODE -ne 0) {
            throw "curl failed for $Method $Path with exit code $LASTEXITCODE"
        }
        $responseBody = [System.IO.File]::ReadAllText($tmpOut, [System.Text.Encoding]::UTF8)
        return [PSCustomObject]@{
            Code = [int]$statusCode
            Body = $responseBody
        }
    } finally {
        Remove-Item -LiteralPath $tmpBody, $tmpOut -Force -ErrorAction SilentlyContinue
    }
}

function Assert-Status {
    param(
        [Parameter(Mandatory = $true)]$Response,
        [Parameter(Mandatory = $true)][int]$Expected,
        [Parameter(Mandatory = $true)][string]$Label
    )
    if ($Response.Code -ne $Expected) {
        throw "$Label expected HTTP $Expected but got HTTP $($Response.Code). Body: $($Response.Body)"
    }
    Write-Host "PASS $Label -> HTTP $Expected"
}

function Convert-ResponseJson {
    param([Parameter(Mandatory = $true)]$Response, [Parameter(Mandatory = $true)][string]$Label)
    try {
        return ($Response.Body | ConvertFrom-Json)
    } catch {
        throw "$Label returned invalid JSON: $($Response.Body)"
    }
}

function Read-PostgresContainerValue {
    param([Parameter(Mandatory = $true)][string]$Name)
    $value = & docker.exe exec lynk-postgres printenv $Name 2>$null
    if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrWhiteSpace(($value -join ""))) {
        throw "Could not read $Name from the running lynk-postgres container"
    }
    return ([string]($value -join "`n")).Trim()
}

function Invoke-SmokeCleanup {
    $envFile = Join-Path $PSScriptRoot ".env"
    $dockerArgs = @("compose")
    if (Test-Path -LiteralPath $envFile) {
        $dockerArgs += @("--env-file", $envFile)
    }

    $addedEnvironment = @()
    try {
        if (-not (Test-Path -LiteralPath $envFile)) {
            foreach ($name in @("POSTGRES_DB", "POSTGRES_USER", "POSTGRES_PASSWORD")) {
                if ([string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($name, "Process"))) {
                    $value = Read-PostgresContainerValue $name
                    [Environment]::SetEnvironmentVariable($name, $value, "Process")
                    $addedEnvironment += $name
                }
            }
        }

        # Container-local psql uses the configured DB username and database; no password is placed on its command line.
        $dbUser = Read-PostgresContainerValue "POSTGRES_USER"
        $dbName = Read-PostgresContainerValue "POSTGRES_DB"
        $cleanupSql = @"
DELETE FROM lobby_messages
WHERE sender_id IN (SELECT id FROM users WHERE username LIKE 'lynk_smoke_%' OR email LIKE 'lynk-smoke-%')
   OR lobby_id IN (
       SELECT l.id FROM connect_lobbies l
       JOIN activities a ON a.id = l.activity_id
       WHERE a.title LIKE 'lynk-smoke-%'
          OR a.creator_id IN (SELECT id FROM users WHERE username LIKE 'lynk_smoke_%' OR email LIKE 'lynk-smoke-%')
   );
DELETE FROM activity_participants
WHERE user_id IN (SELECT id FROM users WHERE username LIKE 'lynk_smoke_%' OR email LIKE 'lynk-smoke-%')
   OR activity_id IN (
       SELECT id FROM activities
       WHERE title LIKE 'lynk-smoke-%'
          OR creator_id IN (SELECT id FROM users WHERE username LIKE 'lynk_smoke_%' OR email LIKE 'lynk-smoke-%')
   );
DELETE FROM activities
WHERE title LIKE 'lynk-smoke-%'
   OR creator_id IN (SELECT id FROM users WHERE username LIKE 'lynk_smoke_%' OR email LIKE 'lynk-smoke-%');
DELETE FROM profiles
WHERE user_id IN (SELECT id FROM users WHERE username LIKE 'lynk_smoke_%' OR email LIKE 'lynk-smoke-%');
DELETE FROM users
WHERE username LIKE 'lynk_smoke_%' OR email LIKE 'lynk-smoke-%';
"@
        $dockerArgs += @(
            "exec", "-T", "postgres", "psql", "-v", "ON_ERROR_STOP=1",
            "-U", $dbUser, "-d", $dbName, "-c", $cleanupSql
        )
        & docker.exe @dockerArgs
        if ($LASTEXITCODE -ne 0) {
            throw "Smoke-row cleanup failed (docker compose exit code $LASTEXITCODE)"
        }
        Write-Host "PASS cleanup of lynk-smoke- / lynk_smoke_ rows via Compose service postgres"
    } finally {
        foreach ($name in $addedEnvironment) {
            [Environment]::SetEnvironmentVariable($name, $null, "Process")
        }
    }
}

Push-Location $PSScriptRoot
try {
    # GET /api/activities is intentionally public. Use /api/friends for the 401 checks.
    $publicActivities = Invoke-JsonCurl "GET" "/api/activities"
    Assert-Status $publicActivities 200 "public activity list"

    $noToken = Invoke-JsonCurl "GET" "/api/friends"
    Assert-Status $noToken 401 "missing bearer token on protected endpoint"
    $invalidToken = Invoke-JsonCurl "GET" "/api/friends" "invalid.token.here"
    Assert-Status $invalidToken 401 "invalid bearer token on protected endpoint"

    $ownerEmail = "$runId-owner@example.com"
    $memberEmail = "$runId-member@example.com"
    $thirdEmail = "$runId-third@example.com"
    $password = "TestPass123!"

    $ownerRegisterBody = [ordered]@{
        email = $ownerEmail
        username = "${usernamePrefix}_owner"
        password = $password
        displayName = "Елица"
    } | ConvertTo-Json -Compress -Depth 8
    $memberRegisterBody = [ordered]@{
        email = $memberEmail
        username = "${usernamePrefix}_member"
        password = $password
        displayName = "MemberTest"
    } | ConvertTo-Json -Compress -Depth 8
    $thirdRegisterBody = [ordered]@{
        email = $thirdEmail
        username = "${usernamePrefix}_third"
        password = $password
        displayName = "ThirdTest"
    } | ConvertTo-Json -Compress -Depth 8

    $ownerRegister = Invoke-JsonCurl "POST" "/api/auth/register" "" $ownerRegisterBody
    Assert-Status $ownerRegister 201 "owner registration"
    $ownerRegistration = Convert-ResponseJson $ownerRegister "owner registration"
    $ownerId = [string]$ownerRegistration.userId
    $ownerRegisterToken = [string]$ownerRegistration.accessToken
    if ([string]::IsNullOrWhiteSpace($ownerId) -or [string]::IsNullOrWhiteSpace($ownerRegisterToken)) {
        throw "Registration response must contain userId and accessToken"
    }

    $memberRegister = Invoke-JsonCurl "POST" "/api/auth/register" "" $memberRegisterBody
    Assert-Status $memberRegister 201 "member registration"
    $memberRegistration = Convert-ResponseJson $memberRegister "member registration"
    $memberToken = [string]$memberRegistration.accessToken
    if ([string]::IsNullOrWhiteSpace($memberToken)) { throw "Member registration response did not contain accessToken" }

    $thirdRegister = Invoke-JsonCurl "POST" "/api/auth/register" "" $thirdRegisterBody
    Assert-Status $thirdRegister 201 "third-user registration"
    $thirdRegistration = Convert-ResponseJson $thirdRegister "third-user registration"
    $thirdToken = [string]$thirdRegistration.accessToken
    if ([string]::IsNullOrWhiteSpace($thirdToken)) { throw "Third-user registration response did not contain accessToken" }

    $loginBody = [ordered]@{ email = $ownerEmail; password = $password } | ConvertTo-Json -Compress -Depth 8
    $ownerLogin = Invoke-JsonCurl "POST" "/api/auth/login" "" $loginBody
    Assert-Status $ownerLogin 200 "owner login"
    $ownerLoginToken = [string](Convert-ResponseJson $ownerLogin "owner login").accessToken
    if ([string]::IsNullOrWhiteSpace($ownerLoginToken)) { throw "Login response did not contain accessToken" }
    $ownerToken = $ownerLoginToken
    if ([string]::IsNullOrWhiteSpace($ownerRegisterToken)) { throw "Registration accessToken unexpectedly empty" }

    $profile = Invoke-JsonCurl "GET" "/api/users/$ownerId" $ownerToken
    Assert-Status $profile 200 "owner profile read"
    $profileObject = Convert-ResponseJson $profile "owner profile read"
    if ($profileObject.displayName -cne "Елица") {
        throw "Cyrillic displayName mismatch: expected Елица, got '$($profileObject.displayName)'"
    }
    Write-Host "PASS UTF-8 profile displayName -> Елица"

    $startTime = [DateTimeOffset]::UtcNow.AddDays(2).ToString("o")
    $activityBody = [ordered]@{
        title = "$runId-activity"
        description = "Smoke test activity"
        category = "Култура"
        locationName = "София, Център"
        startTime = $startTime
        maxParticipants = 2
    } | ConvertTo-Json -Compress -Depth 8
    $createActivity = Invoke-JsonCurl "POST" "/api/activities" $ownerToken $activityBody
    Assert-Status $createActivity 201 "owner creates activity"
    $activity = Convert-ResponseJson $createActivity "activity creation"
    $activityId = [string]$activity.id
    if ([string]::IsNullOrWhiteSpace($activityId)) { throw "Activity creation response did not contain id" }

    $updateBody = [ordered]@{
        title = "$runId-updated"
        description = "Member must not change this activity"
        category = "Култура"
        locationName = "София, Център"
        startTime = $startTime
        maxParticipants = 2
    } | ConvertTo-Json -Compress -Depth 8
    $memberUpdate = Invoke-JsonCurl "PUT" "/api/activities/$activityId" $memberToken $updateBody
    Assert-Status $memberUpdate 403 "member cannot update owner's activity"
    $memberDelete = Invoke-JsonCurl "DELETE" "/api/activities/$activityId" $memberToken
    Assert-Status $memberDelete 403 "member cannot delete owner's activity"

    $memberJoin = Invoke-JsonCurl "POST" "/api/activities/$activityId/join" $memberToken
    Assert-Status $memberJoin 200 "second participant joins"
    $fullActivityResponse = Invoke-JsonCurl "GET" "/api/activities/$activityId" $ownerToken
    Assert-Status $fullActivityResponse 200 "read activity after second participant joins"
    $fullActivity = Convert-ResponseJson $fullActivityResponse "activity after second participant joins"
    if ($fullActivity.status -cne "FULL") {
        throw "Expected activity status FULL after two participants, got '$($fullActivity.status)'"
    }
    Write-Host "PASS maxParticipants=2 -> FULL on the second participant"

    $thirdJoin = Invoke-JsonCurl "POST" "/api/activities/$activityId/join" $thirdToken
    Assert-Status $thirdJoin 409 "third participant is rejected from full activity"

    $messageText = "Здравейте! Ще се видим утре."
    $messageBody = [ordered]@{ content = $messageText } | ConvertTo-Json -Compress -Depth 8
    $messageResponse = Invoke-JsonCurl "POST" "/api/activities/$activityId/messages" $ownerToken $messageBody
    Assert-Status $messageResponse 201 "joined owner sends lobby message"
    $message = Convert-ResponseJson $messageResponse "lobby message"
    if ($message.content -cne $messageText) {
        throw "Lobby message UTF-8 content mismatch: '$($message.content)'"
    }
    Write-Host "PASS Connect Lobby message -> $messageText"

    $leave = Invoke-JsonCurl "DELETE" "/api/activities/$activityId/leave" $memberToken
    Assert-Status $leave 204 "member leaves activity"
    $openActivityResponse = Invoke-JsonCurl "GET" "/api/activities/$activityId" $ownerToken
    Assert-Status $openActivityResponse 200 "read activity after member leaves"
    $openActivity = Convert-ResponseJson $openActivityResponse "activity after member leaves"
    if ($openActivity.status -cne "OPEN") {
        throw "Expected activity status OPEN after member leaves, got '$($openActivity.status)'"
    }
    Write-Host "PASS activity reopens after a participant leaves"

    $ownerDelete = Invoke-JsonCurl "DELETE" "/api/activities/$activityId" $ownerToken
    Assert-Status $ownerDelete 204 "owner deletes activity"

    $events = Invoke-JsonCurl "GET" "/api/events"
    Assert-Status $events 200 "public event list"
} catch {
    $failure = $_
} finally {
    try {
        Invoke-SmokeCleanup
    } catch {
        if ($null -eq $failure) {
            $failure = $_
        } else {
            Write-Host "Cleanup also failed: $($_.Exception.Message)" -ForegroundColor Red
        }
    }
    Pop-Location
}

if ($null -ne $failure) {
    throw $failure
}
Write-Host "All LYNK smoke checks passed and cleanup completed." -ForegroundColor Green
