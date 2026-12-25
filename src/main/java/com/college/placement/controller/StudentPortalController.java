package com.college.placement.controller;

import com.college.placement.dto.EligibilityResultDto;
import com.college.placement.dto.StudentDto;
import com.college.placement.entity.EligibilityStatus;
import com.college.placement.exception.ResourceNotFoundException;
import com.college.placement.security.CustomUserDetails;
import com.college.placement.service.DepartmentService;
import com.college.placement.service.EligibilityService;
import com.college.placement.service.StudentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Student Portal controller strictly scoped to the authenticated student's own record.
 * Never accepts a studentId parameter from the request, preventing horizontal privilege escalation.
 */
@Controller
@RequestMapping("/student")
public class StudentPortalController {

    private final StudentService studentService;
    private final DepartmentService departmentService;
    private final EligibilityService eligibilityService;

    public StudentPortalController(StudentService studentService,
                                   DepartmentService departmentService,
                                   EligibilityService eligibilityService) {
        this.studentService = studentService;
        this.departmentService = departmentService;
        this.eligibilityService = eligibilityService;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(@AuthenticationPrincipal CustomUserDetails principal,
                            @RequestParam(required = false) String filter,
                            Model model) {
        Integer studentId = requireStudentId(principal);
        StudentDto student = studentService.getStudentById(studentId);
        List<EligibilityResultDto> allResults = eligibilityService.getResultsForStudent(studentId);

        long eligibleCount = allResults.stream()
                .filter(r -> r.getEligibilityStatus() == EligibilityStatus.ELIGIBLE)
                .count();
        long notEligibleCount = allResults.size() - eligibleCount;

        List<EligibilityResultDto> filteredResults = allResults;
        if ("eligible".equalsIgnoreCase(filter)) {
            filteredResults = allResults.stream()
                    .filter(r -> r.getEligibilityStatus() == EligibilityStatus.ELIGIBLE)
                    .toList();
        } else if ("not-eligible".equalsIgnoreCase(filter)) {
            filteredResults = allResults.stream()
                    .filter(r -> r.getEligibilityStatus() == EligibilityStatus.NOT_ELIGIBLE)
                    .toList();
        }

        model.addAttribute("activePage", "student-dashboard");
        model.addAttribute("student", student);
        model.addAttribute("results", filteredResults);
        model.addAttribute("totalCompanies", allResults.size());
        model.addAttribute("eligibleCount", eligibleCount);
        model.addAttribute("notEligibleCount", notEligibleCount);
        model.addAttribute("placementStatus", eligibleCount > 0 ? "Eligible for Placement" : "Not Currently Eligible");
        model.addAttribute("filter", filter == null ? "all" : filter.toLowerCase());
        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String profileEdit(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        Integer studentId = requireStudentId(principal);
        StudentDto student = studentService.getStudentById(studentId);
        model.addAttribute("activePage", "profile");
        model.addAttribute("student", student);
        model.addAttribute("departments", departmentService.findAll());
        return "student/profile-edit";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails principal,
                                @Valid @ModelAttribute("student") StudentDto studentDto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        Integer studentId = requireStudentId(principal);
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", "profile");
            model.addAttribute("student", studentDto);
            model.addAttribute("departments", departmentService.findAll());
            return "student/profile-edit";
        }
        studentDto.setStudentId(studentId);
        StudentDto updated = studentService.updateStudent(studentId, studentDto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Academic profile updated successfully. Eligibility recalculated for all companies.");
        return "redirect:/student/dashboard";
    }

    private Integer requireStudentId(CustomUserDetails principal) {
        if (principal == null || principal.getStudentId() == null) {
            throw new ResourceNotFoundException("No student academic profile is linked to this account.");
        }
        return principal.getStudentId();
    }
}
