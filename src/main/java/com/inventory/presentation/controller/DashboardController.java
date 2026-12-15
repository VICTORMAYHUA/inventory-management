package com.inventory.presentation.controller;

import com.inventory.application.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/")
    public String showDashboard(Model model) {
        model.addAttribute("dashboardSummary", dashboardService.buildDashboardSummary());
        return "dashboard";
    }
}
