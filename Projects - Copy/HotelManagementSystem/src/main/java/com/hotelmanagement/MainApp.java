package com.hotelmanagement;

import javafx.scene.text.Font;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.geometry.Rectangle2D;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        Font.loadFont(getClass().getResourceAsStream("/fonts/Cinzel-Regular.ttf"), 42);
        FXMLLoader loader = new FXMLLoader(getClass().getResource("main.fxml"));
        Parent root = loader.load();
        com.hotelmanagement.controller.MainController controller = loader.getController();

        // Extract Region to bind its physical size
        javafx.scene.layout.Region layoutRoot = (javafx.scene.layout.Region) root;

        // Apply an 80% scale to shrink the UI slightly so it fits perfectly on screen
        double scaleFactor = 0.80;
        javafx.scene.transform.Scale scale = new javafx.scene.transform.Scale(scaleFactor, scaleFactor, 0, 0);
        layoutRoot.getTransforms().add(scale);

        // Group ensures the ScrollPane reads the zoomed-out layout bounds instead of original bounds
        javafx.scene.Group scaledGroup = new javafx.scene.Group(layoutRoot);

        ScrollPane scrollRoot = new ScrollPane(scaledGroup);
        scrollRoot.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        scrollRoot.setFitToWidth(false); // Managed by bounds now
        scrollRoot.setFitToHeight(false);

        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        Scene scene = new Scene(scrollRoot, screenBounds.getWidth(), screenBounds.getHeight());

        // Inversely stretch the internal layout to exactly the window size so it stays responsive
        layoutRoot.prefWidthProperty().bind(scene.widthProperty().divide(scaleFactor).subtract(5));
        layoutRoot.prefHeightProperty().bind(scene.heightProperty().divide(scaleFactor).subtract(5));

        primaryStage.setTitle("Hotel Management System");
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.setMinWidth(1024 * scaleFactor);
        primaryStage.setMinHeight(600 * scaleFactor);

        primaryStage.setOnCloseRequest(event -> {
            if (controller.getHotelManager() != null) {
                controller.getHotelManager().saveData();
            }
        });

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
