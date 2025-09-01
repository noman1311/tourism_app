package com.example.tour_project;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

//import static com.example.tour_project.Main.setflag;

public class Main extends Application {

    private static String loggedInUsername;

//    private static boolean flag = false;
//
//    public static void setflag(boolean a){
//        flag = a;
//    }
//    public static boolean getflag(){return flag;}

    public static String getLoggedInUsername() {return loggedInUsername;}

    @Override
    public void start(Stage primaryStage) throws Exception {
        Properties properties = new Properties();
        try (FileInputStream fis = new FileInputStream("saveduser.properties")) {
            properties.load(fis);
        } catch (IOException e) {
            System.out.println("No existing login state found. Starting fresh.");
        }

        boolean isLoggedIn = Boolean.parseBoolean(properties.getProperty("isLoggedIn", "false"));
        loggedInUsername = properties.getProperty("username", null);
//        System.out.println(loggedInUsername);
//        setflag(true);
        if (isLoggedIn) {
            // User is already logged in; show the homepage
            FXMLLoader loader = new FXMLLoader(getClass().getResource("homePage.fxml"));
            Parent root = loader.load();
            primaryStage.setScene(new Scene(root));
        } else {
            // User is not logged in; show the login page
            FXMLLoader loader = new FXMLLoader(getClass().getResource("userLogin.fxml"));
            Parent root = loader.load();
            primaryStage.setScene(new Scene(root));
            primaryStage.setResizable(false);
            primaryStage.setMaximized(false);
        }

        primaryStage.setTitle("Tour Management System");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

