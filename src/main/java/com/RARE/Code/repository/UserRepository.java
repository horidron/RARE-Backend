package com.RARE.Code.repository;

import com.RARE.Code.entity.Users;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends MongoRepository<Users, UUID> {
    Optional<Users> findByEmailId(String emailId);

    boolean existsByEmailId(String emailId);
}
