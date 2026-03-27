package com.paf.smartcampus.facilities.service;

import com.paf.smartcampus.facilities.domain.ResourceStatus;
import com.paf.smartcampus.facilities.domain.ResourceType;
import com.paf.smartcampus.facilities.dto.ResourceRequest;
import com.paf.smartcampus.facilities.dto.ResourceResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ResourceService {

    ResourceResponse create(ResourceRequest request);

    ResourceResponse update(Long id, ResourceRequest request);

    ResourceResponse updateStatus(Long id, ResourceStatus status);

    ResourceResponse getById(Long id);

    Page<ResourceResponse> findAll(ResourceType type, Integer minCapacity, String location, ResourceStatus status,
            Pageable pageable);

    void delete(Long id);
}
