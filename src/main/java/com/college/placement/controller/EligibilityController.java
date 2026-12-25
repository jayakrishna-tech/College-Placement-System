package com.college.placement.controller;

import com.college.placement.dto.EligibilityResultDto;
import com.college.placement.dto.ManualEligibilityCheckDto;
import com.college.placement.entity.Company;
import com.college.placement.entity.Department;
import com.college.placement.entity.EligibilityStatus;
import com.college.placement.entity.Student;
import com.college.placement.service.CompanyService;
import com.college.placement.service.DashboardService;
import com.college.placement.service.DepartmentService;
import com.college.placement.service.EligibilityService;
import com.college.placement.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/eligibility")
public class EligibilityController {

    private final EligibilityService eligibilityService;
    private final CompanyService companyService;
    private final DepartmentService departmentService;
    private final StudentService studentService;
    private final DashboardService dashboardService;

    public EligibilityController(EligibilityService eligibilityService,
                                 CompanyService companyService,
                                 DepartmentService departmentService,
                                 StudentService studentService,
                                 DashboardService dashboardService) {
        this.eligibilityService = eligibilityService;
        this.companyService = companyService;
        this.departmentService = departmentService;
        this.studentService = studentService;
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String checkerPage(@RequestParam(required = false) Integer companyId,
                              @RequestParam(required = false) Integer departmentId,
                              @RequestParam(required = false) Short batchYear,
                              @RequestParam(required = false) String status,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "25") int size,
                              Model model) {
        EligibilityStatus parsedStatus = parseStatus(status);
        populateResultsModel(model, "eligibility", "Eligibility Checker & All Results",
                companyId, departmentId, batchYear, parsedStatus, keyword, page, size, "/admin/eligibility");
        return "admin/eligibility";
    }

