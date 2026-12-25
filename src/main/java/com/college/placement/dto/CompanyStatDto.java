package com.college.placement.dto;

public class CompanyStatDto {

    private Integer companyId;
    private String companyName;
    private String jobRole;
    private long eligibleCount;
    private long notEligibleCount;

    public CompanyStatDto() {
    }

    public CompanyStatDto(Integer companyId, String companyName, String jobRole,
                          long eligibleCount, long notEligibleCount) {
        this.companyId = companyId;
        this.companyName = companyName;
        this.jobRole = jobRole;
        this.eligibleCount = eligibleCount;
        this.notEligibleCount = notEligibleCount;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getJobRole() {
        return jobRole;
    }

    public long getEligibleCount() {
        return eligibleCount;
    }

    public long getNotEligibleCount() {
        return notEligibleCount;
    }

    public long getTotalChecked() {
        return eligibleCount + notEligibleCount;
    }

    public double getEligibilityRate() {
        long total = getTotalChecked();
        return total == 0 ? 0.0 : Math.round((eligibleCount * 1000.0) / total) / 10.0;
    }
}
