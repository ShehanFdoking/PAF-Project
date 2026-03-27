package com.paf.smartcampus.facilities.service;

import com.paf.smartcampus.shared.BadRequestException;
import com.paf.smartcampus.shared.NotFoundException;
import com.paf.smartcampus.facilities.domain.Resource;
import com.paf.smartcampus.facilities.domain.ResourceStatus;
import com.paf.smartcampus.facilities.domain.ResourceType;
import com.paf.smartcampus.facilities.dto.ResourceRequest;
import com.paf.smartcampus.facilities.dto.ResourceResponse;
import com.paf.smartcampus.facilities.repository.ResourceRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ResourceServiceImpl implements ResourceService {

    private final ResourceRepository resourceRepository;

    public ResourceServiceImpl(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    @Override
    public ResourceResponse create(ResourceRequest request) {
        validateAvailabilityWindow(request.availabilityStart(), request.availabilityEnd());
        ensureNameUniqueOnCreate(request.name());

        Resource resource = new Resource();
        apply(resource, request);
        return ResourceResponse.from(resourceRepository.save(resource));
    }

    @Override
    public ResourceResponse update(Long id, ResourceRequest request) {
        validateAvailabilityWindow(request.availabilityStart(), request.availabilityEnd());
        ensureNameUniqueOnUpdate(request.name(), id);

        Resource existing = findEntity(id);
        apply(existing, request);
        return ResourceResponse.from(resourceRepository.save(existing));
    }

    @Override
    public ResourceResponse updateStatus(Long id, ResourceStatus status) {
        Resource existing = findEntity(id);
        existing.setStatus(status);
        return ResourceResponse.from(resourceRepository.save(existing));
    }

    @Transactional(readOnly = true)
    @Override
    public ResourceResponse getById(Long id) {
        return ResourceResponse.from(findEntity(id));
    }

    @Transactional(readOnly = true)
    @Override
    public Page<ResourceResponse> findAll(ResourceType type, Integer minCapacity, String location,
            ResourceStatus status, Pageable pageable) {
        Specification<Resource> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (minCapacity != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("capacity"), minCapacity));
            }
            if (StringUtils.hasText(location)) {
                predicates.add(cb.like(cb.lower(root.get("location")), "%" + location.trim().toLowerCase() + "%"));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return resourceRepository.findAll(spec, pageable).map(ResourceResponse::from);
    }

    @Override
    public void delete(Long id) {
        Resource existing = findEntity(id);
        resourceRepository.delete(existing);
    }

    private Resource findEntity(Long id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Resource not found for id: " + id));
    }

    private void validateAvailabilityWindow(java.time.LocalTime start, java.time.LocalTime end) {
        if (!start.isBefore(end)) {
            throw new BadRequestException("availabilityStart must be earlier than availabilityEnd");
        }
    }

    private void ensureNameUniqueOnCreate(String name) {
        if (resourceRepository.existsByNameIgnoreCase(name)) {
            throw new BadRequestException("Resource name already exists");
        }
    }

    private void ensureNameUniqueOnUpdate(String name, Long id) {
        if (resourceRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new BadRequestException("Resource name already exists");
        }
    }

    private void apply(Resource resource, ResourceRequest request) {
        resource.setName(request.name().trim());
        resource.setType(request.type());
        resource.setCapacity(request.capacity());
        resource.setLocation(request.location().trim());
        resource.setAvailabilityStart(request.availabilityStart());
        resource.setAvailabilityEnd(request.availabilityEnd());
        resource.setStatus(request.status());
        resource.setDescription(request.description() == null ? null : request.description().trim());
    }
}
