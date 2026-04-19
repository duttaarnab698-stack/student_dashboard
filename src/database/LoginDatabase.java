package database;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Stores the one allowed login credential for the application.
 *
 * The first username and password entered by the user are saved. After that,
 * only the same username and password can be used to log in again.
 */
public class LoginDatabase {
    private static final Path LOGIN_FILE = Paths.get("data", "login.properties");
    private static final String USERNAME_KEY = "username";
    private static final String PASSWORD_KEY = "password";

    public boolean hasRegisteredUser() {
        return Files.exists(LOGIN_FILE);
    }

    public boolean saveFirstUser(String username, String password) {
        Properties properties = new Properties();
        properties.setProperty(USERNAME_KEY, username);
        properties.setProperty(PASSWORD_KEY, password);

        try {
            Files.createDirectories(LOGIN_FILE.getParent());
            try (OutputStream outputStream = Files.newOutputStream(LOGIN_FILE)) {
                properties.store(outputStream, "Student Management System login");
            }
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    public boolean isValidLogin(String username, String password) {
        Properties properties = loadProperties();
        return username.equals(properties.getProperty(USERNAME_KEY))
                && password.equals(properties.getProperty(PASSWORD_KEY));
    }

    private Properties loadProperties() {
        Properties properties = new Properties();

        try (InputStream inputStream = Files.newInputStream(LOGIN_FILE)) {
            properties.load(inputStream);
        } catch (IOException ex) {
            return properties;
        }

        return properties;
    }
}
