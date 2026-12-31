package com.photostudio.enums;

public enum Role {

    ROLE_ADMIN("Studio Administrator"),
    ROLE_PHOTOGRAPHER("Lead Photographer"),
    ROLE_CUSTOMER("Studio Client");

    private final String description;

    Role(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Returns the role name without the "ROLE_" prefix
     * (useful when configuring Spring Security's .hasRole() method).
     */
    public String getShortName() {
        return this.name().replace("ROLE_", "");
    }
}
