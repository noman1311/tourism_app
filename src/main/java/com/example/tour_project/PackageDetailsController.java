package com.example.tour_project;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PackageDetailsController {

    private int id;

    @FXML
    private Label titleLabel;

    @FXML
    private Text descriptionText;

    @FXML
    private Label daysLabel;

    @FXML
    private Label vehiclesLabel;

    @FXML
    private HBox imageContainer;

    @FXML
    private Button bookNowButton;

    private String loggedInUsername;

    public void setPackageDetails(HomepageController.TourPackage tourPackage, String username) {
        id = tourPackage.getId();
        loggedInUsername = username;
        titleLabel.setText(tourPackage.getName());
        descriptionText.setText(tourPackage.getDescription());
        daysLabel.setText("Days: " + tourPackage.getDays());
        vehiclesLabel.setText("Vehicles: " + tourPackage.getVehicles());

        // Load images
        for (String imageUrl : tourPackage.getImages()) {
            ImageView imageView = new ImageView(new Image(imageUrl));
            imageView.setFitWidth(100);
            imageView.setFitHeight(100);
            imageContainer.getChildren().add(imageView);
        }
    }

    @FXML
    private void handleBookNow(ActionEvent event) {
        if (storePackageForUser(loggedInUsername, id)) {
            showAlert(Alert.AlertType.INFORMATION, "Success", "Package booked successfully!");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to book the package. Please try again later.");
        }
    }

    private boolean storePackageForUser(String username, int packageId) {
        final String DB_URL = "jdbc:mysql://localhost:3306/login_schema";
        final String DB_USER = "root";
        final String DB_PASSWORD = "@ch3ch0hch3!";

        String updateQuery = "UPDATE users SET packageid = ? WHERE username = ?";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement preparedStatement = connection.prepareStatement(updateQuery)) {

            preparedStatement.setInt(1, packageId);
            preparedStatement.setString(2, username);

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
}
