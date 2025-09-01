package com.example.tour_project;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.*;

public class ProfileController {

    @FXML
    private TextField usernameField;
    @FXML
    private TextField fullNameField;
    @FXML
    private TextField addressField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField contactField;
    @FXML
    private PasswordField currentPasswordField;
    @FXML
    private PasswordField newPasswordField;
    @FXML
    private PasswordField reEnterPasswordField;
    @FXML
    private Button updatePasswordButton;
    @FXML
    private Button cancelButton;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/login_schema";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "@ch3ch0hch3!";

    private String loggedInUsername;

    public void initialize() {
        if(UserLoginController.getflag()) {
            loggedInUsername = UserLoginController.SessionManager.getLoggedInUsername();
        }
        else {
            loggedInUsername = Main.getLoggedInUsername();
//        System.out.println(loggedInUsername);
        }
        if (loggedInUsername != null) {
            fetchUserProfile();
            updatePasswordButton.setOnAction(event -> updatePassword());
            cancelButton.setOnAction(event -> resetFields());
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "No Logged-In User", "Please log in first.");
        }
    }

    private void fetchUserProfile() {
        String query = "SELECT username, fullname, address, email, contact FROM users WHERE username = ?";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, loggedInUsername);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                usernameField.setText(resultSet.getString("username"));
                fullNameField.setText(resultSet.getString("fullname"));
                addressField.setText(resultSet.getString("address"));
                emailField.setText(resultSet.getString("email"));
                contactField.setText(resultSet.getString("contact"));
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to fetch user profile", e.getMessage());
        }
    }

    private void updatePassword() {
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String reEnteredPassword = reEnterPasswordField.getText();

        if (currentPassword.isEmpty() || newPassword.isEmpty() || reEnteredPassword.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "All fields are required", "Please fill in all fields.");
            return;
        }

        if (!newPassword.equals(reEnteredPassword)) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Passwords do not match", "Please make sure the new password fields match.");
            return;
        }

        String query = "SELECT password FROM users WHERE username = ?";
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, loggedInUsername);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next() && resultSet.getString("password").equals(currentPassword)) {
                updatePasswordInDatabase(newPassword);
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Invalid Password", "The current password is incorrect.");
            }

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to validate password", e.getMessage());
        }
    }

    private void updatePasswordInDatabase(String newPassword) {
        String updateQuery = "UPDATE users SET password = ? WHERE username = ?";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement preparedStatement = connection.prepareStatement(updateQuery)) {

            preparedStatement.setString(1, newPassword);
            preparedStatement.setString(2, loggedInUsername);
            int rowsUpdated = preparedStatement.executeUpdate();

            if (rowsUpdated > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Password Updated", "Your password has been updated successfully.");
                resetFields();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Update Failed", "Failed to update password.");
            }

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update password", e.getMessage());
        }
    }

    private void resetFields() {
        currentPasswordField.clear();
        newPasswordField.clear();
        reEnterPasswordField.clear();
    }

    private void showAlert(Alert.AlertType alertType, String title, String header, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
