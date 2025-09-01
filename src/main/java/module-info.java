module com.example.tour_project {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires eu.hansolo.tilesfx;
    requires java.sql;
    requires com.google.gson;
    requires java.net.http;
    requires java.desktop;

    opens com.example.tour_project to javafx.fxml, com.google.gson;
    exports com.example.tour_project;
//    opens com.example.tour_project to com.google.gson;
//    exports com.example.tour_project;
}