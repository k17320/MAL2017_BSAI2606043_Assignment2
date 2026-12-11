package com.example.sharedoffice.crud;

import com.example.sharedoffice.util.ResultCallback;

import java.util.List;

/**
 * the CRUD screen talks to this interface and does not know whether data is
 * in the local SQLite or on the REST API.
 * Every callback arrives on the UI thread;
 */
public interface CrudDataSource {
    String label();
    void readAll(ResultCallback<List<CrudUser>> callback);
    void create(CrudUser user, ResultCallback<String> callback);
    void update(CrudUser user, ResultCallback<String> callback);
    void delete(CrudUser user, ResultCallback<String> callback);
}
