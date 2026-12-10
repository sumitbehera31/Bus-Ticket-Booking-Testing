package utils;

import java.util.concurrent.ThreadLocalRandom;

/** A unique test user (email and mobile are different on every run). */
public class TestUser {
    public String first = "Rahul";
    public String last = "Sharma";
    public String mobile;
    public String email;
    public String gender;
    public String password = Config.PASSWORD;

    public static TestUser newUser(String gender) {
        TestUser u = new TestUser();
        u.gender = gender;
        u.mobile = "9" + ThreadLocalRandom.current().nextLong(100000000L, 1000000000L);
        u.email = "user" + System.nanoTime() + "@test.com";
        return u;
    }
}
