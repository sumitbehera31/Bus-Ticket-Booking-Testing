package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.RegisterPage;
import utils.Config;
import utils.TestUser;

public class RegistrationTests extends BaseTest {

    private RegisterPage registerPage() {
        return new RegisterPage(driver).open();
    }

    @Test(groups = {"smoke", "sanity", "regression"}, description = "TC-001: Register with valid details")
    public void tc001_registerWithValidDetails() {
        RegisterPage register = registerPage();
        register.register(TestUser.newUser("Female"));
        String msg = register.message();
        Assert.assertTrue(msg.contains("Registration successful"), msg);
        Assert.assertTrue(msg.contains("Rs. 300"), "Welcome coupon message missing: " + msg);
    }

    @Test(groups = {"regression"}, description = "TC-002: All fields blank")
    public void tc002_allFieldsBlank() {
        RegisterPage register = registerPage();
        register.fillAndSubmit("", "", "", "", "", "");
        Assert.assertTrue(register.message().contains("All fields are mandatory"));
    }

    @Test(groups = {"regression"}, description = "TC-003: First name with digits")
    public void tc003_firstNameWithDigits() {
        TestUser u = TestUser.newUser("Male");
        RegisterPage register = registerPage();
        register.fillAndSubmit("Rah123", u.last, u.mobile, u.email, u.gender, u.password);
        Assert.assertTrue(register.message().contains("alphabets"));
    }

    @DataProvider(name = "invalidMobiles")
    public Object[][] invalidMobiles() {
        return new Object[][]{
                {"98765"},         // TC-004 less than 10 digits
                {"5876543210"},    // TC-005 starts with 5
                {"98765abc10"}     // TC-006 contains letters
        };
    }

    @Test(groups = {"regression"}, dataProvider = "invalidMobiles", description = "TC-004/005/006: Invalid mobile")
    public void tc004_invalidMobileNumber(String mobile) {
        TestUser u = TestUser.newUser("Male");
        RegisterPage register = registerPage();
        register.fillAndSubmit(u.first, u.last, mobile, u.email, u.gender, u.password);
        Assert.assertTrue(register.message().contains("valid 10-digit mobile"));
    }

    @Test(groups = {"regression"}, description = "TC-007: Invalid email")
    public void tc007_invalidEmail() {
        TestUser u = TestUser.newUser("Male");
        RegisterPage register = registerPage();
        register.fillAndSubmit(u.first, u.last, u.mobile, "rahul.test.com", u.gender, u.password);
        Assert.assertTrue(register.message().contains("valid email"));
    }

    @Test(groups = {"regression"}, description = "TC-008: Duplicate email")
    public void tc008_duplicateEmail() {
        TestUser u = TestUser.newUser("Male");
        RegisterPage register = registerPage();
        register.register(u);
        register.message();
        TestUser second = TestUser.newUser("Male");
        second.email = u.email;                       // same email, new mobile
        register.register(second);
        Assert.assertTrue(register.message().contains("Email already registered"));
    }

    @Test(groups = {"regression"}, description = "TC-009: Duplicate mobile")
    public void tc009_duplicateMobile() {
        TestUser u = TestUser.newUser("Male");
        RegisterPage register = registerPage();
        register.register(u);
        register.message();
        TestUser second = TestUser.newUser("Male");
        second.mobile = u.mobile;                     // same mobile, new email
        register.register(second);
        Assert.assertTrue(register.message().contains("Mobile already registered"));
    }

    @Test(groups = {"regression"}, description = "TC-010: Weak password")
    public void tc010_weakPassword() {
        TestUser u = TestUser.newUser("Male");
        RegisterPage register = registerPage();
        register.fillAndSubmit(u.first, u.last, u.mobile, u.email, u.gender, "Test123");
        Assert.assertTrue(register.message().contains("Password must be"));
    }

    @Test(groups = {"regression"}, description = "TC-011: Gender not selected")
    public void tc011_genderNotSelected() {
        TestUser u = TestUser.newUser("Male");
        RegisterPage register = registerPage();
        register.fillAndSubmit(u.first, u.last, u.mobile, u.email, "", Config.PASSWORD);
        Assert.assertTrue(register.message().contains("All fields are mandatory"));
    }
}
