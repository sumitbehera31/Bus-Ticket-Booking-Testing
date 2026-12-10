package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.BookingPage;
import pages.BookingsPage;
import pages.SearchPage;

public class SeatSelectionTests extends BaseTest {

    private static final String[] MALE = {"Amit", "30", "Male"};

    @DataProvider(name = "busTypes")
    public Object[][] busTypes() {
        return new Object[][]{{"Non-AC"}, {"AC"}};
    }

    @Test(groups = {"smoke", "regression"}, dataProvider = "busTypes",
          description = "Same page shows 40 seats and 30 sleeper berths")
    public void seatsAndSleeperBerthsShownTogether(String busType) {
        registerNewUserAndLogin("Male");
        BookingPage booking = openBooking("Hyderabad", busType);
        Assert.assertEquals(booking.seatCount(), 40);
        Assert.assertEquals(booking.sleeperCount(), 30);
    }

    @Test(groups = {"regression"}, description = "Seat and sleeper can be selected together; click again removes")
    public void selectSeatAndSleeperTogether() {
        registerNewUserAndLogin("Male");
        BookingPage booking = openBooking("Rourkela", "Non-AC");
        booking.selectSeat(5);
        booking.selectSleeper(3);
        Assert.assertEquals(booking.passengerCount(), 2);
        booking.selectSeat(5);
        Assert.assertEquals(booking.passengerCount(), 1);
    }

    @Test(groups = {"smoke", "sanity", "regression"},
          description = "Seat booked by user 1 is shown as already booked to user 2")
    public void bookedSeatIsUnavailableForSecondUser() {
        registerNewUserAndLogin("Male");
        BookingPage first = makeBooking("Hyderabad", "AC", MALE);   // books seat 1
        first.pnr();
        first.logout();

        registerNewUserAndLogin("Female");
        BookingPage second = openBooking("Hyderabad", "AC");
        Assert.assertTrue(second.isSeatBooked(1), "Seat 1 must show as already booked");
        Assert.assertFalse(second.isSeatBooked(2), "Seat 2 must still be available");
        Assert.assertFalse(second.isSleeperBooked(1), "Sleeper berth 1 is a different bed and must be free");
        second.selectSeat(2);
        Assert.assertEquals(second.passengerCount(), 1);
    }

    @Test(groups = {"regression"}, description = "Sleeper berth booked by user 1 is unavailable for user 2")
    public void bookedSleeperBerthIsUnavailableForSecondUser() {
        registerNewUserAndLogin("Male");
        BookingPage first = openBooking("Bangalore", "AC");
        first.selectSleeper(1);
        first.setPassenger(0, MALE[0], MALE[1], MALE[2]);
        first.pay();
        first.pnr();
        first.logout();

        registerNewUserAndLogin("Female");
        BookingPage second = openBooking("Bangalore", "AC");
        Assert.assertTrue(second.isSleeperBooked(1), "Sleeper berth 1 must show as already booked");
        Assert.assertFalse(second.isSeatBooked(1), "Seat 1 must be free");
    }

    @Test(groups = {"regression"}, description = "Cancelled ticket releases the seat")
    public void cancelledSeatBecomesAvailableAgain() {
        registerNewUserAndLogin("Male");
        BookingsPage bookings = makeBooking("Hyderabad", "AC", MALE).openMyBookings();
        bookings.selectHoursBefore("30");
        bookings.cancelFirstTicket();
        bookings.cancelMessage();
        bookings.logout();

        registerNewUserAndLogin("Female");
        BookingPage second = openBooking("Hyderabad", "AC");
        Assert.assertFalse(second.isSeatBooked(1), "Seat 1 should be free after cancellation");
    }

    @Test(groups = {"smoke", "regression"}, description = "Back button returns to the bus list")
    public void backButtonReturnsToBusList() {
        registerNewUserAndLogin("Male");
        BookingPage booking = openBooking("Hyderabad", "AC");
        booking.selectSeat(3);
        SearchPage search = booking.back();
        Assert.assertEquals(search.busCount(), 6, "Bus list should still be shown after Back");
    }

    @Test(groups = {"regression"}, description = "Back from My Bookings and Book another ticket")
    public void backFromMyBookingsAndBookAnotherTicket() {
        registerNewUserAndLogin("Male");
        BookingPage booking = makeBooking("Rourkela", "Non-AC", MALE);
        booking.pnr();
        SearchPage search = booking.bookAnotherTicket();
        Assert.assertEquals(search.getFromValue(), "Bhubaneswar");
        BookingsPage bookings = search.openMyBookings();
        SearchPage again = bookings.backToSearch();
        Assert.assertEquals(again.getFromValue(), "Bhubaneswar");
    }
}
