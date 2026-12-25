package com.college.placement.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StudentDto {

    private Integer studentId;

    @NotBlank(message = "Register number is required")
    @Size(max = 30, message = "Register number must be at most 30 characters")
    private String registerNumber;

    @NotBlank(message = "Student name is required")
    @Size(max = 100, message = "Student name must be at most 100 characters")
    private String studentName;

    @Email(message = "Enter a valid email address")
    @Size(max = 150, message = "Email must be at most 150 characters")
    private String email;

    @NotNull(message = "Department is required")
    private Integer departmentId;

    private String departmentName;
    private String departmentCode;

    @NotNull(message = "Batch year is required")
    @Min(value = 2000, message = "Batch year must be 2000 or later")
    @Max(value = 2100, message = "Batch year must be 2100 or earlier")
    private Short batchYear;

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

    @NotNull(message = "Active backlogs count is required")
    @Min(value = 0, message = "Active backlogs cannot be negative")
    @Max(value = 50, message = "Active backlogs value is too high")
    private Integer activeBacklogs = 0;

    private LocalDateTime createdAt;

    public StudentDto() {
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public String getRegisterNumber() {
        return registerNumber;
    }

    public void setRegisterNumber(String registerNumber) {
        this.registerNumber = registerNumber;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public Short getBatchYear() {
        return batchYear;
    }

    public void setBatchYear(Short batchYear) {
        this.batchYear = batchYear;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
