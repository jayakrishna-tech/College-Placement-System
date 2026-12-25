package com.college.placement.entity;

public enum Role {
    ADMIN("Administrator"),
    STUDENT("Student");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String asAuthority() {
        return "ROLE_" + name();
    }
}
