package com.example.sharedoffice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sharedoffice.AppContainer;
import com.example.sharedoffice.R;
import com.example.sharedoffice.util.AppExecutors;
import com.example.sharedoffice.util.ThemeManager;
import com.google.android.material.textfield.TextInputEditText;

/** "Not registered yet? Register here": creates an EMPLOYEE account in the local database. */
public class RegisterActivity extends AppCompatActivity {
    public static final String EXTRA_EMAIL = "email";

    private AppContainer app;
    private TextInputEditText etName, etEmail, etPassword, etConfirm;
    private TextView tvError;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        app = AppContainer.get(this);
        setContentView(R.layout.activity_register);
        ThemeManager.bindToggle(this, findViewById(R.id.btnTheme));

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        tvError = findViewById(R.id.tvError);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> register());
        findViewById(R.id.tvLogin).setOnClickListener(v -> finish());
    }

    private void register() {
        tvError.setVisibility(TextView.GONE);
        final String name = text(etName);
        final String email = text(etEmail);
        final String password = text(etPassword);
        final String confirm = text(etConfirm);
        btnRegister.setEnabled(false);

        AppExecutors.async(() -> app.auth.register(name, email, password, confirm), result -> {
            if (isFinishing() || isDestroyed()) return;
            btnRegister.setEnabled(true);
            if (result == null) {
                showError("Something went wrong. Please try again.");
            } else if (!result.ok) {
                showError(result.message);
            } else {
                Intent data = new Intent().putExtra(EXTRA_EMAIL, result.data.email);
                setResult(RESULT_OK, data);                 // login screen fills in the email
                finish();
            }
        });
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(TextView.VISIBLE);
    }

    private String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString();   // passwords are not trimmed
    }
}
