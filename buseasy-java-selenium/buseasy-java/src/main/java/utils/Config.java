package utils;

import java.io.File;

public class Config {
    public static final String PASSWORD = "Test@1234";
    public static final int TIMEOUT_SECONDS = 10;

    private Config() {
    }

    /** Opens app/buseasy.html from the project folder (or -DappUrl=... if given). */
    public static String appUrl() {
        String url = System.getProperty("appUrl");
        if (url != null && !url.trim().isEmpty() && !url.startsWith("${")) {
            return url;
        }
        return new File("app/buseasy.html").getAbsoluteFile().toURI().toString();
    }
}
