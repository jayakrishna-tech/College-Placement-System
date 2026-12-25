package com.college.placement.controller;

import com.college.placement.entity.EligibilityStatus;
import com.college.placement.service.CompanyService;
import com.college.placement.service.DashboardService;
import com.college.placement.service.DepartmentService;
import com.college.placement.service.ReportService;
import com.college.placement.service.StudentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private static final MediaType XLSX_MEDIA_TYPE =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ReportService reportService;
    private final CompanyService companyService;
    private final DepartmentService departmentService;
    private final StudentService studentService;
    private final DashboardService dashboardService;

    public ReportController(ReportService reportService,
                            CompanyService companyService,
                            DepartmentService departmentService,
                            StudentService studentService,
                            DashboardService dashboardService) {
        this.reportService = reportService;
        this.companyService = companyService;
        this.departmentService = departmentService;
        this.studentService = studentService;
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String reportsHome(Model model) {
        model.addAttribute("activePage", "reports");
        model.addAttribute("companies", companyService.getAllCompanies());
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("batchYears", studentService.getAvailableBatchYears());
        model.addAttribute("stats", dashboardService.getAdminDashboardStats());
        return "admin/reports";
    }

    @GetMapping("/excel/eligible")
    public ResponseEntity<byte[]> downloadEligibleExcel(@RequestParam(required = false) Integer companyId,
                                                        @RequestParam(required = false) Integer departmentId,
                                                        @RequestParam(required = false) Short batchYear) {
        byte[] bytes = reportService.exportResultsToExcel(
                "Eligible Students Report", companyId, departmentId, EligibilityStatus.ELIGIBLE, batchYear, null);
        return fileResponse(bytes, "eligible-students-report.xlsx", XLSX_MEDIA_TYPE);
    }

    @GetMapping("/excel/not-eligible")
    public ResponseEntity<byte[]> downloadNotEligibleExcel(@RequestParam(required = false) Integer companyId,
                                                           @RequestParam(required = false) Integer departmentId,
                                                           @RequestParam(required = false) Short batchYear) {
        byte[] bytes = reportService.exportResultsToExcel(
                "Not Eligible Students Report", companyId, departmentId, EligibilityStatus.NOT_ELIGIBLE, batchYear, null);
        return fileResponse(bytes, "not-eligible-students-report.xlsx", XLSX_MEDIA_TYPE);
    }

    @GetMapping("/excel/company")
    public ResponseEntity<byte[]> downloadCompanyExcel(@RequestParam(required = false) Integer companyId) {
        if (companyId != null) {
            byte[] bytes = reportService.exportResultsToExcel(
                    "Company Report", companyId, null, null, null, null);
            return fileResponse(bytes, "company-" + companyId + "-eligibility-report.xlsx", XLSX_MEDIA_TYPE);
        }
        byte[] bytes = reportService.exportCompanySummaryToExcel();
        return fileResponse(bytes, "company-wise-summary-report.xlsx", XLSX_MEDIA_TYPE);
    }

    @GetMapping("/excel/department")
    public ResponseEntity<byte[]> downloadDepartmentExcel(@RequestParam(required = false) Integer departmentId) {
        if (departmentId != null) {
            byte[] bytes = reportService.exportResultsToExcel(
                    "Department Report", null, departmentId, null, null, null);
            return fileResponse(bytes, "department-" + departmentId + "-eligibility-report.xlsx", XLSX_MEDIA_TYPE);
        }
        byte[] bytes = reportService.exportDepartmentSummaryToExcel();
        return fileResponse(bytes, "department-wise-summary-report.xlsx", XLSX_MEDIA_TYPE);
    }

    @GetMapping("/pdf/placement")
    public ResponseEntity<byte[]> downloadPlacementPdf(@RequestParam(required = false) Integer companyId,
                                                       @RequestParam(required = false) Integer departmentId,
                                                       @RequestParam(required = false) String status,
                                                       @RequestParam(required = false) Short batchYear) {
        EligibilityStatus parsed = parseStatus(status);
        String title = parsed == EligibilityStatus.ELIGIBLE
                ? "Eligible Students Placement Report"
                : parsed == EligibilityStatus.NOT_ELIGIBLE
                    ? "Not Eligible Students Placement Report"
                    : "Comprehensive Placement Eligibility Report";
        byte[] bytes = reportService.exportResultsToPdf(title, companyId, departmentId, parsed, batchYear, null);
        return fileResponse(bytes, "placement-eligibility-report.pdf", MediaType.APPLICATION_PDF);
    }

    private ResponseEntity<byte[]> fileResponse(byte[] content, String filename, MediaType mediaType) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(mediaType)
                .contentLength(content.length)
                .body(content);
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
