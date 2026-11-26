package com.RARE.Code.dto;

import com.RARE.Code.dto.request.SystemMemberCreationRequestBody;
import com.RARE.Code.dto.response.UserProfileResponse;
import com.RARE.Code.entity.Users;

import java.util.UUID;

public class UserDTO {
    public static Users toUserbase(SystemMemberCreationRequestBody request) {
        Users user = new Users();
        user.setId(UUID.randomUUID());
        user.setFullName(request.getFullName().trim());
        user.setEmailId(request.getEmail().trim().toLowerCase());
        user.setMobileNumber(request.getPhoneNumber().trim());
        return user;
    }

    public static UserProfileResponse toProfile(Users user) {
        UserProfileResponse profile = new UserProfileResponse();
        profile.setId(user.getId());
        profile.setFullName(user.getFullName());
        profile.setEmail(user.getEmailId());
        profile.setPhoneNumber(user.getMobileNumber());
        profile.setRole(user.getRole() == null ? null : user.getRole().name());
        return profile;
    }
}
