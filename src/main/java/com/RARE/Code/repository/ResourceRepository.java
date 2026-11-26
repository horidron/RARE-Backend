package com.RARE.Code.repository;

import com.RARE.Code.entity.Resource;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.UUID;

public interface ResourceRepository extends MongoRepository<Resource, UUID> {
    List<Resource> findByAvailableQuantityGreaterThanOrderByNameAsc(int availableQuantity);

    long countByAvailableQuantityGreaterThan(int availableQuantity);

    List<Resource> findAllByOrderByNameAsc();
}
