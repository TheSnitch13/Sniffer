package com.javafx.sniffersnitch.controllers;

import com.javafx.sniffersnitch.services.CaptureService;
import com.javafx.sniffersnitch.utils.SceneManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.util.Duration;
import javafx.application.Platform;

public class CaptureLoadingController {

    @FXML
    private ProgressBar progressBar;

    @FXML
    private ProgressIndicator progressIndicator;

    @FXML
    private Label lblPercentage;

    @FXML
    private Label lblCountdown;

    private int seconds = 20;

    @FXML
    public void initialize() {

        Timeline timeline = new Timeline(

                new KeyFrame(Duration.seconds(1), event -> {

                    seconds--;

                    // progreso
                    double progress = (20.0 - seconds) / 20.0;

                    progressBar.setProgress(progress);

                    progressIndicator.setProgress(progress);

                    // porcentaje
                    int percentage = (int)(progress * 100);

                    lblPercentage.setText(
                            percentage + "%"
                    );

                    // contador
                    lblCountdown.setText(
                            "Tiempo restante: " + seconds + "s"
                    );

                    // termina
                    if (seconds <= 0) {

                        finishCapture();

                    }
                })
        );

        timeline.setCycleCount(20);

        timeline.play();


    }

    private void finishCapture() {

        CaptureService.stopCapture();

        Platform.runLater(() -> {

            if (CaptureService.getPackets().isEmpty()) {

                Alert alert =
                        new Alert(Alert.AlertType.ERROR);

                alert.setTitle("Error");

                alert.setHeaderText(null);

                alert.setContentText(
                        "Hubo un error en la captura de paquetes"
                );

                alert.showAndWait();

                SceneManager.switchView(
                        "/com/javafx/views/SelectInterface.fxml"
                );

            } else {

                SceneManager.switchView(
                        "/com/javafx/views/SelectProtocol.fxml"
                );
            }
        });
    }
}