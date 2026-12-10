package com.RARE.Code.dto.request;

import jakarta.validation.constraints.Size;

import java.util.List;

public class UpdateRoleRequest {
    @Size(max = 60)
    private String name;

    @Size(max = 240)
    private String description;

    private List<@Size(max = 80) String> permissions;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<String> permissions) {
        this.permissions = permissions;
    }
}