    @GetMapping("/eligible")
    public String eligibleStudentsPage(@RequestParam(required = false) Integer companyId,
                                       @RequestParam(required = false) Integer departmentId,
                                       @RequestParam(required = false) Short batchYear,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "25") int size,
                                       Model model) {
        populateResultsModel(model, "eligible", "Eligible Students",
                companyId, departmentId, batchYear, EligibilityStatus.ELIGIBLE, keyword, page, size, "/admin/eligibility/eligible");
        model.addAttribute("lockedStatus", true);
        return "admin/eligibility";
    }

    @GetMapping("/not-eligible")
    public String notEligibleStudentsPage(@RequestParam(required = false) Integer companyId,
                                          @RequestParam(required = false) Integer departmentId,
                                          @RequestParam(required = false) Short batchYear,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "25") int size,
                                          Model model) {
        populateResultsModel(model, "not-eligible", "Not Eligible Students",
                companyId, departmentId, batchYear, EligibilityStatus.NOT_ELIGIBLE, keyword, page, size, "/admin/eligibility/not-eligible");
        model.addAttribute("lockedStatus", true);
        return "admin/eligibility";
    }

    @GetMapping("/by-company")
    public String byCompanyPage(@RequestParam(required = false) Integer companyId,
                                @RequestParam(required = false) String status,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "25") int size,
                                Model model) {
        var stats = dashboardService.getAdminDashboardStats().getCompanyStats();
        model.addAttribute("companyStats", stats);
        populateResultsModel(model, "by-company", "Company-wise Eligibility Results",
                companyId, null, null, parseStatus(status), keyword, page, size, "/admin/eligibility/by-company");
        return "admin/eligibility-company";
    }

    @GetMapping("/by-department")
    public String byDepartmentPage(@RequestParam(required = false) Integer departmentId,
                                   @RequestParam(required = false) Integer companyId,
                                   @RequestParam(required = false) String status,
                                   @RequestParam(required = false) String keyword,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "25") int size,
                                   Model model) {
        var stats = dashboardService.getAdminDashboardStats().getDepartmentStats();
        model.addAttribute("departmentStats", stats);
        populateResultsModel(model, "by-department", "Department-wise Eligibility Results",
                companyId, departmentId, null, parseStatus(status), keyword, page, size, "/admin/eligibility/by-department");
        return "admin/eligibility-department";
    }

    @PostMapping("/recalculate")
    public String recalculate(@RequestParam(required = false) Integer companyId,
                              RedirectAttributes redirectAttributes) {
        if (companyId != null) {
            int updated = eligibilityService.evaluateAllForCompany(companyId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Eligibility recalculated for selected company (" + updated + " student records updated).");
            return "redirect:/admin/eligibility?companyId=" + companyId;
        }
        int updated = eligibilityService.evaluateAll();
        redirectAttributes.addFlashAttribute("successMessage",
                "Full eligibility recalculation completed (" + updated + " student-company records updated).");
        return "redirect:/admin/eligibility";
    }

    @GetMapping("/manual-check")
    public String manualCheckForm(Model model) {
        model.addAttribute("activePage", "eligibility");
        model.addAttribute("pageTitle", "Manual Eligibility Check");
        model.addAttribute("checkForm", new ManualEligibilityCheckDto());
        model.addAttribute("companies", companyService.getAllCompanies());
        model.addAttribute("departments", departmentService.findAll());
        return "admin/manual-check";
    }

    @PostMapping("/manual-check")
    public String manualCheck(@Valid @ModelAttribute("checkForm") ManualEligibilityCheckDto form,
                              BindingResult bindingResult,
                              Model model) {
        model.addAttribute("activePage", "eligibility");
        model.addAttribute("pageTitle", "Manual Eligibility Check");
        model.addAttribute("companies", companyService.getAllCompanies());
        model.addAttribute("departments", departmentService.findAll());

        if (bindingResult.hasErrors()) {
            model.addAttribute("checkForm", form);
            return "admin/manual-check";
        }

        Company company = companyService.getCompanyEntityById(form.getCompanyId());

        // Build a transient student (not persisted) for evaluation only
        Student student = new Student(
                form.getStudentName() != null ? form.getStudentName() : "Manual Entry",
                form.getStudentName() != null ? form.getStudentName() : "Manual Entry",
                null,
                null,
                form.getBatchYear() != null ? Short.valueOf(form.getBatchYear()) : 2027,
                form.getTenthPercentage(),
                form.getTwelfthPercentage(),
                form.getCgpa(),
                form.getActiveBacklogs()
        );
        // Set department directly (Student constructor takes Department, but we pass null; set via field)
        student.setDepartment(null);
        // We need department for the strategy; load it
        var dept = departmentService.findById(form.getDepartmentId());
        student.setDepartment(dept);

        EligibilityResultDto result = eligibilityService.evaluateOnly(student, company);
        model.addAttribute("checkForm", form);
        model.addAttribute("checkResult", result);
        model.addAttribute("checked", true);
        return "admin/manual-check";
    }

    private void populateResultsModel(Model model, String activePage, String pageTitle,
                                      Integer companyId, Integer departmentId, Short batchYear,
                                      EligibilityStatus status, String keyword, int page, int size,
                                      String baseUrl) {
        int safeSize = Math.max(5, Math.min(size, 100));
        Sort sort = Sort.by(Sort.Order.asc("company.companyName"), Sort.Order.asc("student.studentName"));
        Page<EligibilityResultDto> resultPage = eligibilityService.searchResults(
                companyId, departmentId, status, batchYear, keyword, PageRequest.of(Math.max(0, page), safeSize, sort));

        model.addAttribute("activePage", activePage);
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("baseUrl", baseUrl);
        model.addAttribute("resultPage", resultPage);
        model.addAttribute("companies", companyService.getAllCompanies());
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("batchYears", studentService.getAvailableBatchYears());
        model.addAttribute("companyId", companyId);
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("batchYear", batchYear);
        model.addAttribute("status", status != null ? status.name() : "");
        model.addAttribute("keyword", keyword);
        model.addAttribute("size", safeSize);
        model.addAttribute("lockedStatus", false);
    }

    private EligibilityStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return EligibilityStatus.fromDatabaseValue(status);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
