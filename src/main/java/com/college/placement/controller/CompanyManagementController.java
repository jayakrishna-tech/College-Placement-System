package com.college.placement.controller;

import com.college.placement.dto.CompanyDto;
import com.college.placement.service.CompanyService;
import com.college.placement.service.DepartmentService;
import com.college.placement.service.EligibilityService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/companies")
public class CompanyManagementController {

    private final CompanyService companyService;
    private final DepartmentService departmentService;
    private final EligibilityService eligibilityService;

    public CompanyManagementController(CompanyService companyService,
                                     DepartmentService departmentService,
                                     EligibilityService eligibilityService) {
        this.companyService = companyService;
        this.departmentService = departmentService;
        this.eligibilityService = eligibilityService;
    }

    @GetMapping
    public String listCompanies(Model model) {
        model.addAttribute("activePage", "companies");
        model.addAttribute("companies", companyService.getAllCompaniesWithStats());
        return "admin/companies";
    }

    @GetMapping("/new")
    public String newCompanyForm(Model model) {
        CompanyDto dto = new CompanyDto();
        dto.setMinTenth(BigDecimal.valueOf(60));
        dto.setMinTwelfth(BigDecimal.valueOf(60));
        dto.setMinCgpa(BigDecimal.valueOf(6.0));
        dto.setMaxActiveBacklogs(0);
        model.addAttribute("activePage", "companies");
        model.addAttribute("company", dto);
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("isEdit", false);
        return "admin/company-form";
    }

    @PostMapping
    public String createCompany(@Valid @ModelAttribute("company") CompanyDto companyDto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (companyDto.getEligibleDepartmentIds() == null || companyDto.getEligibleDepartmentIds().isEmpty()) {
            bindingResult.rejectValue("eligibleDepartmentIds", "required", "Select at least one eligible department");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", "companies");
            model.addAttribute("departments", departmentService.findAll());
            model.addAttribute("isEdit", false);
            return "admin/company-form";
        }
        CompanyDto created = companyService.createCompany(companyDto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Company '" + created.getCompanyName() + "' added and eligibility calculated for all students.");
        return "redirect:/admin/companies";
    }

    @GetMapping("/{id}/edit")
    public String editCompanyForm(@PathVariable Integer id, Model model) {
        model.addAttribute("activePage", "companies");
        model.addAttribute("company", companyService.getCompanyById(id));
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("isEdit", true);
        return "admin/company-form";
    }

    @PostMapping("/{id}")
    public String updateCompany(@PathVariable Integer id,
                                @Valid @ModelAttribute("company") CompanyDto companyDto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (companyDto.getEligibleDepartmentIds() == null || companyDto.getEligibleDepartmentIds().isEmpty()) {
            bindingResult.rejectValue("eligibleDepartmentIds", "required", "Select at least one eligible department");
        }
        if (bindingResult.hasErrors()) {
            companyDto.setCompanyId(id);
            model.addAttribute("activePage", "companies");
            model.addAttribute("departments", departmentService.findAll());
            model.addAttribute("isEdit", true);
            return "admin/company-form";
        }
        CompanyDto updated = companyService.updateCompany(id, companyDto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Company '" + updated.getCompanyName() + "' criteria updated and eligibility recalculated.");
        return "redirect:/admin/companies";
    }

    @PostMapping("/{id}/recalculate")
    public String recalculateCompany(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        int count = eligibilityService.evaluateAllForCompany(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Recalculated eligibility for " + count + " student(s).");
        return "redirect:/admin/companies";
    }

    @PostMapping("/{id}/delete")
    public String deleteCompany(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        companyService.deleteCompany(id);
        redirectAttributes.addFlashAttribute("successMessage", "Company and its eligibility records deleted.");
        return "redirect:/admin/companies";
    }
}
