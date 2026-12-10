package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class BookingPage extends BasePage {

    private final By payMethod = By.id("pay-method");
    private final By payButton = By.id("pay-btn");
    private final By message = By.id("book-msg");

    public BookingPage(WebDriver driver) {
        super(driver);
    }

    public void setPassenger(int index, String name, String age, String gender) {
        type(By.id("p-name-" + index), name);
        type(By.id("p-age-" + index), age);
        select(By.id("p-gender-" + index), gender);
    }

    /** Click a seat (or sleeper berth) number on the seat map. */
    public void selectSeat(int number) {
        click(By.id("seat-" + number));
    }

    public int seatCount() {
        findAll(By.cssSelector("#seatmap .seat"));
        return driver.findElements(By.cssSelector("#seatmap .seat")).size();
    }

    /** Click a sleeper berth number (seats and sleeper berths are on the same page). */
    public void selectSleeper(int number) {
        click(By.id("sleeper-" + number));
    }

    public int sleeperCount() {
        findAll(By.cssSelector("#sleepermap .seat"));
        return driver.findElements(By.cssSelector("#sleepermap .seat")).size();
    }

    public boolean isSleeperBooked(int number) {
        return !find(By.id("sleeper-" + number)).isEnabled();
    }

    /** Back button: returns to the bus list (search results are kept). */
    public SearchPage back() {
        click(By.id("back-to-buses"));
        return new SearchPage(driver);
    }

    /** On the confirmation page: Book another ticket. */
    public SearchPage bookAnotherTicket() {
        click(By.id("back-to-search"));
        return new SearchPage(driver);
    }

    /** Booked seats are shown grey and disabled. */
    public boolean isSeatBooked(int number) {
        return !find(By.id("seat-" + number)).isEnabled();
    }

    public int passengerCount() {
        return driver.findElements(By.cssSelector("[id^='p-name-']")).size();
    }

    public void selectPaymentMethod(String method) {
        select(payMethod, method);
    }

    public void pay() {
        click(payButton);
    }

    public String message() {
        return waitForText(message);
    }

    // ---- fare summary ----
    public String baseFare()       { return textOf(By.id("sum-base")); }
    public String femaleDiscount() { return textOf(By.id("sum-female")); }
    public String couponDiscount() { return textOf(By.id("sum-coupon")); }
    public String netFare()        { return textOf(By.id("sum-net")); }
    public String gst()            { return textOf(By.id("sum-gst")); }
    public String serviceTax()     { return textOf(By.id("sum-st")); }
    public String total()          { return textOf(By.id("sum-total")); }

    // ---- confirmation ----
    public String pnr() {
        return waitForText(By.id("confirm-pnr"));
    }

    public String confirmedTotal() {
        return waitForText(By.id("confirm-total"));
    }
}
