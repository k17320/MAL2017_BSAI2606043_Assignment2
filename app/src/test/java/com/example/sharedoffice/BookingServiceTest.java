package com.example.sharedoffice;

import static com.example.sharedoffice.fakes.FakeRepositories.ALI;
import static com.example.sharedoffice.fakes.FakeRepositories.MANAGER;
import static com.example.sharedoffice.fakes.FakeRepositories.MEI;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.example.sharedoffice.fakes.FakeRepositories;
import com.example.sharedoffice.model.Booking;
import com.example.sharedoffice.model.BookingOutcome;
import com.example.sharedoffice.model.BookingStatus;
import com.example.sharedoffice.model.Result;
import com.example.sharedoffice.model.Role;
import com.example.sharedoffice.model.RoomSlot;
import com.example.sharedoffice.service.BookingService;
import com.example.sharedoffice.util.DateTimeUtil;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

/** Tests the booking rules(no Android needed). */
public class BookingServiceTest {
    private static final long H = DateTimeUtil.HOUR;
    private BookingService service;
    private long base;   // next full hour: always in the future

    @Before
    public void setUp() {
        FakeRepositories.Users users = new FakeRepositories.Users();
        FakeRepositories.Rooms rooms = new FakeRepositories.Rooms();
        service = new BookingService(new FakeRepositories.Bookings(users, rooms), rooms, users);
        base = DateTimeUtil.nextHour(System.currentTimeMillis());
    }

    // ---------------------------------------------------------------- creating bookings

    @Test
    public void employeeRequestStartsAsPending() {
        BookingOutcome o = service.requestBooking(ALI, ALI.id, 1, base, base + H);
        assertEquals(BookingOutcome.Type.CREATED, o.type);
        assertEquals(BookingStatus.PENDING, o.booking.status);
    }

    @Test
    public void managerBookingIsApprovedImmediately() {
        BookingOutcome o = service.requestBooking(MANAGER, MANAGER.id, 1, base, base + H);
        assertEquals(BookingStatus.APPROVED, o.booking.status);
    }

    @Test
    public void managerCanBookOnBehalfOfEmployee() {
        BookingOutcome o = service.requestBooking(MANAGER, ALI.id, 1, base, base + H);
        assertEquals(ALI.id, o.booking.userId);
        assertEquals(BookingStatus.APPROVED, o.booking.status);
    }

    @Test
    public void employeeCannotBookForSomeoneElse() {
        BookingOutcome o = service.requestBooking(ALI, MEI.id, 1, base, base + H);   // tries to book as Mei
        assertEquals(ALI.id, o.booking.userId);                                      // still booked as Ali
    }

    // ---------------------------------------------------------------- overlap prevention

    @Test
    public void overlappingBookingIsRejectedWithSuggestion() {
        service.requestBooking(MANAGER, MANAGER.id, 1, base, base + H);
        BookingOutcome o = service.requestBooking(ALI, ALI.id, 1, base, base + H);
        assertEquals(BookingOutcome.Type.CONFLICT, o.type);
        assertEquals(base + H, o.suggestedStart);                      // right after the booking in the way
        assertTrue(o.hint.contains("Meeting Room 2"));                 // another free room is suggested
    }

    @Test
    public void partialOverlapIsAlsoAConflict() {
        service.requestBooking(MANAGER, MANAGER.id, 1, base, base + 2 * H);
        BookingOutcome o = service.requestBooking(ALI, ALI.id, 1, base + H, base + 3 * H);
        assertEquals(BookingOutcome.Type.CONFLICT, o.type);
    }

    @Test
    public void backToBackBookingsAreAllowed() {
        service.requestBooking(MANAGER, MANAGER.id, 1, base, base + H);
        BookingOutcome o = service.requestBooking(ALI, ALI.id, 1, base + H, base + 2 * H);
        assertEquals(BookingOutcome.Type.CREATED, o.type);
    }

    @Test
    public void sameTimeInDifferentRoomIsAllowed() {
        service.requestBooking(MANAGER, MANAGER.id, 1, base, base + H);
        assertEquals(BookingOutcome.Type.CREATED, service.requestBooking(ALI, ALI.id, 2, base, base + H).type);
    }

    @Test
    public void pendingRequestsDoNotBlockTheRoom() {
        service.requestBooking(ALI, ALI.id, 1, base, base + H);                 // pending
        BookingOutcome o = service.requestBooking(MEI, MEI.id, 1, base, base + H);
        assertEquals(BookingOutcome.Type.CREATED, o.type);
    }

    @Test
    public void approvalRechecksForConflicts() {
        Booking a = service.requestBooking(ALI, ALI.id, 1, base, base + H).booking;
        Booking b = service.requestBooking(MEI, MEI.id, 1, base, base + H).booking;
        assertTrue(service.approveBooking(MANAGER, a.id).ok);
        Result<Booking> second = service.approveBooking(MANAGER, b.id);
        assertFalse(second.ok);                                                  // slot is taken now
        assertTrue(second.message.contains("already booked"));
    }

    // ---------------------------------------------------------------- validation

    @Test
    public void invalidTimesAreRejected() {
        assertEquals(BookingOutcome.Type.INVALID, service.requestBooking(ALI, ALI.id, 1, base + H, base).type);
        assertEquals(BookingOutcome.Type.INVALID, service.requestBooking(ALI, ALI.id, 1, base, base).type);
        assertEquals(BookingOutcome.Type.INVALID,
                service.requestBooking(ALI, ALI.id, 1, base - 3 * H, base - 2 * H).type);   // in the past
        assertEquals(BookingOutcome.Type.INVALID,
                service.requestBooking(ALI, ALI.id, 1, base, base + 9 * H).type);            // over 8 hours
        assertEquals(BookingOutcome.Type.INVALID, service.requestBooking(ALI, ALI.id, 99, base, base + H).type);
    }

