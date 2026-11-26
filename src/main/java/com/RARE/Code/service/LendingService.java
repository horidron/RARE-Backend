package com.RARE.Code.service;

import com.RARE.Code.dto.request.LendingCreateRequest;
import com.RARE.Code.dto.response.DashboardResponse;
import com.RARE.Code.dto.response.LendingResponse;

import java.util.List;
import java.util.UUID;

public interface LendingService {
    LendingResponse create(LendingCreateRequest request);

    List<LendingResponse> mine();

    LendingResponse approve(UUID requestId);

    LendingResponse reject(UUID requestId);

    LendingResponse returnResource(UUID requestId);

    DashboardResponse dashboard();
}
