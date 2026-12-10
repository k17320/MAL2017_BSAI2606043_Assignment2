package com.example.sharedoffice.policy;

import com.example.sharedoffice.model.Role;

/** Factory: add a new role by adding a policy class here, with no change to the screens. */
public final class RolePolicies {
    private static final RolePolicy EMPLOYEE = new EmployeePolicy();
    private static final RolePolicy MANAGER = new ManagerPolicy();

    private RolePolicies() {}

    public static RolePolicy of(Role role) {
        return role == Role.MANAGER ? MANAGER : EMPLOYEE;
    }
}
