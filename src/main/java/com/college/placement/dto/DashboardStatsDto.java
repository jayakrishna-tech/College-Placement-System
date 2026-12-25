package com.college.placement.dto;

import java.util.List;

public class DashboardStatsDto {

    private long totalStudents;
    private long eligibleStudentsDistinct;
    private long notEligibleStudentsDistinct;
    private long totalCompanies;
    private long totalEvaluations;
    private long totalEligibleEvaluations;
    private long totalNotEligibleEvaluations;
    private List<DepartmentStatDto> departmentStats;
    private List<CompanyStatDto> companyStats;
    private List<EligibilityResultDto> recentActivity;

    public DashboardStatsDto() {
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getEligibleStudentsDistinct() {
        return eligibleStudentsDistinct;
    }

    public void setEligibleStudentsDistinct(long eligibleStudentsDistinct) {
        this.eligibleStudentsDistinct = eligibleStudentsDistinct;
    }

    public long getNotEligibleStudentsDistinct() {
        return notEligibleStudentsDistinct;
    }

    public void setNotEligibleStudentsDistinct(long notEligibleStudentsDistinct) {
        this.notEligibleStudentsDistinct = notEligibleStudentsDistinct;
    }

    public long getTotalCompanies() {
        return totalCompanies;
    }

    public void setTotalCompanies(long totalCompanies) {
        this.totalCompanies = totalCompanies;
    }

    public long getTotalEvaluations() {
        return totalEvaluations;
    }

    public void setTotalEvaluations(long totalEvaluations) {
        this.totalEvaluations = totalEvaluations;
    }

    public long getTotalEligibleEvaluations() {
        return totalEligibleEvaluations;
    }

    public void setTotalEligibleEvaluations(long totalEligibleEvaluations) {
        this.totalEligibleEvaluations = totalEligibleEvaluations;
    }

    public long getTotalNotEligibleEvaluations() {
        return totalNotEligibleEvaluations;
    }

    public void setTotalNotEligibleEvaluations(long totalNotEligibleEvaluations) {
        this.totalNotEligibleEvaluations = totalNotEligibleEvaluations;
    }

    public List<DepartmentStatDto> getDepartmentStats() {
        return departmentStats;
    }

    public void setDepartmentStats(List<DepartmentStatDto> departmentStats) {
        this.departmentStats = departmentStats;
    }

    public List<CompanyStatDto> getCompanyStats() {
        return companyStats;
    }

    public void setCompanyStats(List<CompanyStatDto> companyStats) {
        this.companyStats = companyStats;
    }

    public List<EligibilityResultDto> getRecentActivity() {
        return recentActivity;
    }

    public void setRecentActivity(List<EligibilityResultDto> recentActivity) {
        this.recentActivity = recentActivity;
    }
}
