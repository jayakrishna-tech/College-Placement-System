package com.college.placement.service.strategy;

import com.college.placement.entity.Company;
import com.college.placement.entity.Student;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

/**
 * Abstract template-method superclass shared by percentage-based criteria strategies.
 */
public abstract class AbstractPercentageStrategy implements EligibilityEvaluationStrategy {

    @Override
    public final Optional<String> evaluate(Student student, Company company, Set<Integer> eligibleDepartmentIds) {
        BigDecimal required = getRequiredPercentage(company);
        BigDecimal actual = getStudentPercentage(student);
        if (required == null || required.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }
        if (actual == null || actual.compareTo(required) < 0) {
            return Optional.of(String.format("%s below %.2f%%", getLabel(), required));
        }
        return Optional.empty();
    }

    protected abstract String getLabel();

    protected abstract BigDecimal getStudentPercentage(Student student);

    protected abstract BigDecimal getRequiredPercentage(Company company);
}
