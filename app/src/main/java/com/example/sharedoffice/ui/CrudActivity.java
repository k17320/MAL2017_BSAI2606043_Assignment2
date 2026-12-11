package com.example.sharedoffice.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sharedoffice.R;
import com.example.sharedoffice.api.ApiConstants;
import com.example.sharedoffice.api.ApiClient;
import com.example.sharedoffice.api.ApiService;
import com.example.sharedoffice.crud.ApiCrudDataSource;
import com.example.sharedoffice.crud.CrudDataSource;
import com.example.sharedoffice.crud.CrudUser;
import com.example.sharedoffice.crud.CrudValidator;
import com.example.sharedoffice.crud.LocalCrudDataSource;
import com.example.sharedoffice.model.Role;
import com.example.sharedoffice.util.ResultCallback;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

/**
 * One CRUD screen for both data sources. It only talks to CrudDataSource,
 * so the same code send to local sandbox database and the REST API. Manager only.
 */
public class CrudActivity extends BaseActivity implements CrudUserAdapter.Listener {
    public static final String EXTRA_MODE = "mode";
    public static final String MODE_LOCAL = "local";
    public static final String MODE_API = "api";
    private static final String PREFS = "crud_prefs";
    private static final String KEY_STUDENT_ID = "student_id";

    private boolean apiMode;
    private CrudDataSource source;
    private ApiCrudDataSource apiSource;      // same object as source, when in API mode

    private TextInputEditText etStudentId;
    private TextView tvConnection, tvStatus, tvEmpty;
    private ProgressBar progress;
    private Button btnTest, btnCreateStudent, btnRefresh, btnAdd;
    private CrudUserAdapter adapter;

    @Override
    protected Role requiredRole() { return Role.MANAGER; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!authorized) return;
        setContentView(R.layout.activity_crud);
        apiMode = MODE_API.equals(getIntent().getStringExtra(EXTRA_MODE));
        setupHeader(apiMode ? "CRUD: REST API" : "CRUD: Local database");

        etStudentId = findViewById(R.id.etStudentId);
        tvConnection = findViewById(R.id.tvConnection);
        tvStatus = findViewById(R.id.tvStatus);
        tvEmpty = findViewById(R.id.tvEmpty);
        progress = findViewById(R.id.progress);
        btnTest = findViewById(R.id.btnTestConnection);
        btnCreateStudent = findViewById(R.id.btnCreateStudent);
        btnRefresh = findViewById(R.id.btnRefresh);
        btnAdd = findViewById(R.id.btnAdd);

