package com.example.sharedoffice.policy;

/** Strategy: everything that differs between the employee and the manager. */
public interface RolePolicy {
    int navMenuRes();
    boolean canBookForOthers();
    boolean canManageRequests();
    /** Opens the CRUD testing tools (local database / REST API) from the dashboard. */
    boolean canUseCrudTools();
    String roomsTitle();
    String requestTitle();
    String submitLabel();
    int accentColorRes();
    int lightColorRes();
    int darkColorRes();
}
