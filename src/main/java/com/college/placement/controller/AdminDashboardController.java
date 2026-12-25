package com.college.placement.controller;

import com.college.placement.dto.CompanyStatDto;
import com.college.placement.dto.DashboardStatsDto;
import com.college.placement.dto.DepartmentStatDto;
import com.college.placement.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final DashboardService dashboardService;

    public AdminDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        DashboardStatsDto stats = dashboardService.getAdminDashboardStats();
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("stats", stats);

        // Chart arrays serialized directly via Thymeleaf inline JS
        model.addAttribute("companyLabels", stats.getCompanyStats().stream().map(CompanyStatDto::getCompanyName).toList());
        model.addAttribute("companyEligible", stats.getCompanyStats().stream().map(CompanyStatDto::getEligibleCount).toList());
        model.addAttribute("companyNotEligible", stats.getCompanyStats().stream().map(CompanyStatDto::getNotEligibleCount).toList());

        model.addAttribute("deptLabels", stats.getDepartmentStats().stream().map(DepartmentStatDto::getDepartmentCode).toList());
        model.addAttribute("deptTotals", stats.getDepartmentStats().stream().map(DepartmentStatDto::getTotalStudents).toList());
        model.addAttribute("deptEligible", stats.getDepartmentStats().stream().map(DepartmentStatDto::getEligibleStudents).toList());

        return "admin/dashboard";
    }
}