        adapter = new CrudUserAdapter(this);
        RecyclerView list = findViewById(R.id.recycler);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        TextView title = findViewById(R.id.tvModeTitle);
        TextView sub = findViewById(R.id.tvModeSub);
        if (apiMode) {
            title.setText("RESTful API (Volley)");
            sub.setText("Server: " + ApiConstants.BASE_URL);
            findViewById(R.id.cardApiTools).setVisibility(View.VISIBLE);
            etStudentId.setText(getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_STUDENT_ID, ""));
            apiSource = new ApiCrudDataSource(this, this::studentId);
            source = apiSource;
        } else {
            title.setText("Local database (SQLite)");
            sub.setText("Stored in " + com.example.sharedoffice.crud.CrudDatabaseHelper.DB_NAME
                    + ", separate from the shared office data.");
            source = new LocalCrudDataSource(this);
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnRefresh.setOnClickListener(v -> refresh());
        btnAdd.setOnClickListener(v -> showUserDialog(null));
        btnTest.setOnClickListener(v -> testConnection());
        btnCreateStudent.setOnClickListener(v -> createStudentDatabase());

        if (!apiMode) refresh();              // the API needs a student ID first, so it waits for a tap
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (apiMode) ApiClient.getInstance(this).cancelAll(ApiService.TAG);   // stop requests nobody will read
    }

    // ------------------------------------------------------------------ API-only actions

    private String studentId() {
        String id = etStudentId.getText() == null ? "" : etStudentId.getText().toString().trim();
        getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_STUDENT_ID, id).apply();
        return id;
    }

    private void testConnection() {
        setBusy(true);
        tvConnection.setTextColor(getColor(R.color.office_text_secondary));
        tvConnection.setText("Testing...");
        apiSource.testConnection(new ResultCallback<String>() {
            @Override public void onSuccess(String message) {
                if (gone()) return;
                setBusy(false);
                tvConnection.setTextColor(getColor(R.color.pill_green_fg));
                tvConnection.setText(message);
            }
            @Override public void onError(String message) {
                if (gone()) return;
                setBusy(false);
                tvConnection.setTextColor(getColor(R.color.danger));
                tvConnection.setText("Not connected. " + message);
            }
        });
    }

    private void createStudentDatabase() {
        setBusy(true);
        apiSource.createStudentDatabase(operationCallback());
    }

    // ------------------------------------------------------------------ Read

    private void refresh() {
        setBusy(true);
        source.readAll(new ResultCallback<List<CrudUser>>() {
            @Override public void onSuccess(List<CrudUser> users) {
                if (gone()) return;
                setBusy(false);
                adapter.submit(users);
                tvEmpty.setVisibility(users.isEmpty() ? View.VISIBLE : View.GONE);
                showStatus("Read " + users.size() + " user(s) from the " + source.label() + ".", false);
            }
            @Override public void onError(String message) {
                if (gone()) return;
                setBusy(false);
                showStatus(message, true);
            }
        });
    }

    // ------------------------------------------------------------------ Create / Update (form)

    @Override
    public void onEdit(CrudUser user) { showUserDialog(user); }

    private void showUserDialog(@Nullable CrudUser existing) {
        final boolean edit = existing != null;
        View form = getLayoutInflater().inflate(R.layout.dialog_crud_user, null);
        TextInputEditText etUserId = form.findViewById(R.id.etUserId);
        TextInputEditText etUsername = form.findViewById(R.id.etUsername);
        TextInputEditText etPassword = form.findViewById(R.id.etPassword);
        TextInputEditText etFirst = form.findViewById(R.id.etFirst);
        TextInputEditText etLast = form.findViewById(R.id.etLast);
        TextInputEditText etEmail = form.findViewById(R.id.etEmail);
        TextInputEditText etContact = form.findViewById(R.id.etContact);
        TextInputLayout tilUserId = form.findViewById(R.id.tilUserId);
        TextInputLayout tilPassword = form.findViewById(R.id.tilPassword);
        Spinner spType = form.findViewById(R.id.spType);
        TextView tvError = form.findViewById(R.id.tvDialogError);

        spType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                CrudValidator.USER_TYPES));

        if (edit) {
            etUserId.setText(existing.id);
            etUsername.setText(existing.username);
            etFirst.setText(existing.firstname);
            etLast.setText(existing.lastname);
            etEmail.setText(existing.email);
            etContact.setText(existing.contact);
            tilPassword.setHint("New password (leave blank to keep)");
            for (int i = 0; i < CrudValidator.USER_TYPES.length; i++) {
                if (CrudValidator.USER_TYPES[i].equals(existing.usertype)) spType.setSelection(i);
            }
        }
        // On the server the user ID can be missing from the list reply, so it can be typed here.
        tilUserId.setVisibility(View.GONE);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(edit ? "Edit user" : "Add user")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(edit ? "Save" : "Create", null)   // set below so errors keep the dialog open
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String id = edit ? existing.id : "";
            CrudUser u = new CrudUser(id, trimmed(etUsername), raw(etPassword), trimmed(etFirst),
                    trimmed(etLast), trimmed(etEmail), trimmed(etContact),
                    (String) spType.getSelectedItem());
            String error = CrudValidator.validate(u, !edit);
            if (error == null && apiMode && edit && id.isEmpty()) {
                error = "Enter the user ID the server uses for this user.";
            }
            if (error != null) {
                tvError.setText(error);
                tvError.setVisibility(View.VISIBLE);
                return;
            }
            dialog.dismiss();
            setBusy(true);
            if (edit) source.update(u, operationCallback());
            else source.create(u, operationCallback());
        }));
        dialog.show();
    }

    // ------------------------------------------------------------------ Delete (with confirmation)

    @Override
    public void onDelete(CrudUser user) {
        new AlertDialog.Builder(this)
                .setTitle("Delete this user?")
                .setMessage(user.fullName() + " (@" + user.username + ")\n\nThis only deletes test data in the "
                        + source.label() + ".")
                .setNegativeButton("Keep user", null)
                .setPositiveButton("Yes, delete", (d, w) -> {
                    setBusy(true);
                    source.delete(user, operationCallback());
                })
                .show();
    }

    // ------------------------------------------------------------------ shared helpers

    /** After create / update / delete: show the message, then reload the list. */
    private ResultCallback<String> operationCallback() {
        return new ResultCallback<String>() {
            @Override public void onSuccess(String message) {
                if (gone()) return;
                showStatus(message, false);
                refresh();
            }
            @Override public void onError(String message) {
                if (gone()) return;
                setBusy(false);
                showStatus(message, true);
            }
        };
    }

    private void setBusy(boolean busy) {
        progress.setVisibility(busy ? View.VISIBLE : View.INVISIBLE);
        btnRefresh.setEnabled(!busy);
        btnAdd.setEnabled(!busy);
        btnTest.setEnabled(!busy);
        btnCreateStudent.setEnabled(!busy);
    }

    private void showStatus(String message, boolean error) {
        tvStatus.setText(message);
        tvStatus.setBackgroundColor(getColor(error ? R.color.danger_light : R.color.office_header));
        tvStatus.setTextColor(getColor(error ? R.color.danger_dark : R.color.office_text_primary));
    }

    private boolean gone() { return isFinishing() || isDestroyed(); }

    private String trimmed(TextInputEditText et) { return raw(et).trim(); }

    private String raw(TextInputEditText et) { return et.getText() == null ? "" : et.getText().toString(); }
}
