package com.example.tour_project;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
//import java.awt.event.ActionEvent;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Properties;

public class HomepageController {

    @FXML
    private VBox packageContainer;

    @FXML
    private VBox sideMenu;

    @FXML
    private Button menuButton;


    @FXML
    private void initialize() {
        // Hide menu initially
        sideMenu.setVisible(false);
        sideMenu.setManaged(false);

        String apiUrl = "https://api.myjson.online/v1/records/1e8cd5d1-93e9-40e9-ab2f-be3f09149949";

        try {
            // Fetch JSON data
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // Parse JSON into a list of packages
            Gson gson = new Gson();
            JsonObject jsonObject = gson.fromJson(response.body(), JsonObject.class);
            jsonObject = jsonObject.get("data").getAsJsonObject();

//            System.out.println(jsonObject);

            if (jsonObject.has("tourPackages") && jsonObject.get("tourPackages").isJsonArray()) {
                Type listType = new TypeToken<List<TourPackage>>() {}.getType();
                List<TourPackage> packages = gson.fromJson(jsonObject.getAsJsonArray("tourPackages"), listType);

                if (packages != null) {
//                    System.out.println(packages);
                    // Populate the UI with packages
                    for (TourPackage tourPackage : packages) {
                        HBox packageBox = createPackageBox(tourPackage);
                        packageContainer.getChildren().add(packageBox);
                    }
                } else {
                    System.err.println("No packages found in the response.");
                }
            } else {
                System.err.println("Invalid JSON structure: 'tourPackages' key is missing or not an array.");
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Error fetching data: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }


    private HBox createPackageBox(TourPackage tourPackage) {
        HBox packageBox = new HBox();
        packageBox.setSpacing(10);
        packageBox.setStyle("-fx-border-color: #ccc; -fx-border-width: 1; -fx-padding: 10;");

        // Image
        ImageView imageView = new ImageView();
        imageView.setImage(new Image(tourPackage.getImage()));
        imageView.setFitWidth(100);
        imageView.setFitHeight(100);

        // Details
        VBox detailsBox = new VBox();
        detailsBox.setSpacing(5);

        Text nameText = new Text("Name: " + tourPackage.getName());
        Text priceText = new Text("Price: $" + tourPackage.getPrice());
        Text durationText = new Text("Duration: " + tourPackage.getDuration());

        detailsBox.getChildren().addAll(nameText, priceText, durationText);

        // Add components to HBox
        packageBox.getChildren().addAll(imageView, detailsBox);

        // Make the package clickable
        packageBox.setOnMouseClicked(event -> showPackageDetails(tourPackage, UserLoginController.SessionManager.getLoggedInUsername()));

        return packageBox;
    }

    @FXML
    private void toggleMenu() {
        boolean isVisible = sideMenu.isVisible();
        sideMenu.setVisible(!isVisible);
        sideMenu.setManaged(!isVisible); // Ensures layout recalculates
    }



    private void showPackageDetails(TourPackage tourPackage, String loggedInUsername) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("packageDetails.fxml"));
            Parent root = loader.load();

            PackageDetailsController controller = loader.getController();
            controller.setPackageDetails(tourPackage, loggedInUsername);

            Stage stage = new Stage();
            stage.setTitle(tourPackage.getName());
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void goToHomepage() {
        System.out.println("Navigating to Homepage");
        // Add navigation logic
    }

    @FXML
    private void goToProfile() {
        try {
            // Load the Profile FXML file
            FXMLLoader loader = new FXMLLoader(getClass().getResource("profile.fxml"));
            Parent root = loader.load();

            // Create a new Stage for the Profile view
            Stage profileStage = new Stage();
            profileStage.setTitle("User Profile");
            profileStage.setScene(new Scene(root));
            profileStage.show();

            // Remove the line that closes the homepage
            // Stage currentStage = (Stage) packageContainer.getScene().getWindow();
            // currentStage.close();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load Profile view", e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String header, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }


    @FXML
    private void openMenu() {
        System.out.println("Opening Menu");
        // Add menu logic
    }

    @FXML
    private void handleLogout(ActionEvent event) throws IOException {
        Properties properties = new Properties();
        try (FileOutputStream fos = new FileOutputStream("saveduser.properties")) {
            properties.setProperty("isLoggedIn", "false");
            properties.store(fos, null);
        } catch (IOException e) {
            e.printStackTrace();
        }
        try {
            // Show a success alert
            showAlert(Alert.AlertType.INFORMATION, "Logout", "Logged out successfully!");

            // Load the UserSignin FXML
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("userLogin.fxml"));
            Scene signinScene = new Scene(fxmlLoader.load());

            // Get the current stage and set the new scene
            Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.setScene(signinScene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load the login page.");
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Model class for TourPackage
    public static class TourPackage {
        private int id;
        private String name;
        private String image;
        private double price;
        private String duration;
        private String description;
        private String days;
        private String vehicles;
        private List<String> images;

        public int getId() {return id;}

        public String getDays() {
            return days;
        }
        public String getDescription() {
            return description;
        }
        public String getVehicles() {
            return vehicles;
        }

        public List<String> getImages() {
            return images;
        }

        public String getName() {
            return name;
        }

        public String getImage() {
            return image;
        }

        public double getPrice() {
            return price;
        }

        public String getDuration() {
            return duration;
        }
    }
}
