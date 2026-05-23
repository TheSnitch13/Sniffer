package com.javafx.sniffersnitch.controllers;

import com.javafx.sniffersnitch.services.CaptureService;
import com.javafx.sniffersnitch.utils.SceneManager;
import javafx.fxml.FXML;

public class SelectInterfaceController {

    @FXML
    private void handleBack() {

        SceneManager.switchView(
                "/com/javafx/views/MainOptions.fxml"
        );
    }

    @FXML
    private void handleEthernet() {

        CaptureService.startCapture("Ethernet");
        SceneManager.switchView(
                "/com/javafx/views/Loading.fxml"
        );
    }

    @FXML
    private void handleWiFi() {

        CaptureService.startCapture("WiFi");

        SceneManager.switchView(
                "/com/javafx/views/Loading.fxml"
        );
    }

    @FXML
    private void handleLoopBack() {

        CaptureService.startCapture("Loopback");

        SceneManager.switchView(
                "/com/javafx/views/Loading.fxml"
        );
    }
}