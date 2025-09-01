package com.example.tour_project;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

public class UserLoginController {

    @FXML
    private TextField username;  // Username input field

    @FXML
    private PasswordField password;  // Password input field

    @FXML
    private Button signin_button;  // Sign In button

    @FXML
    private Button create_account_button;  // Create Account button

    private static boolean flag = false;

    public static void setflag(boolean a){
        flag = a;
    }
    public static boolean getflag(){return flag;}

    public class SessionManager {
        private static String loggedInUsername;

        public static void setLoggedInUsername(String username) {
            loggedInUsername = username;
        }

        public static String getLoggedInUsername() {
            return loggedInUsername;
        }
    }

    // Database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/login_schema";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "@ch3ch0hch3!";

    @FXML
    private void handleSignIn(ActionEvent event) {
        // Get input data
        String usernameInput = username.getText().trim();
        String passwordInput = password.getText();

        // Validate fields
        if (usernameInput.isEmpty() || passwordInput.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Error", "Username and Password cannot be empty.");
            return;
        }

        // Authenticate the user
        boolean isAuthenticated = authenticateUser(usernameInput, passwordInput);
        if (isAuthenticated) {
            showAlert(Alert.AlertType.INFORMATION, "Success", "Login successful!");
            SessionManager.setLoggedInUsername(usernameInput);
            setflag(true);
//            System.out.println(SessionManager.getLoggedInUsername());
            // Save login state
            Properties properties = new Properties();
            try (FileOutputStream fos = new FileOutputStream("saveduser.properties")) {
                properties.setProperty("isLoggedIn", "true");
                properties.setProperty("username", SessionManager.getLoggedInUsername());
                properties.store(fos, null);
            } catch (IOException e) {
                e.printStackTrace();
            }
            loadHomePage();  // Load home page (or dashboard)
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Invalid username or password.");
        }
    }

    // Authenticate the user by checking the credentials from the database
    private boolean authenticateUser(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement statement = connection.prepareStatement(query)) {

            // Set parameters
            statement.setString(1, username);
            statement.setString(2, password);

            // Execute the query
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next();  // If user exists, return true

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to authenticate. Try again later.");
            return false;
        }
    }

    // Show an alert dialog with a custom message
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Handle 'Create Account' button click
    @FXML
    private void handleCreateAccount(ActionEvent event) {
        try {
            // Load the Sign Up page
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("UserSignup.fxml"));
//            AnchorPane signupPage = fxmlLoader.load();

            // Create a new scene for the Sign Up page
            Scene signupScene = new Scene(fxmlLoader.load());

            // Get the current stage (window) and set the new scene
            Stage stage = (Stage) create_account_button.getScene().getWindow();
            stage.setScene(signupScene);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load the signup page.");
        }
    }

    // Load the home page (or dashboard) after successful login
    private void loadHomePage() {
        try {
            // Load the home page FXML file
            FXMLLoader loader = new FXMLLoader(getClass().getResource("homePage.fxml"));
//            AnchorPane homePage = loader.load();

            // Create a new scene for the home page
            Scene homeScene = new Scene(loader.load());

            // Get the current stage (window) and set the new scene
            Stage stage = (Stage) signin_button.getScene().getWindow();
            stage.setScene(homeScene);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load the home page.");
        }
    }
}
