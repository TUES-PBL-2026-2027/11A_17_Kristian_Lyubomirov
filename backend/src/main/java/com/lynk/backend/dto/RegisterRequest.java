package com.lynk.backend.dto;
import jakarta.validation.constraints.*;
public record RegisterRequest(@NotBlank @Email @Size(max = 255) String email,
                              @NotBlank @Size(min = 3, max = 50) String username,
                              @NotBlank @Size(min = 8, max = 128) String password,
                              @NotBlank @Size(max = 100) String displayName) {}