    // ---------------------------------------------------------------- who sees what

    @Test
    public void employeeSeesOnlyVacantRooms() {
        service.requestBooking(MANAGER, MANAGER.id, 1, base, base + H);
        List<RoomSlot> slots = service.getRoomSlots(Role.EMPLOYEE, base, base + H);
        assertEquals(2, slots.size());
        for (RoomSlot s : slots) assertNull(s.booking);          // no booked room, no booker name
    }

    @Test
    public void managerSeesEveryRoomWithBookedOrVacant() {
        service.requestBooking(MANAGER, ALI.id, 1, base, base + H);
        List<RoomSlot> slots = service.getRoomSlots(Role.MANAGER, base, base + H);
        assertEquals(3, slots.size());
        assertNotNull(slots.get(0).booking);
        assertEquals("Ali", slots.get(0).booking.userName);
        assertNull(slots.get(1).booking);
    }

    // ---------------------------------------------------------------- cancelling

    @Test
    public void employeeCancelsPendingBookingImmediately() {
        Booking b = service.requestBooking(ALI, ALI.id, 1, base, base + H).booking;
        Result<String> r = service.cancelBooking(ALI, b.id);
        assertTrue(r.ok);
        assertEquals("CANCELLED", r.data);
    }

    @Test
    public void employeeNeedsApprovalToCancelApprovedBooking() {
        Booking b = service.requestBooking(ALI, ALI.id, 1, base, base + H).booking;
        service.approveBooking(MANAGER, b.id);

        Result<String> r = service.cancelBooking(ALI, b.id);
        assertEquals("REQUESTED", r.data);
        Booking after = service.getMyBookings(ALI).get(0);
        assertEquals(BookingStatus.APPROVED, after.status);      // stays active until the manager decides
        assertTrue(after.cancellationId != 0);
        assertFalse(service.cancelBooking(ALI, b.id).ok);        // cannot request twice
        assertEquals(1, service.getPendingCancellations(MANAGER).size());
    }

    @Test
    public void managerApprovingCancellationCancelsTheBooking() {
        Booking b = service.requestBooking(ALI, ALI.id, 1, base, base + H).booking;
        service.approveBooking(MANAGER, b.id);
        service.cancelBooking(ALI, b.id);
        Booking pending = service.getPendingCancellations(MANAGER).get(0);
        assertTrue(service.resolveCancellation(MANAGER, pending, true).ok);
        assertEquals(BookingStatus.CANCELLED, service.getMyBookings(ALI).get(0).status);
        // and the room is free again
        assertEquals(BookingOutcome.Type.CREATED, service.requestBooking(MEI, MEI.id, 1, base, base + H).type);
    }

    @Test
    public void managerRejectingCancellationKeepsTheBooking() {
        Booking b = service.requestBooking(ALI, ALI.id, 1, base, base + H).booking;
        service.approveBooking(MANAGER, b.id);
        service.cancelBooking(ALI, b.id);
        service.resolveCancellation(MANAGER, service.getPendingCancellations(MANAGER).get(0), false);
        assertEquals(BookingStatus.APPROVED, service.getMyBookings(ALI).get(0).status);
    }

    @Test
    public void managerCancelsOwnApprovedBookingStraightAway() {
        Booking b = service.requestBooking(MANAGER, MANAGER.id, 1, base, base + H).booking;
        assertEquals("CANCELLED", service.cancelBooking(MANAGER, b.id).data);
    }

    @Test
    public void cannotCancelSomeoneElsesBooking() {
        Booking b = service.requestBooking(ALI, ALI.id, 1, base, base + H).booking;
        assertFalse(service.cancelBooking(MEI, b.id).ok);
    }

    // ---------------------------------------------------------------- role enforcement

    @Test
    public void employeeCannotUseManagerOperations() {
        Booking b = service.requestBooking(ALI, ALI.id, 1, base, base + H).booking;
        try { service.approveBooking(ALI, b.id); fail("employee approved a booking"); }
        catch (SecurityException expected) { }
        try { service.getPendingBookings(ALI); fail("employee listed requests"); }
        catch (SecurityException expected) { }
        try { service.getEmployees(ALI); fail("employee listed employees"); }
        catch (SecurityException expected) { }
    }

    @Test
    public void rejectedBookingCannotBeApprovedLater() {
        Booking b = service.requestBooking(ALI, ALI.id, 1, base, base + H).booking;
        assertTrue(service.rejectBooking(MANAGER, b.id).ok);
        assertFalse(service.approveBooking(MANAGER, b.id).ok);
    }

    @Test
    public void cancelButtonRules() {
        Booking pending = new Booking(1, 2, "Ali", 1, "R", base, base + H, BookingStatus.PENDING, 0);
        Booking approved = new Booking(2, 2, "Ali", 1, "R", base, base + H, BookingStatus.APPROVED, 0);
        Booking rejected = new Booking(3, 2, "Ali", 1, "R", base, base + H, BookingStatus.REJECTED, 0);
        long now = System.currentTimeMillis();
        assertTrue(BookingService.canCancel(pending, now));
        assertTrue(BookingService.canCancel(approved, now));
        assertFalse(BookingService.canCancel(rejected, now));
        assertTrue(BookingService.needsApproval(Role.EMPLOYEE, approved));
        assertFalse(BookingService.needsApproval(Role.EMPLOYEE, pending));
        assertFalse(BookingService.needsApproval(Role.MANAGER, approved));
    }
}
