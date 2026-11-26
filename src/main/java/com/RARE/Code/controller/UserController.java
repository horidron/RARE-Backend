package com.RARE.Code.controller;

import com.RARE.Code.dto.request.SystemMemberCreationRequestBody;
import com.RARE.Code.dto.response.SystemUserCreationResponseBody;
import com.RARE.Code.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system/members")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PutMapping("/member")
    public ResponseEntity<SystemUserCreationResponseBody> addMember(
            @Valid @RequestBody SystemMemberCreationRequestBody systemMemberCreationRequestBody) {
        logger.info("Request received to create a member account");
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.addMember(systemMemberCreationRequestBody));
    }
}
