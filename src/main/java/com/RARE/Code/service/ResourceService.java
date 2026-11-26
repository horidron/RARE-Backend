package com.RARE.Code.service;

import com.RARE.Code.dto.request.ResourceRequest;
import com.RARE.Code.dto.response.ResourceResponse;

import java.util.List;

public interface ResourceService {
    ResourceResponse create(ResourceRequest request);

    List<ResourceResponse> listForCurrentUser();

    long count();

    long countAvailable();

    long availableUnits();
}
