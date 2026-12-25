package com.college.placement.service.strategy;

import com.college.placement.entity.Company;
import com.college.placement.entity.Student;
import java.util.Optional;
import java.util.Set;

/**
 * Strategy interface for polymorphic placement eligibility evaluation.
 * Each implementation validates one configurable criterion without
 * hardcoding any company-specific values.
 */
public interface EligibilityEvaluationStrategy {

    /**
     * Evaluate a single criterion for a student against a company.
     *
     * @param student               student being evaluated
     * @param company               company with configured criteria
     * @param eligibleDepartmentIds department IDs allowed by the company
     * @return {@link Optional#empty()} when satisfied, or a rejection reason message
     */
    Optional<String> evaluate(Student student, Company company, Set<Integer> eligibleDepartmentIds);

    /**
     * Ordering priority for consistent rejection reason formatting.
     */
    int getOrder();
}
