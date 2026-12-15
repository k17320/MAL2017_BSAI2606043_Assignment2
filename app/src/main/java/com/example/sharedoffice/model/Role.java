package com.example.sharedoffice.model;

public enum Role {
    EMPLOYEE, MANAGER;

    /** Unknown values fall back to EMPLOYEE (least privilege granded). */
    public static Role from(String value) {
        return "MANAGER".equals(value) ? MANAGER : EMPLOYEE;
    }
}
