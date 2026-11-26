package com.RARE.Code.service.implementation;

import com.RARE.Code.dto.request.ResourceRequest;
import com.RARE.Code.dto.response.ResourceResponse;
import com.RARE.Code.entity.Resource;
import com.RARE.Code.entity.ResourceStatus;
import com.RARE.Code.entity.Role;
import com.RARE.Code.repository.ResourceRepository;
import com.RARE.Code.security.CurrentUser;
import com.RARE.Code.service.ResourceService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ResourceServiceImpl implements ResourceService {
    private final ResourceRepository resourceRepository;
    private final CurrentUser currentUser;

    public ResourceServiceImpl(ResourceRepository resourceRepository, CurrentUser currentUser) {
        this.resourceRepository = resourceRepository;
        this.currentUser = currentUser;
    }

    @Override
    public ResourceResponse create(ResourceRequest request) {
        Resource resource = new Resource();
        resource.setId(UUID.randomUUID());
        resource.setName(request.getName().trim());
        resource.setDescription(request.getDescription() == null ? "" : request.getDescription().trim());
        resource.setQuantity(request.getQuantity());
        resource.setAvailableQuantity(request.getQuantity());
        resource.setStatus(ResourceStatus.AVAILABLE);
        return ResourceResponse.from(resourceRepository.save(resource));
    }

    @Override
    public List<ResourceResponse> listForCurrentUser() {
        if (currentUser.require().getRole() == Role.ADMIN) {
            return resourceRepository.findAllByOrderByNameAsc().stream().map(ResourceResponse::from).toList();
        }
        return resourceRepository.findByAvailableQuantityGreaterThanOrderByNameAsc(0).stream()
                .map(ResourceResponse::from)
                .toList();
    }

    @Override
    public long count() {
        return resourceRepository.count();
    }

    @Override
    public long countAvailable() {
        return resourceRepository.countByAvailableQuantityGreaterThan(0);
    }

    @Override
    public long availableUnits() {
        return resourceRepository.findAll().stream().mapToLong(Resource::getAvailableQuantity).sum();
    }
}
