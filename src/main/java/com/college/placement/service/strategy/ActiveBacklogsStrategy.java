package com.college.placement.service.strategy;

import com.college.placement.entity.Company;
import com.college.placement.entity.Student;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class ActiveBacklogsStrategy implements EligibilityEvaluationStrategy {

    @Override
    public Optional<String> evaluate(Student student, Company company, Set<Integer> eligibleDepartmentIds) {
        int maxAllowed = company.getMaxActiveBacklogs() != null ? company.getMaxActiveBacklogs() : 0;
        int actual = student.getActiveBacklogs() != null ? student.getActiveBacklogs() : 0;
        if (actual > maxAllowed) {
            return Optional.of("Active backlogs exceed " + maxAllowed);
        }
        return Optional.empty();
    }

    @Override
    public int getOrder() {
        return 5;
    }
}
