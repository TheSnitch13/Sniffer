package com.javafx.sniffersnitch.controllers;

import com.javafx.sniffersnitch.models.transport.UdpSegmentModel;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class UdpDetailController {

    @FXML
    private Label lblUdpSourcePort;

    @FXML
    private Label lblUdpDestPort;

    @FXML
    private Label lblUdpLength;

    @FXML
    private Label lblUdpChecksum;

    public void initData(UdpSegmentModel udpData) {
        if (udpData == null) return;

        // Inyectamos los datos formateados en sus respectivos componentes visuales
        lblUdpSourcePort.setText(String.valueOf(udpData.getSourcePort()));
        lblUdpDestPort.setText(String.valueOf(udpData.getDestinationPort()));
        lblUdpLength.setText(udpData.getLength() + " bytes (Cabecera + Datos)");
        lblUdpChecksum.setText(String.format("0x%04X", udpData.getChecksum()));
    }

    @FXML
    private void handleUdpHelpClick() {
        // 1. Cambiar Alert por Dialog base para evitar los límites estrictos del sistema operativo
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Información del Protocolo UDP");

        javafx.scene.control.DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setHeaderText("User Datagram Protocol (UDP)");

        String explicacion = "A diferencia de TCP, UDP es un protocolo simplificado y no orientado a conexión.\n\n" +
                "¿Por qué es tan corto?\n" +
                "• No realiza un saludo inicial (Handshake).\n" +
                "• No numera los paquetes (sin Secuencias ni Acuses de Recibo).\n" +
                "• No controla el flujo de datos (sin Banderas ni Tamaños de Ventana).\n\n" +
                "Filosofía de UDP:\n" +
                "Envía los datos de inmediato hacia el destino sin importar si se pierden en el camino. " +
                "Es ideal para transmisiones en tiempo real donde la velocidad es prioritaria, " +
                "tales como consultas mDNS (descubrimiento local), streaming de video, VoIP o videojuegos.";

        // 2. Crear un Label dedicado con ajuste automático y ancho controlado
        javafx.scene.control.Label contentLabel = new javafx.scene.control.Label(explicacion);
        contentLabel.setWrapText(true);
        contentLabel.setPrefWidth(480); // Ancho ideal para la densidad del texto explicativo

        dialogPane.setContent(contentLabel);
        dialogPane.getButtonTypes().add(javafx.scene.control.ButtonType.OK);

        // =========================================================================
        // CONTROL TOTAL POR CÓDIGO (Inyección oscura a prueba de fallos de ruta CSS)
        // =========================================================================

        // Contenedor principal: Fondo negro absoluto y borde gris minimalista
        dialogPane.setStyle("-fx-background-color: #000000; -fx-border-color: #333333; -fx-border-width: 1px;");

        // Cuerpo del mensaje: Texto en verde neón brillante y tipografía monoespaciada
        contentLabel.setStyle("-fx-text-fill: #00FF00 !important; -fx-font-family: 'Consolas'; -fx-font-size: 13px;");

        // Oscurecer el fondo del panel del encabezado (Header)
        javafx.scene.Node headerPanel = dialogPane.lookup(".header-panel");
        if (headerPanel != null) {
            headerPanel.setStyle("-fx-background-color: #000000;");
        }

        // Forzar que el título del Header sea verde y resalte
        for (javafx.scene.Node node : dialogPane.lookupAll(".label")) {
            if (node != contentLabel) {
                node.setStyle("-fx-text-fill: #00FF00; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold;");
            }
        }

        // Oscurecer la barra inferior donde descansa el botón
        javafx.scene.Node buttonBar = dialogPane.lookup(".button-bar");
        if (buttonBar != null) {
            buttonBar.setStyle("-fx-background-color: #0a0a0a;");
        }

        // 3. ESTILIZAR Y REDUCIR EL TAMAÑO DEL BOTÓN
        javafx.scene.control.Button btnAceptar = (javafx.scene.control.Button) dialogPane.lookupButton(javafx.scene.control.ButtonType.OK);
        if (btnAceptar != null) {
            btnAceptar.setStyle(
                    "-fx-background-color: #222222; " +
                            "-fx-text-fill: #ffffff; " +
                            "-fx-border-color: #444444; " +
                            "-fx-background-radius: 4px; " +
                            "-fx-border-radius: 4px; " +
                            "-fx-pref-width: 100px; " +
                            "-fx-pref-height: 28px; " +
                            "-fx-font-size: 12px;"
            );

            // Efecto hover interactivo por código
            btnAceptar.setOnMouseEntered(e -> btnAceptar.setStyle(
                    "-fx-background-color: #005577; -fx-text-fill: #ffffff; -fx-border-color: #00fffa; -fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 100px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            ));
            btnAceptar.setOnMouseExited(e -> btnAceptar.setStyle(
                    "-fx-background-color: #222222; -fx-text-fill: #ffffff; -fx-border-color: #444444; -fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 100px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            ));
        }

        // 4. Intento secundario de enlazar el archivo CSS por si las dudas
        try {
            dialogPane.getStylesheets().add(getClass().getResource("/com/javafx/css/Alerts.css").toExternalForm());
        } catch (Exception e) {
            // Los estilos inline del paso superior mantendrán el look a salvo si falla la ruta
        }

        dialogPane.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        dialog.setResizable(true);
        dialog.showAndWait();
    }
}