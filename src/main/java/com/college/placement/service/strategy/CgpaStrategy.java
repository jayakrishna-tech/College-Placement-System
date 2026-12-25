package com.college.placement.service.strategy;

import com.college.placement.entity.Company;
import com.college.placement.entity.Student;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class CgpaStrategy implements EligibilityEvaluationStrategy {

    @Override
    public Optional<String> evaluate(Student student, Company company, Set<Integer> eligibleDepartmentIds) {
        BigDecimal required = company.getMinCgpa();
        BigDecimal actual = student.getCgpa();
        if (required == null || required.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }
        if (actual == null || actual.compareTo(required) < 0) {
            return Optional.of(String.format("CGPA below %.2f", required));
        }
        return Optional.empty();
    }

    @Override
    public int getOrder() {
        return 4;
    }
}
