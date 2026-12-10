package com.example.sharedoffice.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.sharedoffice.AppContainer;
import com.example.sharedoffice.R;
import com.example.sharedoffice.model.Role;
import com.example.sharedoffice.util.AppExecutors;
import com.example.sharedoffice.util.ThemeManager;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {
    private AppContainer app;
    private TextInputEditText etEmail, etPassword;
    private TextView tvError;
    private Button btnEmployee, btnManager;

    private final ActivityResultLauncher<Intent> registerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    etEmail.setText(result.getData().getStringExtra(RegisterActivity.EXTRA_EMAIL));
                    etPassword.setText("");
                    Toast.makeText(this, "Account created. Log in with the employee button.",
                            Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        app = AppContainer.get(this);
        if (app.session.isLoggedIn()) {          // already signed in: skip the login screen
            openDashboard();
            return;
        }
        setContentView(R.layout.activity_login);
        ThemeManager.bindToggle(this, findViewById(R.id.btnTheme));   // sun / moon button

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        btnEmployee = findViewById(R.id.btnLoginEmployee);
        btnManager = findViewById(R.id.btnLoginManager);

        btnEmployee.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.employee_accent)));
        btnManager.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.manager_accent)));
        btnEmployee.setOnClickListener(v -> attempt(Role.EMPLOYEE));
        btnManager.setOnClickListener(v -> attempt(Role.MANAGER));
        findViewById(R.id.tvRegister).setOnClickListener(v ->
                registerLauncher.launch(new Intent(this, RegisterActivity.class)));
    }

    private void attempt(Role requestedRole) {
        tvError.setVisibility(TextView.GONE);
        final String email = text(etEmail);
        final String password = text(etPassword);
        setBusy(true);

        AppExecutors.async(() -> app.auth.login(email, password, requestedRole), result -> {
            if (isFinishing() || isDestroyed()) return;
            setBusy(false);
            if (result == null) {
                showError("Something went wrong. Please try again.");
            } else if (!result.ok) {
                showError(result.message);
            } else {
                app.session.login(result.data);
                openDashboard();
            }
        });
    }

    private void setBusy(boolean busy) {
        btnEmployee.setEnabled(!busy);
        btnManager.setEnabled(!busy);
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(TextView.VISIBLE);
    }

    private String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString();
    }

    private void openDashboard() {
        Intent i = new Intent(this, DashboardActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
