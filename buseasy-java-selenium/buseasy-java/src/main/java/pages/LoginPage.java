package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private final By loginId = By.id("login-id");
    private final By password = By.id("login-password");
    private final By submit = By.id("login-submit");
    private final By message = By.id("login-msg");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void login(String id, String pwd) {
        type(loginId, id);
        type(password, pwd);
        click(submit);
    }

    public String message() {
        return waitForText(message);
    }

    public boolean isLoginFormDisplayed() {
        return find(submit).isDisplayed();
    }
}
