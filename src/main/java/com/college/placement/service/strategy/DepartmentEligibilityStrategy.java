package com.college.placement.service.strategy;

import com.college.placement.entity.Company;
import com.college.placement.entity.Department;
import com.college.placement.entity.Student;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class DepartmentEligibilityStrategy implements EligibilityEvaluationStrategy {

    @Override
    public Optional<String> evaluate(Student student, Company company, Set<Integer> eligibleDepartmentIds) {
        if (eligibleDepartmentIds == null || eligibleDepartmentIds.isEmpty()) {
            return Optional.of("No eligible departments configured for company");
        }
        Department dept = student.getDepartment();
        if (dept == null || !eligibleDepartmentIds.contains(dept.getDepartmentId())) {
            String code = dept != null ? dept.getDepartmentCode() : "Unknown";
            return Optional.of("Department " + code + " is not eligible");
        }
        return Optional.empty();
    }

    @Override
    public int getOrder() {
        return 1;
    }
}
