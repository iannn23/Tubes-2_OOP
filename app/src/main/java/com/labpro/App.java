package com.labpro;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
public class App extends Application {
    
    private MainController mainController;

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
        Scene scene = new Scene(loader.load());

        mainController = loader.getController();

        MainController controller = loader.getController();
        controller.loadDashboard();

        primaryStage.setTitle("Courier App");
        primaryStage.setScene(scene);
        
        primaryStage.setOnCloseRequest(event -> {
            System.out.println("Application closing - Cleaning up threads...");
            if (mainController != null) {
                mainController.stopDigitalClock();
            }
        });
        
        primaryStage.show();
        
        System.out.println("=== O.W.C.A Logistics System Started ===");
        if (mainController != null) {
            System.out.println("Digital Clock Thread: " + mainController.isDigitalClockRunning());
            System.out.println("Current Time: " + mainController.getCurrentTime());
        }
        System.out.println("=====================================");
    }

    public static void main(String[] args) {
        launch(args);
    }
}