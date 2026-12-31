-- Apply once to an existing LYNK database created before INVITED was added.
ALTER TABLE activity_participants
    DROP CONSTRAINT IF EXISTS activity_participants_status_check;
ALTER TABLE activity_participants
    DROP CONSTRAINT IF EXISTS chk_activity_participants_status;
ALTER TABLE activity_participants
    ADD CONSTRAINT chk_activity_participants_status
    CHECK (status IN ('PENDING', 'JOINED', 'LEFT', 'INVITED', 'REMOVED'));
