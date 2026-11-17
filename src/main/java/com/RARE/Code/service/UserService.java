package com.RARE.Code.service;

import com.RARE.Code.dto.request.SystemMemberCreationRequestBody;
import com.RARE.Code.dto.response.SystemUserCreationResponseBody;

public interface UserService {
    public SystemUserCreationResponseBody addMember(SystemMemberCreationRequestBody systemMemberCreationRequestBody);
}
