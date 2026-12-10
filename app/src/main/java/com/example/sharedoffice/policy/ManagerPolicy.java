package com.example.sharedoffice.policy;

import com.example.sharedoffice.R;

public class ManagerPolicy implements RolePolicy {
    @Override public int navMenuRes() { return R.menu.menu_manager_nav; }
    @Override public boolean canBookForOthers() { return true; }
    @Override public boolean canManageRequests() { return true; }
    @Override public boolean canUseCrudTools() { return true; }
    @Override public String roomsTitle() { return "Room status"; }
    @Override public String requestTitle() { return "Book room"; }
    @Override public String submitLabel() { return "Confirm booking"; }
    @Override public int accentColorRes() { return R.color.manager_accent; }
    @Override public int lightColorRes() { return R.color.manager_light; }
    @Override public int darkColorRes() { return R.color.manager_dark; }
}
