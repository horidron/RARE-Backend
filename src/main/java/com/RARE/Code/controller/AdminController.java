package com.RARE.Code.controller;

import com.RARE.Code.dto.response.DashboardResponse;
import com.RARE.Code.service.LendingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final LendingService lendingService;

    public AdminController(LendingService lendingService) {
        this.lendingService = lendingService;
    }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard() {
        return lendingService.dashboard();
    }
}
