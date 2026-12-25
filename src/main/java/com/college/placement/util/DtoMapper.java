package com.college.placement.util;

import com.college.placement.dto.CompanyDto;
import com.college.placement.dto.EligibilityResultDto;
import com.college.placement.dto.StudentDto;
import com.college.placement.entity.Company;
import com.college.placement.entity.Department;
import com.college.placement.entity.EligibilityResult;
import com.college.placement.entity.Student;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.stream.Collectors;

/**
 * Stateless mapper utility translating JPA entities to DTOs and back.
 */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static StudentDto toStudentDto(Student student) {
        StudentDto dto = new StudentDto();
        dto.setStudentId(student.getStudentId());
        dto.setRegisterNumber(student.getRegisterNumber());
        dto.setStudentName(student.getStudentName());
        dto.setEmail(student.getEmail());
        if (student.getDepartment() != null) {
            dto.setDepartmentId(student.getDepartment().getDepartmentId());
            dto.setDepartmentName(student.getDepartment().getDepartmentName());
            dto.setDepartmentCode(student.getDepartment().getDepartmentCode());
        }
        dto.setBatchYear(student.getBatchYear());
        dto.setTenthPercentage(student.getTenthPercentage());
        dto.setTwelfthPercentage(student.getTwelfthPercentage());
        dto.setCgpa(student.getCgpa());
        dto.setActiveBacklogs(student.getActiveBacklogs());
        dto.setCreatedAt(student.getCreatedAt());
        return dto;
    }

    public static CompanyDto toCompanyDto(Company company) {
        CompanyDto dto = new CompanyDto();
        dto.setCompanyId(company.getCompanyId());
        dto.setCompanyName(company.getCompanyName());
        dto.setJobRole(company.getJobRole());
        dto.setMinTenth(company.getMinTenth());
        dto.setMinTwelfth(company.getMinTwelfth());
        dto.setMinCgpa(company.getMinCgpa());
        dto.setMaxActiveBacklogs(company.getMaxActiveBacklogs());
        dto.setCriteriaNotes(company.getCriteriaNotes());

        var sortedDepartments = company.getEligibleDepartments().stream()
                .sorted(Comparator.comparing(Department::getDepartmentId))
                .toList();
        dto.setEligibleDepartmentIds(sortedDepartments.stream()
                .map(Department::getDepartmentId)
                .collect(Collectors.toCollection(LinkedHashSet::new)));
        dto.setEligibleDepartmentCodes(sortedDepartments.stream()
                .map(Department::getDepartmentCode)
                .collect(Collectors.toCollection(LinkedHashSet::new)));
        return dto;
    }

    public static EligibilityResultDto toEligibilityResultDto(EligibilityResult result) {
        EligibilityResultDto dto = new EligibilityResultDto();
        dto.setResultId(result.getResultId());
        dto.setEligibilityStatus(result.getEligibilityStatus());
        dto.setRejectionReason(result.getRejectionReason());
        dto.setCheckedAt(result.getCheckedAt());

        Student student = result.getStudent();
        if (student != null) {
            dto.setStudentId(student.getStudentId());
            dto.setRegisterNumber(student.getRegisterNumber());
            dto.setStudentName(student.getStudentName());
            dto.setEmail(student.getEmail());
            dto.setBatchYear(student.getBatchYear());
            dto.setTenthPercentage(student.getTenthPercentage());
            dto.setTwelfthPercentage(student.getTwelfthPercentage());
            dto.setCgpa(student.getCgpa());
            dto.setActiveBacklogs(student.getActiveBacklogs());
            if (student.getDepartment() != null) {
                dto.setDepartmentCode(student.getDepartment().getDepartmentCode());
                dto.setDepartmentName(student.getDepartment().getDepartmentName());
            }
        }

        Company company = result.getCompany();
        if (company != null) {
            dto.setCompanyId(company.getCompanyId());
            dto.setCompanyName(company.getCompanyName());
            dto.setJobRole(company.getJobRole());
            dto.setMinTenth(company.getMinTenth());
            dto.setMinTwelfth(company.getMinTwelfth());
            dto.setMinCgpa(company.getMinCgpa());
            dto.setMaxActiveBacklogs(company.getMaxActiveBacklogs());
        }
        return dto;
    }
}
