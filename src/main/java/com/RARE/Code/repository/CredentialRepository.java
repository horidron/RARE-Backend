package com.RARE.Code.repository;

import com.RARE.Code.entity.Credential;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;

public interface CredentialRepository extends MongoRepository<Credential, UUID> {
}
