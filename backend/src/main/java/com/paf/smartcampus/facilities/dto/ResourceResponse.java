package com.paf.smartcampus.facilities.dto;

import com.paf.smartcampus.facilities.domain.Resource;
import com.paf.smartcampus.facilities.domain.ResourceStatus;
import com.paf.smartcampus.facilities.domain.ResourceType;

import java.time.LocalDateTime;
import java.time.LocalTime;

public record ResourceResponse(
        Long id,
        String name,
        ResourceType type,
        Integer capacity,
        String location,
        LocalTime availabilityStart,
        LocalTime availabilityEnd,
        ResourceStatus status,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ResourceResponse from(Resource resource) {
        return new ResourceResponse(
                resource.getId(),
                resource.getName(),
                resource.getType(),
                resource.getCapacity(),
                resource.getLocation(),
                resource.getAvailabilityStart(),
                resource.getAvailabilityEnd(),
                resource.getStatus(),
                resource.getDescription(),
                resource.getCreatedAt(),
                resource.getUpdatedAt()
        );
    }
}
