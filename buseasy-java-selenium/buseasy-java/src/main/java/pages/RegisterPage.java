package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.Config;
import utils.TestUser;

public class RegisterPage extends BasePage {

    private final By firstName = By.id("reg-first");
    private final By lastName = By.id("reg-last");
    private final By mobile = By.id("reg-mobile");
    private final By email = By.id("reg-email");
    private final By gender = By.id("reg-gender");
    private final By password = By.id("reg-password");
    private final By submit = By.id("reg-submit");
    private final By message = By.id("reg-msg");
    private final By loginLink = By.id("to-login");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open() {
        driver.get(Config.appUrl());
        return this;
    }

    public void fillAndSubmit(String first, String last, String mob, String mail, String gen, String pwd) {
        type(firstName, first);
        type(lastName, last);
        type(mobile, mob);
        type(email, mail);
        if (gen != null && !gen.isEmpty()) {
            select(gender, gen);
        }
        type(password, pwd);
        click(submit);
    }

    public void register(TestUser u) {
        fillAndSubmit(u.first, u.last, u.mobile, u.email, u.gender, u.password);
    }

    public String message() {
        return waitForText(message);
    }

    public LoginPage goToLogin() {
        click(loginLink);
        return new LoginPage(driver);
    }
}
