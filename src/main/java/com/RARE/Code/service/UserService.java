package com.RARE.Code.service;

import com.RARE.Code.dto.request.SystemMemberCreationRequestBody;
import com.RARE.Code.dto.response.SystemUserCreationResponseBody;
import com.RARE.Code.dto.response.UserProfileResponse;
import com.RARE.Code.entity.Role;

import java.util.UUID;

public interface UserService {
    SystemUserCreationResponseBody addMember(SystemMemberCreationRequestBody request);

    void ensureAccount(String fullName, String email, String phoneNumber, String rawPassword, Role role);

    UserProfileResponse getProfile(UUID userId);
}
