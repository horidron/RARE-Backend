package com.RARE.Code.dto.response;

import com.RARE.Code.entity.Resource;

import java.util.UUID;

public class ResourceResponse {
    private UUID id;
    private String name;
    private String description;
    private int quantity;
    private int availableQuantity;
    private String status;

    public static ResourceResponse from(Resource resource) {
        ResourceResponse response = new ResourceResponse();
        response.id = resource.getId();
        response.name = resource.getName();
        response.description = resource.getDescription();
        response.quantity = resource.getQuantity();
        response.availableQuantity = resource.getAvailableQuantity();
        response.status = resource.getStatus() == null ? null : resource.getStatus().name();
        return response;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public String getStatus() {
        return status;
    }
}
