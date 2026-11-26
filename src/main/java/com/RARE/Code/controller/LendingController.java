package com.RARE.Code.controller;

import com.RARE.Code.dto.request.LendingCreateRequest;
import com.RARE.Code.dto.response.LendingResponse;
import com.RARE.Code.service.LendingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/loans")
public class LendingController {
    private final LendingService lendingService;

    public LendingController(LendingService lendingService) {
        this.lendingService = lendingService;
    }

    @PostMapping
    public ResponseEntity<LendingResponse> create(@Valid @RequestBody LendingCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lendingService.create(request));
    }

    @GetMapping("/mine")
    public List<LendingResponse> mine() {
        return lendingService.mine();
    }

    @PostMapping("/{id}/approve")
    public LendingResponse approve(@PathVariable UUID id) {
        return lendingService.approve(id);
    }

    @PostMapping("/{id}/reject")
    public LendingResponse reject(@PathVariable UUID id) {
        return lendingService.reject(id);
    }

    @PostMapping("/{id}/return")
    public LendingResponse returnResource(@PathVariable UUID id) {
        return lendingService.returnResource(id);
    }
}
