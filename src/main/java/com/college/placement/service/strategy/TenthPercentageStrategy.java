package com.college.placement.service.strategy;

import com.college.placement.entity.Company;
import com.college.placement.entity.Student;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class TenthPercentageStrategy extends AbstractPercentageStrategy {

    @Override
    protected String getLabel() {
        return "10th";
    }

    @Override
    protected BigDecimal getStudentPercentage(Student student) {
        return student.getTenthPercentage();
    }

    @Override
    protected BigDecimal getRequiredPercentage(Company company) {
        return company.getMinTenth();
    }

    @Override
    public int getOrder() {
        return 2;
    }
}
