package pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class BookingsPage extends BasePage {

    private final By cancelButton = By.cssSelector(".cancel-btn");

    public BookingsPage(WebDriver driver) {
        super(driver);
    }

    /** Test helper dropdown in the demo app: 30, 15, 6 or 2 hours before departure. */
    public void selectHoursBefore(String hours) {
        select(By.id("hours-before"), hours + " hours");
    }

    public boolean hasBookings() {
        return exists(By.cssSelector(".booking-row"));
    }

    public boolean isNoBookingsMessageShown() {
        return exists(By.id("no-bookings"));
    }

    public String firstPnr() {
        return textOf(By.cssSelector(".booking-row .b-pnr"));
    }

    public String firstStatus() {
        return textOf(By.cssSelector(".booking-row .b-status"));
    }

    public String firstTotal() {
        return textOf(By.cssSelector(".booking-row .b-total"));
    }

    public boolean hasCancelButton() {
        return exists(cancelButton);
    }

    public boolean isCancelButtonEnabled() {
        return driver.findElement(cancelButton).isEnabled();
    }

    /** Clicks Cancel, accepts the confirmation popup and returns the popup text. */
    public String cancelFirstTicket() {
        click(cancelButton);
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.accept();
        return text;
    }

    public SearchPage backToSearch() {
        click(By.id("bookings-back"));
        return new SearchPage(driver);
    }

    public String cancelMessage() {
        return waitForText(By.id("cancel-msg"));
    }
}
