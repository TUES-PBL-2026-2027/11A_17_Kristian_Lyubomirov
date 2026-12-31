package com.lynk.backend.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
public record CreateEventRequest(@NotBlank @Size(max = 150) String title, @NotBlank String description,
                                 @NotBlank @Size(max = 50) String category,
                                 @NotBlank @Size(max = 150) String locationName,
                                 @Size(max = 100) String district,
                                 @NotNull OffsetDateTime startTime, OffsetDateTime endTime,
                                 @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal price) {}
