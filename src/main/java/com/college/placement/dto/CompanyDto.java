package com.college.placement.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

public class CompanyDto {

    private Integer companyId;

    @NotBlank(message = "Company name is required")
    @Size(max = 100, message = "Company name must be at most 100 characters")
    private String companyName;

    @NotBlank(message = "Job role is required")
    @Size(max = 120, message = "Job role must be at most 120 characters")
    private String jobRole;

    @NotNull(message = "Minimum 10th percentage is required")
    @DecimalMin(value = "0.00", message = "Minimum 10th percentage must be between 0 and 100")
    @DecimalMax(value = "100.00", message = "Minimum 10th percentage must be between 0 and 100")
    private BigDecimal minTenth = BigDecimal.ZERO;

    @NotNull(message = "Minimum 12th percentage is required")
    @DecimalMin(value = "0.00", message = "Minimum 12th percentage must be between 0 and 100")
    @DecimalMax(value = "100.00", message = "Minimum 12th percentage must be between 0 and 100")
    private BigDecimal minTwelfth = BigDecimal.ZERO;

    @NotNull(message = "Minimum CGPA is required")
    @DecimalMin(value = "0.00", message = "Minimum CGPA must be between 0 and 10")
    @DecimalMax(value = "10.00", message = "Minimum CGPA must be between 0 and 10")
    private BigDecimal minCgpa = BigDecimal.ZERO;

    @NotNull(message = "Maximum active backlogs is required")
    @Min(value = 0, message = "Maximum active backlogs cannot be negative")
    @Max(value = 50, message = "Maximum active backlogs value is too high")
    private Integer maxActiveBacklogs = 0;

    @Size(max = 255, message = "Criteria notes must be at most 255 characters")
    private String criteriaNotes;

    private Set<Integer> eligibleDepartmentIds = new LinkedHashSet<>();
    private Set<String> eligibleDepartmentCodes = new LinkedHashSet<>();
    private long eligibleCount;
    private long notEligibleCount;

    public CompanyDto() {
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public BigDecimal getMinTenth() {
        return minTenth;
    }

    public void setMinTenth(BigDecimal minTenth) {
        this.minTenth = minTenth;
    }

    public BigDecimal getMinTwelfth() {
        return minTwelfth;
    }

    public void setMinTwelfth(BigDecimal minTwelfth) {
        this.minTwelfth = minTwelfth;
    }

    public BigDecimal getMinCgpa() {
        return minCgpa;
    }

    public void setMinCgpa(BigDecimal minCgpa) {
        this.minCgpa = minCgpa;
    }

    public Integer getMaxActiveBacklogs() {
        return maxActiveBacklogs;
    }

    public void setMaxActiveBacklogs(Integer maxActiveBacklogs) {
        this.maxActiveBacklogs = maxActiveBacklogs;
    }

    public String getCriteriaNotes() {
        return criteriaNotes;
    }

    public void setCriteriaNotes(String criteriaNotes) {
        this.criteriaNotes = criteriaNotes;
    }

    public Set<Integer> getEligibleDepartmentIds() {
        return eligibleDepartmentIds;
    }

    public void setEligibleDepartmentIds(Set<Integer> eligibleDepartmentIds) {
        this.eligibleDepartmentIds = eligibleDepartmentIds != null ? eligibleDepartmentIds : new LinkedHashSet<>();
    }

    public Set<String> getEligibleDepartmentCodes() {
        return eligibleDepartmentCodes;
    }

    public void setEligibleDepartmentCodes(Set<String> eligibleDepartmentCodes) {
        this.eligibleDepartmentCodes = eligibleDepartmentCodes != null ? eligibleDepartmentCodes : new LinkedHashSet<>();
    }

    public long getEligibleCount() {
        return eligibleCount;
    }

    public void setEligibleCount(long eligibleCount) {
        this.eligibleCount = eligibleCount;
    }

    public long getNotEligibleCount() {
        return notEligibleCount;
    }

    public void setNotEligibleCount(long notEligibleCount) {
        this.notEligibleCount = notEligibleCount;
    }
}
