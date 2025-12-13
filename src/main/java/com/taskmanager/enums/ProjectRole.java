package com.taskmanager.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ProjectRole {
    OWNER,
    MEMBER,
    VIEWER;

    @JsonValue
    public String toValue() {
        return this.name();
    }

    @JsonCreator
    public static ProjectRole fromValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("ProjectRole cannot be null or empty");
        }

        try {
            return ProjectRole.valueOf(value.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid ProjectRole: '" + value + "'. " +
                            "Valid values are: OWNER, MEMBER, VIEWER"
            );
        }
    }
}