package base;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import pages.BookingPage;
import pages.LoginPage;
import pages.RegisterPage;
import pages.SearchPage;
import utils.TestUser;

import java.util.HashMap;
import java.util.Map;

public class BaseTest {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        // mvn test -Dheaded=true  (or VM argument in Eclipse) to watch the browser
        if (!"true".equalsIgnoreCase(System.getProperty("headed"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1366,900", "--disable-notifications",
                "--allow-file-access-from-files");
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);

        driver = new ChromeDriver(options);   // Selenium Manager downloads the driver
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    public WebDriver getDriver() {
        return driver;
    }

    // ------------------------------------------------------------------
    // Reusable flows
    // ------------------------------------------------------------------

    /** Registers a brand new user (gets the Rs. 300 coupon) and stays on the register page. */
    protected TestUser registerNewUser(String gender) {
        TestUser user = TestUser.newUser(gender);
        RegisterPage register = new RegisterPage(driver).open();
        register.register(user);
        register.message();
        return user;
    }

    /** Registers a new user and logs in. Lands on the Search page. */
    protected TestUser registerNewUserAndLogin(String gender) {
        TestUser user = TestUser.newUser(gender);
        RegisterPage register = new RegisterPage(driver).open();
        register.register(user);
        register.message();
        LoginPage login = register.goToLogin();
        login.login(user.email, user.password);
        return user;
    }

    /** Search for a route and open the passenger/fare page of the first bus. */
    protected BookingPage openBooking(String destination, String busType) {
        SearchPage search = new SearchPage(driver);
        search.search(destination, busType);
        return search.bookFirstBus();
    }

    /** Full booking: search, first bus, passenger details {name, age, gender}, pay. */
    protected BookingPage makeBooking(String destination, String busType, String[]... passengers) {
        BookingPage booking = openBooking(destination, busType);
        for (int i = 0; i < passengers.length; i++) {
            booking.selectSeat(i + 1);   // seat 1, 2, 3 ... one seat per passenger
            booking.setPassenger(i, passengers[i][0], passengers[i][1], passengers[i][2]);
        }
        booking.pay();
        return booking;
    }
}
