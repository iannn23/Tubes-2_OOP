package com.labpro;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.labpro.controller.LoginController;


public class App extends Application {
    
    private MainController mainController;

//    @Override
//    public void start(Stage primaryStage) throws Exception {
//        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
//        Scene scene = new Scene(loader.load());
//
//        MainController controller = loader.getController();
//        controller.loadDashboard();
//
//        primaryStage.setTitle("Courier App");
//        primaryStage.setScene(scene);
//        primaryStage.show();

    // untuk testing login
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml")); // load resource
        Parent loginRoot = loginLoader.load();

        // Membuat scene login dan set scene tersebut sebagai primary
        Scene loginScene = new Scene(loginRoot); // Membuat object baru login scene
        primaryStage.setTitle("Login");
        primaryStage.setScene(loginScene);
        primaryStage.centerOnScreen();
        primaryStage.show();

        LoginController loginController = loginLoader.getController();
        loginController.setPrimaryStage(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}