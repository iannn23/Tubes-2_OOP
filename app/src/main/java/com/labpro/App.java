package com.labpro;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.labpro.controller.LoginController;
import javafx.scene.Parent;


public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml")); // load resource
        Parent loginRoot = loginLoader.load();

        LoginController loginController = loginLoader.getController();
        loginController.setPrimaryStage(primaryStage);
        // Membuat scene login dan set scene tersebut sebagai primary
        Scene loginScene = new Scene(loginRoot); // Membuat object baru login scene
        primaryStage.setTitle("Login");
        primaryStage.setScene(loginScene);
        primaryStage.centerOnScreen();
        primaryStage.show();

    }

    public static void main(String[] args) {
        launch(args);
    }
}