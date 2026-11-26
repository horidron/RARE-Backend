package com.RARE.Code.repository;

import com.RARE.Code.entity.LendingRequest;
import com.RARE.Code.entity.LoanStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.UUID;

public interface LendingRequestRepository extends MongoRepository<LendingRequest, UUID> {
    List<LendingRequest> findByUserIdOrderByRequestedAtDesc(UUID userId);

    List<LendingRequest> findByStatusOrderByRequestedAtDesc(LoanStatus status);

    List<LendingRequest> findTop10ByOrderByRequestedAtDesc();

    long countByStatus(LoanStatus status);
}
