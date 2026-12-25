package com.college.placement.service;

import com.college.placement.dto.EligibilityResultDto;
import com.college.placement.entity.Company;
import com.college.placement.entity.EligibilityStatus;
import com.college.placement.entity.Student;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Abstraction for dynamic, criteria-driven eligibility evaluation and querying.
 * Demonstrates Interfaces and Method Overloading.
 */
public interface EligibilityService {

    /**
     * Evaluate a student against a company and upsert the result into eligibility_results.
     */
    EligibilityResultDto evaluateAndSave(Integer studentId, Integer companyId);

    /**
     * Overloaded variant accepting loaded entities (avoids redundant queries in batch runs).
     */
    EligibilityResultDto evaluateAndSave(Student student, Company company);

    /**
     * Recalculate eligibility for every student against the given company.
     *
     * @return number of student-company records created or updated
     */
    int evaluateAllForCompany(Integer companyId);

    /**
     * Recalculate eligibility for a single student across all companies.
     *
     * @return number of student-company records created or updated
     */
    int evaluateStudentForAllCompanies(Integer studentId);

    /**
     * Recalculate eligibility for all students across all companies.
     *
     * @return total number of records created or updated
     */
    int evaluateAll();

    Page<EligibilityResultDto> searchResults(Integer companyId, Integer departmentId,
                                             EligibilityStatus status, Short batchYear,
                                             String keyword, Pageable pageable);

    List<EligibilityResultDto> findAllMatching(Integer companyId, Integer departmentId,
                                               EligibilityStatus status, Short batchYear,
                                               String keyword);

    List<EligibilityResultDto> getResultsForStudent(Integer studentId);

    /**
     * Evaluate a student against a company WITHOUT persisting the result.
     * Used for manual / quick eligibility checks.
     */
    EligibilityResultDto evaluateOnly(Student student, Company company);
}
