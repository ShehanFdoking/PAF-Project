package com.paf.smartcampus.facilities.dto;

import com.paf.smartcampus.facilities.domain.ResourceStatus;
import jakarta.validation.constraints.NotNull;

public record ResourceStatusUpdateRequest(
        @NotNull(message = "status is required")
        ResourceStatus status
) {
}
