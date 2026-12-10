package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.RegisterPage;
import pages.SearchPage;
import utils.Config;
import utils.TestUser;

public class LoginTests extends BaseTest {

    @Test(groups = {"smoke", "sanity", "regression"}, description = "TC-012: Login with email")
    public void tc012_loginWithEmail() {
        registerNewUserAndLogin("Male");
        Assert.assertTrue(new SearchPage(driver).welcomeText().contains("Rahul"));
    }

    @Test(groups = {"regression"}, description = "TC-013: Login with mobile number")
    public void tc013_loginWithMobile() {
        TestUser user = registerNewUser("Female");
        LoginPage login = new RegisterPage(driver).goToLogin();
        login.login(user.mobile, user.password);
        Assert.assertTrue(new SearchPage(driver).welcomeText().contains("Rahul"));
    }

    @Test(groups = {"regression"}, description = "TC-014: Wrong password")
    public void tc014_wrongPassword() {
        TestUser user = registerNewUser("Male");
        LoginPage login = new RegisterPage(driver).goToLogin();
        login.login(user.email, "Wrong@123");
        Assert.assertTrue(login.message().contains("Invalid"));
    }

    @Test(groups = {"regression"}, description = "TC-015: Unregistered user")
    public void tc015_unregisteredUser() {
        LoginPage login = new RegisterPage(driver).open().goToLogin();
        login.login("none" + System.nanoTime() + "@test.com", Config.PASSWORD);
        Assert.assertTrue(login.message().contains("User not found"));
    }

    @Test(groups = {"regression"}, description = "TC-016: Logout")
    public void tc016_logout() {
        registerNewUserAndLogin("Male");
        SearchPage search = new SearchPage(driver);
        search.logout();
        Assert.assertTrue(new LoginPage(driver).isLoginFormDisplayed());
    }

    @Test(groups = {"smoke", "regression"}, description = "TC-017: Welcome coupon visible for new user")
    public void tc017_welcomeCouponVisible() {
        registerNewUserAndLogin("Female");
        String coupon = new SearchPage(driver).couponText();
        Assert.assertTrue(coupon.contains("Rs. 300") && coupon.contains("Active"), coupon);
    }
}
