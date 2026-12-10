package com.example.sharedoffice.model;

import java.util.ArrayList;
import java.util.List;

public class DashboardData {
    public BookingSummary nextBooking;
    public int pendingCount, approvedCount, rejectedCount;
    public List<BookingSummary> upcoming = new ArrayList<>();

    // Manager only
    public int totalRooms, bookedNow, pendingBookingRequests, pendingCancelRequests;
    public List<BookingSummary> todaySchedule = new ArrayList<>();
}
