package com.example.sharedoffice.policy;

import com.example.sharedoffice.R;

public class EmployeePolicy implements RolePolicy {
    @Override public int navMenuRes() { return R.menu.menu_employee_nav; }
    @Override public boolean canBookForOthers() { return false; }
    @Override public boolean canManageRequests() { return false; }
    @Override public boolean canUseCrudTools() { return false; }
    @Override public String roomsTitle() { return "Available rooms"; }
    @Override public String requestTitle() { return "Request booking"; }
    @Override public String submitLabel() { return "Submit request"; }
    @Override public int accentColorRes() { return R.color.employee_accent; }
    @Override public int lightColorRes() { return R.color.employee_light; }
    @Override public int darkColorRes() { return R.color.employee_dark; }
}
