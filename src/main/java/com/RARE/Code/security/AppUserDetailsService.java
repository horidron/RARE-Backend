package com.RARE.Code.security;

import com.RARE.Code.entity.Credential;
import com.RARE.Code.entity.Users;
import com.RARE.Code.repository.CredentialRepository;
import com.RARE.Code.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;
    private final CredentialRepository credentialRepository;

    public AppUserDetailsService(UserRepository userRepository, CredentialRepository credentialRepository) {
        this.userRepository = userRepository;
        this.credentialRepository = credentialRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        String email = username == null ? "" : username.trim().toLowerCase();
        Users user = userRepository.findByEmailId(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        if (user.getRole() == null) {
            throw new UsernameNotFoundException("User role is missing");
        }
        Credential credential = credentialRepository.findById(user.getId())
                .orElseThrow(() -> new UsernameNotFoundException("Credentials not found"));
        return new AppUserDetails(
                user.getId(),
                user.getEmailId(),
                credential.getPasswordHash(),
                user.getRole(),
                user.getFullName()
        );
    }
}
