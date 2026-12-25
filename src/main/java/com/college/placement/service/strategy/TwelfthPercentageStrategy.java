package com.college.placement.service.strategy;

import com.college.placement.entity.Company;
import com.college.placement.entity.Student;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class TwelfthPercentageStrategy extends AbstractPercentageStrategy {

    @Override
    protected String getLabel() {
        return "12th";
    }

    @Override
    protected BigDecimal getStudentPercentage(Student student) {
        return student.getTwelfthPercentage();
    }

    @Override
    protected BigDecimal getRequiredPercentage(Company company) {
        return company.getMinTwelfth();
    }

    @Override
    public int getOrder() {
        return 3;
    }
}
