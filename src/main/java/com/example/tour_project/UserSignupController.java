package com.example.tour_project;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class UserSignupController {

    @FXML
    private TextField full_name;

    @FXML
    private TextField username;

    @FXML
    private TextField email;

    @FXML
    private TextField address;

    @FXML
    private TextField contact;

    @FXML
    private PasswordField password;

    @FXML
    private PasswordField confirm_password;

    @FXML
    private Button already_signed_in;

    @FXML
    private void initialize() {
        // Add listeners to all fields to handle prompt text visibility
        addTextListener(full_name);
        addTextListener(username);
        addTextListener(email);
        addTextListener(address);
        addTextListener(contact);
        addTextListener(password);
        addTextListener(confirm_password);
    }

    // Method to handle prompt text visibility
    private void addTextListener(TextField textField) {
        // Listener to detect if the user starts typing
        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.isEmpty()) {
                // If the field is not empty, clear the prompt text
                textField.setStyle("-fx-prompt-text-fill: transparent;");
            } else {
                // Restore default prompt text styling
                textField.setStyle("-fx-prompt-text-fill: derive(-fx-control-inner-background, -30%);");
            }
        });
    }

    private void addTextListener(PasswordField passwordField) {
        passwordField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.isEmpty()) {
                passwordField.setStyle("-fx-prompt-text-fill: transparent;");
            } else {
                passwordField.setStyle("-fx-prompt-text-fill: derive(-fx-control-inner-background, -30%);");
            }
        });
    }

    @FXML
    private void handleAlreadySignedIn(ActionEvent event) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("userLogin.fxml"));
            Scene loginScene = new Scene(fxmlLoader.load());
            Stage stage = (Stage) already_signed_in.getScene().getWindow();
            stage.setScene(loginScene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load login page.");
        }
    }

    @FXML
    private void handleSignUp(ActionEvent event) {
        String fullNameInput = full_name.getText().trim();
        String usernameInput = username.getText().trim();
        String emailInput = email.getText().trim();
        String addressInput = address.getText().trim();
        String contactInput = contact.getText().trim();
        String passwordInput = password.getText();
        String confirmPasswordInput = confirm_password.getText();

        if (fullNameInput.isEmpty() || usernameInput.isEmpty() || emailInput.isEmpty() ||
                addressInput.isEmpty() || contactInput.isEmpty() ||
                passwordInput.isEmpty() || confirmPasswordInput.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Error", "All fields are required.");
            return;
        }

        if (!passwordInput.equals(confirmPasswordInput)) {
            showAlert(Alert.AlertType.ERROR, "Error", "Passwords do not match.");
            return;
        }

        boolean isInserted = insertUserIntoDatabase(fullNameInput, usernameInput, emailInput, addressInput, contactInput, passwordInput);
        if (isInserted) {
            showAlert(Alert.AlertType.INFORMATION, "Success", "Account created successfully!");
            clearFields();
            handleAlreadySignedIn(event);
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to create account. Try again later.");
        }
    }

    private boolean insertUserIntoDatabase(String fullName, String username, String email, String address, String contact, String password) {
        final String DB_URL = "jdbc:mysql://localhost:3306/login_schema";
        final String DB_USER = "root";
        final String DB_PASSWORD = "@ch3ch0hch3!";

        String insertQuery = "INSERT INTO users (fullname, username, email, address, contact, password, packageid) VALUES (?, ?, ?, ?, ?, ?, 0)";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement preparedStatement = connection.prepareStatement(insertQuery)) {

            preparedStatement.setString(1, fullName);
            preparedStatement.setString(2, username);
            preparedStatement.setString(3, email);
            preparedStatement.setString(4, address);
            preparedStatement.setString(5, contact);
            preparedStatement.setString(6, password);
//            preparedStatement.setString(7, packageid);

            int rowsAffected = preparedStatement.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearFields() {
        full_name.clear();
        username.clear();
        email.clear();
        address.clear();
        contact.clear();
        password.clear();
        confirm_password.clear();
    }
}
