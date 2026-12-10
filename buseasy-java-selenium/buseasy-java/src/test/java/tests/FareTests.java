package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.BookingPage;

/**
 * Fare calculation: female 50% off, Rs. 300 welcome coupon, GST 5%, service tax 2%.
 * Expected values are the worked examples E1 to E5 from the test document.
 */
public class FareTests extends BaseTest {

    private static final String[] MALE = {"Amit", "30", "Male"};
    private static final String[] FEMALE = {"Sita", "28", "Female"};

    /** Uses up the one-time welcome coupon so the user becomes an "existing" user. */
    private void consumeWelcomeCoupon() {
        BookingPageHolder.set(makeBooking("Rourkela", "Non-AC", MALE));
        BookingPageHolder.get().pnr();                    // wait for confirmation
        BookingPageHolder.get().openSearch();
    }

    @Test(groups = {"smoke", "sanity", "regression"}, description = "TC-033 (E1): new male user, Hyderabad AC")
    public void tc033_newMaleUserWithCoupon() {
        registerNewUserAndLogin("Male");
        BookingPage booking = openBooking("Hyderabad", "AC");
        booking.selectSeat(1);
        booking.setPassenger(0, "Amit", "30", "Male");
        Assert.assertEquals(booking.baseFare(), "Rs. 1400.00");
        Assert.assertEquals(booking.femaleDiscount(), "- Rs. 0.00");
        Assert.assertEquals(booking.couponDiscount(), "- Rs. 300.00");
        Assert.assertEquals(booking.netFare(), "Rs. 1100.00");
        Assert.assertEquals(booking.gst(), "Rs. 55.00");
        Assert.assertEquals(booking.serviceTax(), "Rs. 22.00");
        Assert.assertEquals(booking.total(), "Rs. 1177.00");
    }

    @Test(groups = {"smoke", "sanity", "regression"}, description = "TC-034 (E2): new female user, Kolkata Non-AC")
    public void tc034_newFemaleUserWithCouponAndFiftyPercent() {
        registerNewUserAndLogin("Female");
        BookingPage booking = openBooking("Kolkata", "Non-AC");
        booking.selectSeat(1);
        booking.setPassenger(0, "Sita", "28", "Female");
        Assert.assertEquals(booking.baseFare(), "Rs. 900.00");
        Assert.assertEquals(booking.femaleDiscount(), "- Rs. 450.00");
        Assert.assertEquals(booking.couponDiscount(), "- Rs. 300.00");
        Assert.assertEquals(booking.netFare(), "Rs. 150.00");
        Assert.assertEquals(booking.gst(), "Rs. 7.50");
        Assert.assertEquals(booking.serviceTax(), "Rs. 3.00");
        Assert.assertEquals(booking.total(), "Rs. 160.50");
    }

    @Test(groups = {"sanity", "regression"}, description = "TC-035 (E5 updated): seat + sleeper berth in one booking")
    public void tc035_seatAndSleeperInOneBooking() {
        registerNewUserAndLogin("Male");
        BookingPage booking = openBooking("Bangalore", "AC");
        booking.selectSeat(1);          // male on seat, AC seat fare 1900
        booking.selectSleeper(1);       // female on sleeper berth, sleeper fare 2200
        booking.setPassenger(0, MALE[0], MALE[1], MALE[2]);
        booking.setPassenger(1, FEMALE[0], FEMALE[1], FEMALE[2]);
        Assert.assertEquals(booking.baseFare(), "Rs. 4100.00");
        Assert.assertEquals(booking.femaleDiscount(), "- Rs. 1100.00");   // 50% of the sleeper fare
        Assert.assertEquals(booking.couponDiscount(), "- Rs. 300.00");
        Assert.assertEquals(booking.netFare(), "Rs. 2700.00");
        Assert.assertEquals(booking.gst(), "Rs. 135.00");
        Assert.assertEquals(booking.serviceTax(), "Rs. 54.00");
        Assert.assertEquals(booking.total(), "Rs. 2889.00");
    }

