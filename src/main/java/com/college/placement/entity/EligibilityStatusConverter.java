package com.college.placement.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Converts EligibilityStatus enum constants to the exact database string
 * values ('ELIGIBLE' and 'NOT ELIGIBLE') stored in eligibility_results.
 */
@Converter(autoApply = true)
public class EligibilityStatusConverter implements AttributeConverter<EligibilityStatus, String> {

    @Override
    public String convertToDatabaseColumn(EligibilityStatus attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public EligibilityStatus convertToEntityAttribute(String dbData) {
        return dbData == null ? null : EligibilityStatus.fromDatabaseValue(dbData);
    }
}
