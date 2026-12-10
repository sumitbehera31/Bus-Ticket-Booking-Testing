package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.ArrayList;
import java.util.List;

public class SearchPage extends BasePage {

    private final By from = By.id("from");
    private final By to = By.id("to");
    private final By busType = By.id("bustype");
    private final By searchButton = By.id("search-btn");
    private final By message = By.id("search-msg");
    private final By busCards = By.cssSelector(".bus-card");

    public SearchPage(WebDriver driver) {
        super(driver);
    }

    public String getFromValue() {
        return find(from).getAttribute("value");
    }

    public boolean isFromReadOnly() {
        return find(from).getAttribute("readonly") != null;
    }

    public List<String> getDestinationOptions() {
        return optionsOf(to);
    }

    public List<String> getBusTypeOptions() {
        return optionsOf(busType);
    }

    private List<String> optionsOf(By locator) {
        List<String> options = new ArrayList<>();
        for (WebElement o : new Select(find(locator)).getOptions()) {
            options.add(o.getText().trim());
        }
        return options;
    }

    /** destination may be empty to test the "select destination" validation. */
    public void search(String destination, String type) {
        if (destination != null && !destination.isEmpty()) {
            select(to, destination);
        }
        select(busType, type);
        click(searchButton);
    }

    public String message() {
        return waitForText(message);
    }

    public int busCount() {
        return driver.findElements(busCards).size();
    }

    public List<String> busNames() {
        findAll(busCards);
        return textsOf(By.cssSelector(".bus-card .bus-name"));
    }

    public List<String> departures() {
        findAll(busCards);
        return textsOf(By.cssSelector(".bus-card .bus-dep"));
    }

    public List<String> arrivals() {
        findAll(busCards);
        return textsOf(By.cssSelector(".bus-card .bus-arr"));
    }

    public List<String> features() {
        findAll(busCards);
        return textsOf(By.cssSelector(".bus-card .bus-features"));
    }

    public BookingPage bookFirstBus() {
        click(By.cssSelector(".book-btn"));
        return new BookingPage(driver);
    }
}
