package com.college.placement.entity;

/**
 * Maps cleanly to MySQL ENUM('ELIGIBLE','NOT ELIGIBLE') via EligibilityStatusConverter.
 */
public enum EligibilityStatus {
    ELIGIBLE("ELIGIBLE", "Eligible"),
    NOT_ELIGIBLE("NOT ELIGIBLE", "Not Eligible");

    private final String databaseValue;
    private final String displayName;

    EligibilityStatus(String databaseValue, String displayName) {
        this.databaseValue = databaseValue;
        this.displayName = displayName;
    }

    public String getDatabaseValue() {
        return databaseValue;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isEligible() {
        return this == ELIGIBLE;
    }

    public static EligibilityStatus fromDatabaseValue(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim().toUpperCase();
        for (EligibilityStatus status : values()) {
            if (status.databaseValue.equals(normalized) || status.name().equals(normalized)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown eligibility status: " + value);
    }
}
