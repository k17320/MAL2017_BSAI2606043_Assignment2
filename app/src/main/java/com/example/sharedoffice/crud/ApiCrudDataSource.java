package com.example.sharedoffice.crud;

import android.content.Context;

import com.example.sharedoffice.api.ApiService;
import com.example.sharedoffice.util.ResultCallback;

import java.util.List;

/** CRUD REST API (Volley) with student ID */
public class ApiCrudDataSource implements CrudDataSource {
    /** get the sudent id */
    public interface StudentIdSource { String get(); }

    private final ApiService api;
    private final StudentIdSource ids;

    public ApiCrudDataSource(Context context, StudentIdSource ids) {
        this.api = new ApiService(context);
        this.ids = ids;
    }

    @Override public String label() { return "REST API"; }

    public void testConnection(ResultCallback<String> cb) { api.testConnection(cb); }

    public void createStudentDatabase(ResultCallback<String> cb) {
        String sid = studentId(cb);
        if (sid != null) api.createStudent(sid, cb);
    }

    @Override
    public void readAll(ResultCallback<List<CrudUser>> cb) {
        String sid = studentId(cb);
        if (sid != null) api.readAllUsers(sid, cb);
    }

    @Override
    public void create(CrudUser user, ResultCallback<String> cb) {
        String sid = studentId(cb);
        if (sid != null) api.createUser(sid, user, cb);
    }

    @Override
    public void update(CrudUser user, ResultCallback<String> cb) {
        String sid = studentId(cb);
        if (sid == null) return;
        if (user.id.isEmpty()) {
            cb.onError("A user ID is needed to update a user on the server.");
            return;
        }
        if (!user.password.isEmpty()) {
            api.updateUser(sid, user.id, user, cb);
            return;
        }
        //API require password in every request. Blank means remain old password, so fetch the current one first.
        api.readUser(sid, user.id, new ResultCallback<CrudUser>() {
            @Override public void onSuccess(CrudUser existing) {
                if (existing.password.isEmpty()) {
                    cb.onError("Enter the password: the server did not return the current one.");
                } else {
                    api.updateUser(sid, user.id, user.withPassword(existing.password), cb);
                }
            }
            @Override public void onError(String message) { cb.onError(message); }
        });
    }

    @Override
    public void delete(CrudUser user, ResultCallback<String> cb) {
        String sid = studentId(cb);
        if (sid == null) return;
        if (user.id.isEmpty()) {
            cb.onError("A user ID is needed to delete a user on the server.");
            return;
        }
        api.deleteUser(sid, user.id, cb);
    }

    private String studentId(ResultCallback<?> cb) {
        String sid = ids.get();
        if (!CrudValidator.isValidStudentId(sid)) {
            cb.onError("Enter your student ID first (letters, numbers, _ or -).");
            return null;
        }
        return sid;
    }
}
