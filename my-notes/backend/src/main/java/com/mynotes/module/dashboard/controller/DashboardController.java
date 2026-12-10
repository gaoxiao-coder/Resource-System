package com.mynotes.module.dashboard.controller;

import com.mynotes.common.result.Result;
import com.mynotes.module.dashboard.dto.DashboardStats;
import com.mynotes.module.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 仪表盘接口。
 */
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public Result<DashboardStats> stats() {
        return Result.ok(dashboardService.stats());
    }
}
