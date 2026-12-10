package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.BookingPage;
import pages.BookingsPage;

public class BookingAndCancellationTests extends BaseTest {

    private static final String[] MALE = {"Amit", "30", "Male"};

    @Test(groups = {"smoke", "sanity", "regression"}, description = "TC-043: Successful payment generates PNR")
    public void tc043_successfulPayment() {
        registerNewUserAndLogin("Male");
        BookingPage booking = makeBooking("Hyderabad", "AC", MALE);
        Assert.assertTrue(booking.pnr().startsWith("BE"), "PNR not generated");
        Assert.assertEquals(booking.confirmedTotal(), "Rs. 1177.00");
    }

    @Test(groups = {"regression"}, description = "TC-044: Payment failure creates no ticket")
    public void tc044_paymentFailure() {
        registerNewUserAndLogin("Male");
        BookingPage booking = openBooking("Hyderabad", "AC");
        booking.selectSeat(1);
        booking.setPassenger(0, MALE[0], MALE[1], MALE[2]);
        booking.selectPaymentMethod("Declined Test Card");
        booking.pay();
        Assert.assertTrue(booking.message().contains("Payment failed"));
        BookingsPage bookings = booking.openMyBookings();
        Assert.assertTrue(bookings.isNoBookingsMessageShown(), "A ticket was created for a failed payment");
    }

    @Test(groups = {"regression"}, description = "TC-045: Booking appears in My Bookings")
    public void tc045_bookingAppearsInMyBookings() {
        registerNewUserAndLogin("Male");
        BookingPage booking = makeBooking("Hyderabad", "AC", MALE);
        String pnr = booking.pnr();
        BookingsPage bookings = booking.openMyBookings();
        Assert.assertEquals(bookings.firstPnr(), pnr);
        Assert.assertEquals(bookings.firstStatus(), "Confirmed");
        Assert.assertEquals(bookings.firstTotal(), "Rs. 1177.00");
    }

    @DataProvider(name = "cancellationSlabs")
    public Object[][] cancellationSlabs() {
        // hours before departure, charge %, charge amount, refund (ticket total Rs. 1177.00)
        return new Object[][]{
                {"30", "10%", "Rs. 117.70", "Rs. 1059.30"},   // TC-047
                {"15", "25%", "Rs. 294.25", "Rs. 882.75"},    // TC-048
                {"6", "50%", "Rs. 588.50", "Rs. 588.50"}      // TC-049
        };
    }

    @Test(groups = {"smoke", "sanity", "regression"}, dataProvider = "cancellationSlabs",
          description = "TC-047/048/049: Cancellation charge and refund")
    public void tc047_cancellationChargeAndRefund(String hours, String percent, String charge, String refund) {
        registerNewUserAndLogin("Male");
        BookingsPage bookings = makeBooking("Hyderabad", "AC", MALE).openMyBookings();
        bookings.selectHoursBefore(hours);
        bookings.cancelFirstTicket();
        String msg = bookings.cancelMessage();
        Assert.assertTrue(msg.contains("Charge " + charge + " (" + percent + ")"), msg);
        Assert.assertTrue(msg.contains("Refund " + refund), msg);
        Assert.assertEquals(bookings.firstStatus(), "Cancelled");
    }

    @Test(groups = {"sanity", "regression"}, description = "TC-050: No cancellation less than 4 hours before")
    public void tc050_cancelDisabledWithinFourHours() {
        registerNewUserAndLogin("Male");
        BookingsPage bookings = makeBooking("Hyderabad", "AC", MALE).openMyBookings();
        bookings.selectHoursBefore("2");
        Assert.assertTrue(bookings.hasCancelButton());
        Assert.assertFalse(bookings.isCancelButtonEnabled(), "Cancel must be disabled within 4 hours");
    }

    @Test(groups = {"regression"}, description = "TC-051: Cancelled ticket cannot be cancelled again")
    public void tc051_cancelledTicketHasNoCancelButton() {
        registerNewUserAndLogin("Male");
        BookingsPage bookings = makeBooking("Hyderabad", "AC", MALE).openMyBookings();
        bookings.selectHoursBefore("30");
        bookings.cancelFirstTicket();
        bookings.cancelMessage();
        Assert.assertEquals(bookings.firstStatus(), "Cancelled");
        Assert.assertFalse(bookings.hasCancelButton(), "Cancel button still shown for a cancelled ticket");
    }

    @Test(groups = {"regression"}, description = "TC-054: Refund preview before final confirmation")
    public void tc054_refundPreviewPopup() {
        registerNewUserAndLogin("Male");
        BookingsPage bookings = makeBooking("Hyderabad", "AC", MALE).openMyBookings();
        bookings.selectHoursBefore("30");
        String popup = bookings.cancelFirstTicket();
        Assert.assertTrue(popup.contains("Cancellation charge") && popup.contains("Refund Rs. 1059.30"), popup);
    }
}