    @Test(groups = {"sanity", "regression"}, description = "TC-031 (E4): existing male user, Rourkela Non-AC")
    public void tc031_existingMaleUser() {
        registerNewUserAndLogin("Male");
        consumeWelcomeCoupon();
        BookingPage booking = openBooking("Rourkela", "Non-AC");
        booking.selectSeat(2);
        booking.setPassenger(0, MALE[0], MALE[1], MALE[2]);
        Assert.assertEquals(booking.couponDiscount(), "- Rs. 0.00");
        Assert.assertEquals(booking.gst(), "Rs. 22.50");
        Assert.assertEquals(booking.serviceTax(), "Rs. 9.00");
        Assert.assertEquals(booking.total(), "Rs. 481.50");
    }

    @Test(groups = {"sanity", "regression"}, description = "TC-032 (E3): existing female user, Rourkela AC")
    public void tc032_existingFemaleUserGetsFiftyPercent() {
        registerNewUserAndLogin("Female");
        consumeWelcomeCoupon();
        BookingPage booking = openBooking("Rourkela", "AC");
        booking.selectSeat(1);
        booking.setPassenger(0, FEMALE[0], FEMALE[1], FEMALE[2]);
        Assert.assertEquals(booking.femaleDiscount(), "- Rs. 325.00");
        Assert.assertEquals(booking.netFare(), "Rs. 325.00");
        Assert.assertEquals(booking.gst(), "Rs. 16.25");
        Assert.assertEquals(booking.serviceTax(), "Rs. 6.50");
        Assert.assertEquals(booking.total(), "Rs. 347.75");
    }

    @Test(groups = {"regression"}, description = "TC-036: Changing gender removes the 50% discount")
    public void tc036_changeGenderRecalculates() {
        registerNewUserAndLogin("Female");
        BookingPage booking = openBooking("Kolkata", "Non-AC");
        booking.selectSeat(1);
        booking.setPassenger(0, "Sita", "28", "Female");
        Assert.assertEquals(booking.total(), "Rs. 160.50");
        booking.setPassenger(0, "Sita", "28", "Male");
        Assert.assertEquals(booking.femaleDiscount(), "- Rs. 0.00");
        Assert.assertEquals(booking.total(), "Rs. 642.00");
    }

    @Test(groups = {"regression"}, description = "TC-019: Coupon is not available on the second booking")
    public void tc019_couponNotAllowedOnSecondBooking() {
        registerNewUserAndLogin("Male");
        consumeWelcomeCoupon();
        BookingPage booking = openBooking("Hyderabad", "Non-AC");
        booking.selectSeat(1);
        booking.setPassenger(0, MALE[0], MALE[1], MALE[2]);
        Assert.assertEquals(booking.couponDiscount(), "- Rs. 0.00");
        Assert.assertTrue(booking.couponText().contains("Used"), booking.couponText());
    }

    @Test(groups = {"regression"}, description = "TC-038: Maximum 6 passengers")
    public void tc038_maximumSixPassengers() {
        registerNewUserAndLogin("Male");
        BookingPage booking = openBooking("Rourkela", "Non-AC");
        for (int seat = 1; seat <= 6; seat++) {
            booking.selectSeat(seat);
        }
        Assert.assertEquals(booking.passengerCount(), 6);
        booking.selectSeat(7);
        Assert.assertTrue(booking.message().contains("Maximum 6"));
        Assert.assertEquals(booking.passengerCount(), 6);
    }

    @Test(groups = {"regression"}, description = "TC-039: Passenger details are mandatory")
    public void tc039_passengerDetailsMandatory() {
        registerNewUserAndLogin("Male");
        BookingPage booking = openBooking("Rourkela", "Non-AC");
        booking.pay();
        Assert.assertTrue(booking.message().contains("Select at least one seat"));
        booking.selectSeat(1);
        booking.pay();
        Assert.assertTrue(booking.message().contains("Enter name"));
    }

    /** Small holder so the helper above can reuse the booking page object. */
    private static class BookingPageHolder {
        private static final ThreadLocal<BookingPage> PAGE = new ThreadLocal<>();

        static void set(BookingPage page) {
            PAGE.set(page);
        }

        static BookingPage get() {
            return PAGE.get();
        }
    }
}
