package com.RARE.Code.dto.response;

import com.RARE.Code.entity.Users;

import java.util.UUID;

public class SystemUserCreationResponseBody {
    private UUID id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String role;
    private String message;

    public static SystemUserCreationResponseBody from(Users user, String message) {
        SystemUserCreationResponseBody body = new SystemUserCreationResponseBody();
        body.id = user.getId();
        body.fullName = user.getFullName();
        body.email = user.getEmailId();
        body.phoneNumber = user.getMobileNumber();
        body.role = user.getRole() == null ? null : user.getRole().name();
        body.message = message;
        return body;
    }

    public UUID getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getRole() {
        return role;
    }

    public String getMessage() {
        return message;
    }
}
