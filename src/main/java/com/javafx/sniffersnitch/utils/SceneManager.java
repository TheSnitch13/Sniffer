package com.javafx.sniffersnitch.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

public class SceneManager {

    private static StackPane contentPane;

    // Registrar el panel principal
    public static void setContentPane(StackPane pane) {

        contentPane = pane;
    }

    // Cambiar vista
    public static void switchView(String fxml) {

        try {

            Parent view = FXMLLoader.load(
                    SceneManager.class.getResource(fxml)
            );

            contentPane.getChildren().clear();

            contentPane.getChildren().add(view);

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}