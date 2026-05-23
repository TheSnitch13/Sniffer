package com.javafx.sniffersnitch.controllers;

import com.javafx.sniffersnitch.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;

public class MainMenuController {

    @FXML
    private StackPane contentPane;

    @FXML
    public void initialize() {

        // Registrar panel principal
        SceneManager.setContentPane(contentPane);

        // Vista inicial
        SceneManager.switchView(
                "/com/javafx/views/MainOptions.fxml"
        );
    }
}