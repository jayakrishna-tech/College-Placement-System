package com.college.placement.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * DTO for a one-shot manual eligibility check without persisting any record.
 * Allows entering marks/CGPA/backlogs and selecting a company to instantly
 * see eligibility against that company's criteria.
 */
public class ManualEligibilityCheckDto {

    private String studentName;

    @NotNull(message = "Department is required")
    private Integer departmentId;

    @NotNull(message = "10th percentage is required")
    @DecimalMin(value = "0.00", message = "10th percentage must be between 0 and 100")
    @DecimalMax(value = "100.00", message = "10th percentage must be between 0 and 100")
    private BigDecimal tenthPercentage;

    @NotNull(message = "12th percentage is required")
    @DecimalMin(value = "0.00", message = "12th percentage must be between 0 and 100")
    @DecimalMax(value = "100.00", message = "12th percentage must be between 0 and 100")
    private BigDecimal twelfthPercentage;

    @NotNull(message = "CGPA is required")
    @DecimalMin(value = "0.00", message = "CGPA must be between 0 and 10")
    @DecimalMax(value = "10.00", message = "CGPA must be between 0 and 10")
    private BigDecimal cgpa;

    @NotNull(message = "Active backlogs is required")
    @Min(value = 0, message = "Active backlogs cannot be negative")
    @Max(value = 50, message = "Active backlogs value is too high")
    private Integer activeBacklogs = 0;

    @NotNull(message = "Company is required")
    private Integer companyId;

    private String batchYear;

    public ManualEligibilityCheckDto() {
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public BigDecimal getTenthPercentage() {
        return tenthPercentage;
    }

    public void setTenthPercentage(BigDecimal tenthPercentage) {
        this.tenthPercentage = tenthPercentage;
    }

    public BigDecimal getTwelfthPercentage() {
        return twelfthPercentage;
    }

    public void setTwelfthPercentage(BigDecimal twelfthPercentage) {
        this.twelfthPercentage = twelfthPercentage;
    }

    public BigDecimal getCgpa() {
        return cgpa;
    }

    public void setCgpa(BigDecimal cgpa) {
        this.cgpa = cgpa;
    }

    public Integer getActiveBacklogs() {
        return activeBacklogs;
    }

    public void setActiveBacklogs(Integer activeBacklogs) {
        this.activeBacklogs = activeBacklogs;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public String getBatchYear() {
        return batchYear;
    }

    public void setBatchYear(String batchYear) {
        this.batchYear = batchYear;
    }
}
