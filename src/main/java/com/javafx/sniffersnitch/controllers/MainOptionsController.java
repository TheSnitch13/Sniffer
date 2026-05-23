package com.javafx.sniffersnitch.controllers;

import com.javafx.sniffersnitch.utils.SceneManager;
import javafx.fxml.FXML;

public class MainOptionsController {

    @FXML
    private void handleLiveCapture() {

        SceneManager.switchView(
                "/com/javafx/views/SelectInterface.fxml"
        );
    }

    @FXML
    private void handleOpenCapture() {

        System.out.println("Abrir captura");
    }
}