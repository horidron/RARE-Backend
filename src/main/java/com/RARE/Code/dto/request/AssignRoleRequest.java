package com.RARE.Code.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class AssignRoleRequest {
    @NotNull
    private UUID roleId;

    public UUID getRoleId() {
        return roleId;
    }

    public void setRoleId(UUID roleId) {
        this.roleId = roleId;
    }
}
