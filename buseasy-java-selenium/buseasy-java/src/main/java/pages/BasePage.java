package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.Config;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.TIMEOUT_SECONDS));
    }

    protected WebElement find(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected List<WebElement> findAll(By locator) {
        wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        return driver.findElements(locator);
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void type(By locator, String text) {
        WebElement element = find(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected void select(By locator, String visibleText) {
        new Select(find(locator)).selectByVisibleText(visibleText);
    }

    protected String textOf(By locator) {
        return find(locator).getText().trim();
    }

    /** Waits until the element shows some text (used for messages) and returns it. */
    protected String waitForText(By locator) {
        wait.until(d -> !d.findElement(locator).getText().trim().isEmpty());
        return driver.findElement(locator).getText().trim();
    }

    protected List<String> textsOf(By locator) {
        List<String> texts = new ArrayList<>();
        for (WebElement e : findAll(locator)) {
            texts.add(e.getText().trim());
        }
        return texts;
    }

    protected boolean exists(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    // ---- header (available on every page after login) ----

    public String welcomeText() {
        return waitForText(By.id("nav-welcome"));
    }

    public String couponText() {
        return waitForText(By.id("nav-coupon"));
    }

    public void logout() {
        click(By.id("logout-btn"));
    }

    public SearchPage openSearch() {
        click(By.id("nav-search"));
        return new SearchPage(driver);
    }

    public BookingsPage openMyBookings() {
        click(By.id("nav-bookings"));
        return new BookingsPage(driver);
    }
}
