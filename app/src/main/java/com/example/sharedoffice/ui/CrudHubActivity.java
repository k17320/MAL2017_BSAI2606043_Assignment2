package com.example.sharedoffice.ui;

import android.content.Intent;
import android.os.Bundle;

import com.example.sharedoffice.R;
import com.example.sharedoffice.model.Role;

/** Choose where the CRUD test the local database (SQL lite) or the REST API. Manager only. */
public class CrudHubActivity extends BaseActivity {
    @Override
    protected Role requiredRole() { return Role.MANAGER; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!authorized) return;
        setContentView(R.layout.activity_crud_hub);
        setupHeader("CRUD testing");

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.cardLocal).setOnClickListener(v -> open(CrudActivity.MODE_LOCAL));
        findViewById(R.id.cardApi).setOnClickListener(v -> open(CrudActivity.MODE_API));
    }

    private void open(String mode) {
        startActivity(new Intent(this, CrudActivity.class).putExtra(CrudActivity.EXTRA_MODE, mode));
    }
}
