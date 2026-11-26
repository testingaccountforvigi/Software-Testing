package utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Loads project settings from config.properties, with JVM properties taking priority. */
public final class ConfigReader {
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = ConfigReader.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input != null) {
                PROPERTIES.load(input);
            }
        } catch (IOException exception) {
            throw new ExceptionInInitializerError("Unable to read config.properties: " + exception.getMessage());
        }
    }

    private ConfigReader() {
    }

    public static String get(String key, String defaultValue) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue.trim();
        }

        String environmentKey = key.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase();
        String environmentValue = System.getenv(environmentKey);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue.trim();
        }

        String configuredValue = PROPERTIES.getProperty(key);
        return configuredValue == null || configuredValue.isBlank()
                ? defaultValue
                : configuredValue.trim();
    }

    public static String getBaseUrl() {
        return get("baseUrl", "https://opensource-demo.orangehrmlive.com").replaceAll("/+$", "");
    }

    public static String getLoginUrl() {
        return getBaseUrl() + get("loginPath", "/web/index.php/auth/login");
    }

    public static String getUsername() {
        return get("username", "Admin");
    }

    public static String getPassword() {
        return get("password", "admin123");
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless", "false"));
    }

    public static int getExplicitWaitSeconds() {
        return Integer.parseInt(get("explicitWaitSeconds", "15"));
    }

    public static int getPageLoadTimeoutSeconds() {
        return Integer.parseInt(get("pageLoadTimeoutSeconds", "45"));
    }
}
