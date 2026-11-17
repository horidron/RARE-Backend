package com.RARE.Code.service.implementation;

import com.RARE.Code.dto.request.SystemMemberCreationRequestBody;
import com.RARE.Code.dto.response.SystemUserCreationResponseBody;
import com.RARE.Code.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Override
    public SystemUserCreationResponseBody addMember(SystemMemberCreationRequestBody systemMemberCreationRequestBody){

        return null;
    }

}
