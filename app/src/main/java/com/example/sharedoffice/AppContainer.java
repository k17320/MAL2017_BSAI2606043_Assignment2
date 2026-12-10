package com.example.sharedoffice;

import android.content.Context;

import com.example.sharedoffice.database.AppDatabaseHelper;
import com.example.sharedoffice.repository.BookingRepository;
import com.example.sharedoffice.repository.DashboardRepository;
import com.example.sharedoffice.repository.RoomRepository;
import com.example.sharedoffice.repository.SqliteBookingRepository;
import com.example.sharedoffice.repository.SqliteRoomRepository;
import com.example.sharedoffice.repository.SqliteUserRepository;
import com.example.sharedoffice.repository.UserRepository;
import com.example.sharedoffice.service.AuthService;
import com.example.sharedoffice.service.BookingService;
import com.example.sharedoffice.session.SessionManager;

/** Creates and wires the objects once (dependency injection by hand). Screens only ask this class. */
public final class AppContainer {
    private static AppContainer instance;

    public final SessionManager session;
    public final AuthService auth;
    public final BookingService bookings;
    public final DashboardRepository dashboard;

    public static synchronized AppContainer get(Context context) {
        if (instance == null) instance = new AppContainer(context.getApplicationContext());
        return instance;
    }

    private AppContainer(Context app) {
        AppDatabaseHelper helper = AppDatabaseHelper.getInstance(app);
        UserRepository users = new SqliteUserRepository(helper);
        RoomRepository rooms = new SqliteRoomRepository(helper);
        BookingRepository bookingRepo = new SqliteBookingRepository(helper);

        session = new SessionManager(app);
        auth = new AuthService(users);
        bookings = new BookingService(bookingRepo, rooms, users);
        dashboard = new DashboardRepository(helper);
    }
}
