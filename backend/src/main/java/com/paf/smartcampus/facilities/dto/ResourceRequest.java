package com.paf.smartcampus.facilities.dto;

import com.paf.smartcampus.facilities.domain.ResourceStatus;
import com.paf.smartcampus.facilities.domain.ResourceType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

public record ResourceRequest(
        @NotBlank(message = "name is required")
        @Size(max = 120, message = "name must be <= 120 characters")
        String name,

        @NotNull(message = "type is required")
        ResourceType type,

        @NotNull(message = "capacity is required")
        @Min(value = 0, message = "capacity must be >= 0")
        Integer capacity,

        @NotBlank(message = "location is required")
        @Size(max = 180, message = "location must be <= 180 characters")
        String location,

        @NotNull(message = "availabilityStart is required")
        LocalTime availabilityStart,

        @NotNull(message = "availabilityEnd is required")
        LocalTime availabilityEnd,

        @NotNull(message = "status is required")
        ResourceStatus status,

        @Size(max = 500, message = "description must be <= 500 characters")
        String description
) {
}
