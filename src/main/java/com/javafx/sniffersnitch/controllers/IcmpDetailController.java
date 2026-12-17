package com.javafx.sniffersnitch.controllers;

import com.javafx.sniffersnitch.models.transport.IcmpSegmentModel;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class IcmpDetailController {

    @FXML private Label lblIcmpType;
    @FXML private Label lblIcmpCode;
    @FXML private Label lblIcmpChecksum;
    @FXML private Label lblIcmpIdentifier;
    @FXML private Label lblIcmpSequence;

    public void initData(IcmpSegmentModel icmpData) {
        if (icmpData == null) return;

        // Traducción amigable de Tipos ICMP comunes
        String typeDesc;
        switch (icmpData.getType()) {
            case 0:  typeDesc = "0 - Echo Reply (Respuesta Ping)"; break;
            case 3:  typeDesc = "3 - Destination Unreachable"; break;
            case 5:  typeDesc = "5 - Redirect Message"; break;
            case 8:  typeDesc = "8 - Echo Request (Petición Ping)"; break;
            case 11: typeDesc = "11 - Time Exceeded (TTL expirado)"; break;
            default: typeDesc = icmpData.getType() + " - Tipo de Control"; break;
        }

        lblIcmpType.setText(typeDesc);
        lblIcmpCode.setText(String.valueOf(icmpData.getCode()));
        lblIcmpChecksum.setText(String.format("0x%04X", icmpData.getChecksum()));
        lblIcmpIdentifier.setText(String.valueOf(icmpData.getIdentifier()));
        lblIcmpSequence.setText(String.valueOf(icmpData.getSequenceNumber()));
    }

    @FXML
    private void handleIcmpHelpClick() {
        // 1. Usar Dialog base en lugar de Alert para evitar los límites visuales heredados del sistema
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Información del Protocolo ICMP");

        javafx.scene.control.DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setHeaderText("Internet Control Message Protocol (ICMP)");

        String info = "ICMP no es un protocolo diseñado para transportar datos de usuario (como páginas o descargas).\n\n" +
                "Su función es actuar como la herramienta de diagnóstico interno y control para la capa de red (IP).\n\n" +
                "Campos clave analizados:\n" +
                "• Type & Code: Definen la intención del mensaje (ej: Solicitar o responder un Ping).\n" +
                "• Identifier & Sequence: Ayudan al sistema operativo a sincronizar y emparejar qué respuesta de eco pertenece a qué petición enviada.";

        // 2. Crear un Label dedicado para evitar que el texto sea truncado o cortado
        javafx.scene.control.Label contentLabel = new javafx.scene.control.Label(info);
        contentLabel.setWrapText(true);
        contentLabel.setPrefWidth(480); // Mantiene una proporción horizontal limpia y elegante

        dialogPane.setContent(contentLabel);
        dialogPane.getButtonTypes().add(javafx.scene.control.ButtonType.OK);

        // =========================================================================
        // BLINDAJE OSCURO POR CÓDIGO (A prueba de fallos en rutas de recursos)
        // =========================================================================

        // Contenedor General: Fondo negro puro y borde gris oscuro minimalista
        dialogPane.setStyle("-fx-background-color: #000000; -fx-border-color: #333333; -fx-border-width: 1px;");

        // Contenido del Glosario: Letras en verde neón brillante y tipografía monoespaciada
        contentLabel.setStyle("-fx-text-fill: #00FF00 !important; -fx-font-family: 'Consolas'; -fx-font-size: 13px;");

        // Oscurecer por completo el panel superior del título (Header)
        javafx.scene.Node headerPanel = dialogPane.lookup(".header-panel");
        if (headerPanel != null) {
            headerPanel.setStyle("-fx-background-color: #000000;");
        }

        // Forzar a que las etiquetas nativas del Header adopten el color verde neón en negrita
        for (javafx.scene.Node node : dialogPane.lookupAll(".label")) {
            if (node != contentLabel) {
                node.setStyle("-fx-text-fill: #00FF00; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold;");
            }
        }

        // Oscurecer la barra inferior donde reposa el botón de confirmación
        javafx.scene.Node buttonBar = dialogPane.lookup(".button-bar");
        if (buttonBar != null) {
            buttonBar.setStyle("-fx-background-color: #0a0a0a;");
        }

        // 3. CONTROLAR Y REDUCIR EL DISEÑO DEL BOTÓN (Evita el tamaño masivo)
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

            // Transiciones visuales dinámicas (Efecto Hover) al interactuar
            btnAceptar.setOnMouseEntered(e -> btnAceptar.setStyle(
                    "-fx-background-color: #005577; -fx-text-fill: #ffffff; -fx-border-color: #00fffa; -fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 100px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            ));
            btnAceptar.setOnMouseExited(e -> btnAceptar.setStyle(
                    "-fx-background-color: #222222; -fx-text-fill: #ffffff; -fx-border-color: #444444; -fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 100px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            ));
        }

        // 4. Intento de respaldo para cargar la hoja de estilos global si se requiere
        try {
            dialogPane.getStylesheets().add(getClass().getResource("/com/javafx/css/Alerts.css").toExternalForm());
        } catch (Exception e) {
            // Si el archivo no está en esa ubicación, la inyección inline superior mantendrá la estética a salvo
        }

        dialogPane.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        dialog.setResizable(true);
        dialog.showAndWait();
    }

}