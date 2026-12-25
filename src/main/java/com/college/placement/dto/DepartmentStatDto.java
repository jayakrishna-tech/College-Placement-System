package com.college.placement.dto;

public class DepartmentStatDto {

    private Integer departmentId;
    private String departmentCode;
    private String departmentName;
    private long totalStudents;
    private long eligibleStudents;
    private long notEligibleStudents;

    public DepartmentStatDto() {
    }

    public DepartmentStatDto(Integer departmentId, String departmentCode, String departmentName,
                             long totalStudents, long eligibleStudents) {
        this.departmentId = departmentId;
        this.departmentCode = departmentCode;
        this.departmentName = departmentName;
        this.totalStudents = totalStudents;
        this.eligibleStudents = eligibleStudents;
        this.notEligibleStudents = Math.max(0, totalStudents - eligibleStudents);
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public long getEligibleStudents() {
        return eligibleStudents;
    }

    public long getNotEligibleStudents() {
        return notEligibleStudents;
    }
}
