package com.college.placement;

import static org.assertj.core.api.Assertions.assertThat;

import com.college.placement.dto.CompanyDto;
import com.college.placement.dto.EligibilityResultDto;
import com.college.placement.dto.StudentDto;
import com.college.placement.entity.EligibilityStatus;
import com.college.placement.repository.EligibilityResultRepository;
import com.college.placement.service.CompanyService;
import com.college.placement.service.EligibilityService;
import com.college.placement.service.ReportService;
import com.college.placement.service.StudentService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PlacementSystemIntegrationTest {

    @Autowired
    private StudentService studentService;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private EligibilityService eligibilityService;

    @Autowired
    private EligibilityResultRepository eligibilityResultRepository;

    @Autowired
    private ReportService reportService;

    @Test
    void seedDataLoads500Students5CompaniesAnd2500Results() {
        assertThat(studentService.countAllStudents()).isEqualTo(500);
        assertThat(companyService.countAllCompanies()).isEqualTo(5);
        assertThat(eligibilityResultRepository.count()).isEqualTo(2500);
    }

    @Test
    void studentRegistrationAndAutomaticEvaluation() {
        StudentDto dto = new StudentDto();
        dto.setRegisterNumber("COL20279999");
        dto.setStudentName("Test Achiever");
        dto.setEmail("achiever9999@example.edu");
        dto.setDepartmentId(1); // CSE
        dto.setBatchYear((short) 2027);
        dto.setTenthPercentage(new BigDecimal("88.50"));
        dto.setTwelfthPercentage(new BigDecimal("86.00"));
        dto.setCgpa(new BigDecimal("8.90"));
        dto.setActiveBacklogs(0);

        StudentDto created = studentService.createStudent(dto);
        assertThat(created.getStudentId()).isNotNull();

        List<EligibilityResultDto> results = eligibilityService.getResultsForStudent(created.getStudentId());
        assertThat(results).hasSize(5);
        assertThat(results).allMatch(r -> r.getEligibilityStatus() == EligibilityStatus.ELIGIBLE);
        assertThat(results).allMatch(r -> r.getRejectionReason() == null);
    }

    @Test
    void studentSearchByNameRegisterNumberAndFilters() {
        Page<StudentDto> byReg = studentService.searchStudents("COL20270006", null, null, PageRequest.of(0, 10));
        assertThat(byReg.getTotalElements()).isEqualTo(1);
        assertThat(byReg.getContent().get(0).getStudentName()).isEqualTo("Dinesh Selvan");

        Page<StudentDto> byDeptAndBatch = studentService.searchStudents(null, 1, (short) 2027, PageRequest.of(0, 200));
        assertThat(byDeptAndBatch.getTotalElements()).isGreaterThan(0);
        assertThat(byDeptAndBatch.getContent()).allMatch(s -> s.getDepartmentId() == 1 && s.getBatchYear() == 2027);
    }

    @Test
    void companyCreationWithDepartmentRestrictionAndMultipleRejectionReasons() {
        CompanyDto companyDto = new CompanyDto();
        companyDto.setCompanyName("TechNova");
        companyDto.setJobRole("Software Engineer");
        companyDto.setMinTenth(new BigDecimal("75.00"));
        companyDto.setMinTwelfth(new BigDecimal("75.00"));
        companyDto.setMinCgpa(new BigDecimal("8.00"));
        companyDto.setMaxActiveBacklogs(0);
        companyDto.setEligibleDepartmentIds(Set.of(1, 3)); // Only CSE and IT

        CompanyDto created = companyService.createCompany(companyDto);
        assertThat(created.getCompanyId()).isNotNull();
        assertThat(eligibilityResultRepository.findByCompanyCompanyId(created.getCompanyId())).hasSize(500);

        // Student #10 is EEE (dept 6), 12th 77.89, 10th 79.99, CGPA 5.44, backlogs 1 -> dept + cgpa + backlogs fail
        StudentDto mechOrEee = studentService.getStudentByRegisterNumber("COL20270010");
        EligibilityResultDto eval = eligibilityService.evaluateAndSave(mechOrEee.getStudentId(), created.getCompanyId());
        assertThat(eval.getEligibilityStatus()).isEqualTo(EligibilityStatus.NOT_ELIGIBLE);
        assertThat(eval.getRejectionReason())
                .contains("Department EEE is not eligible")
                .contains("CGPA below 8.00")
                .contains("Active backlogs exceed 0");
    }

    @Test
    void companyCriteriaUpdateRecalculatesWithoutCreatingDuplicates() {
        long initialCount = eligibilityResultRepository.count();

        CompanyDto tcs = companyService.getCompanyById(1);
        tcs.setMinCgpa(new BigDecimal("9.50"));
        companyService.updateCompany(1, tcs);

        // Row count must stay exactly 2,500 (updated in place, no duplicates)
        assertThat(eligibilityResultRepository.count()).isEqualTo(initialCount);

        // Calling evaluateAndSave repeatedly for the same pair never creates a duplicate
        StudentDto s = studentService.getStudentByRegisterNumber("COL20270006"); // CGPA 9.85
        EligibilityResultDto first = eligibilityService.evaluateAndSave(s.getStudentId(), 1);
        EligibilityResultDto second = eligibilityService.evaluateAndSave(s.getStudentId(), 1);
        assertThat(first.getResultId()).isEqualTo(second.getResultId());
        assertThat(eligibilityResultRepository.count()).isEqualTo(initialCount);
        assertThat(second.getEligibilityStatus()).isEqualTo(EligibilityStatus.ELIGIBLE);
    }

    @Test
    void notEligibleStudentContainsSpecificMultipleReasons() {
        StudentDto dto = new StudentDto();
        dto.setRegisterNumber("COL20278888");
        dto.setStudentName("Low Score Student");
        dto.setEmail("low8888@example.edu");
        dto.setDepartmentId(2);
        dto.setBatchYear((short) 2027);
        dto.setTenthPercentage(new BigDecimal("45.00"));
        dto.setTwelfthPercentage(new BigDecimal("48.00"));
        dto.setCgpa(new BigDecimal("5.00"));
        dto.setActiveBacklogs(2);

        StudentDto created = studentService.createStudent(dto);
        EligibilityResultDto tcsResult = eligibilityService.evaluateAndSave(created.getStudentId(), 1);
        assertThat(tcsResult.getEligibilityStatus()).isEqualTo(EligibilityStatus.NOT_ELIGIBLE);
        assertThat(tcsResult.getRejectionReason())
                .contains("10th below 60.00%")
                .contains("12th below 60.00%")
                .contains("CGPA below 6.00")
                .contains("Active backlogs exceed 0");
    }

    @Test
    void excelAndPdfReportsGenerateValidContent() {
        byte[] eligibleXlsx = reportService.exportResultsToExcel(
                "Eligible", 1, null, EligibilityStatus.ELIGIBLE, null, null);
        byte[] notEligibleXlsx = reportService.exportResultsToExcel(
                "Not Eligible", 1, null, EligibilityStatus.NOT_ELIGIBLE, null, null);
        byte[] companySummary = reportService.exportCompanySummaryToExcel();
        byte[] deptSummary = reportService.exportDepartmentSummaryToExcel();
        byte[] pdf = reportService.exportResultsToPdf(
                "Placement Report", 1, null, null, null, null);

        assertThat(eligibleXlsx.length).isGreaterThan(1000);
        assertThat(notEligibleXlsx.length).isGreaterThan(1000);
        assertThat(companySummary.length).isGreaterThan(1000);
        assertThat(deptSummary.length).isGreaterThan(1000);
        // Valid PDF header signature "%PDF"
        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
    }
}
