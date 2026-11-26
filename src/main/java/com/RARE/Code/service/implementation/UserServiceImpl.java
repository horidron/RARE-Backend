package com.RARE.Code.service.implementation;

import com.RARE.Code.dto.UserDTO;
import com.RARE.Code.dto.request.SystemMemberCreationRequestBody;
import com.RARE.Code.dto.response.SystemUserCreationResponseBody;
import com.RARE.Code.dto.response.UserProfileResponse;
import com.RARE.Code.entity.Credential;
import com.RARE.Code.entity.Role;
import com.RARE.Code.entity.Users;
import com.RARE.Code.exception.ApiException;
import com.RARE.Code.repository.CredentialRepository;
import com.RARE.Code.repository.UserRepository;
import com.RARE.Code.service.UserService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class UserServiceImpl implements UserService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final CredentialRepository credentialRepository;

    public UserServiceImpl(PasswordEncoder passwordEncoder,
                           UserRepository userRepository,
                           CredentialRepository credentialRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.credentialRepository = credentialRepository;
    }

    @Override
    public SystemUserCreationResponseBody addMember(SystemMemberCreationRequestBody request) {
        if (!request.getPassword().equals(request.getRePassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailId(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        Users user = UserDTO.toUserbase(request);
        user.setEmailId(email);
        user.setRole(Role.MEMBER);
        saveAccount(user, request.getPassword());
        return SystemUserCreationResponseBody.from(user, "Member account created");
    }

    @Override
    public void ensureAccount(String fullName, String email, String phoneNumber, String rawPassword, Role role) {
        String normalizedEmail = email.trim().toLowerCase();
        if (userRepository.existsByEmailId(normalizedEmail)) {
            return;
        }
        Users user = new Users();
        user.setId(java.util.UUID.randomUUID());
        user.setFullName(fullName.trim());
        user.setEmailId(normalizedEmail);
        user.setMobileNumber(phoneNumber.trim());
        user.setRole(role);
        saveAccount(user, rawPassword);
    }

    @Override
    public UserProfileResponse getProfile(java.util.UUID userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        return UserDTO.toProfile(user);
    }

    private void saveAccount(Users user, String rawPassword) {
        try {
            userRepository.save(user);
            Credential credential = new Credential();
            credential.setUserId(user.getId());
            credential.setPasswordHash(passwordEncoder.encode(rawPassword));
            credential.setPasswordUpdatedAt(Instant.now());
            credentialRepository.save(credential);
        } catch (DuplicateKeyException exception) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
    }
}
