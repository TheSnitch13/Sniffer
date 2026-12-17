package com.javafx.sniffersnitch.controllers;

import com.javafx.sniffersnitch.models.network.ArpPacketModel;
import com.javafx.sniffersnitch.models.network.IPv4PacketModel;
import com.javafx.sniffersnitch.models.network.IPv6PacketModel;
import com.javafx.sniffersnitch.services.PacketFilter;
import com.javafx.sniffersnitch.utils.SceneManager;
import javafx.fxml.FXML;

import java.util.List;

public class SelectProtocolController {

    /**
     * Reestructuración estética y funcional del aviso preventivo de ausencia de tráfico.
     * Mantiene el look Cyberpunk unificado del Sniffer.
     */
    private void showNoPacketsAlert() {
        // 1. Instanciamos Dialog base en lugar de Alert nativa
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Sin datos");

        javafx.scene.control.DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setHeaderText("Módulo sin registros");

        // 2. Encapsulamos el contenido en un Label controlado para evitar desbordes de caja
        javafx.scene.control.Label contentLabel = new javafx.scene.control.Label(
                "No se han detectado paquetes capturados para este protocolo en el búfer actual."
        );
        contentLabel.setWrapText(true);
        contentLabel.setPrefWidth(400); // Proporción rectangular limpia

        dialogPane.setContent(contentLabel);
        dialogPane.getButtonTypes().add(javafx.scene.control.ButtonType.OK);

        // =========================================================================
        // INYECCIÓN OSCURA POR CÓDIGO (Blindaje contra fallos de rutas CSS)
        // =========================================================================

        // Contenedor principal: Fondo negro absoluto y contorno gris minimalista
        dialogPane.setStyle("-fx-background-color: #000000; -fx-border-color: #333333; -fx-border-width: 1px;");

        // Cuerpo del texto: Estilo terminal en verde neón brillante
        contentLabel.setStyle("-fx-text-fill: #00FF00 !important; -fx-font-family: 'Consolas'; -fx-font-size: 13px;");

        // Quitar gris del fondo del encabezado (Header)
        javafx.scene.Node headerPanel = dialogPane.lookup(".header-panel");
        if (headerPanel != null) {
            headerPanel.setStyle("-fx-background-color: #000000;");
        }

        // Forzar títulos de cabeceras nativas a verde negrita
        for (javafx.scene.Node node : dialogPane.lookupAll(".label")) {
            if (node != contentLabel) {
                node.setStyle("-fx-text-fill: #00FF00; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold;");
            }
        }

        // Modificar la barra inferior gris donde descansa el botón
        javafx.scene.Node buttonBar = dialogPane.lookup(".button-bar");
        if (buttonBar != null) {
            buttonBar.setStyle("-fx-background-color: #0a0a0a;");
        }

        // 3. CONTROL DE TAMAÑO Y COLOR DEL BOTÓN "OK"
        javafx.scene.control.Button btnAceptar = (javafx.scene.control.Button) dialogPane.lookupButton(javafx.scene.control.ButtonType.OK);
        if (btnAceptar != null) {
            btnAceptar.setStyle(
                    "-fx-background-color: #222222; -fx-text-fill: #ffffff; -fx-border-color: #444444; " +
                            "-fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 95px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            );

            // Efecto Hover interactivo (Cambio a azul cian al pasar el cursor)
            btnAceptar.setOnMouseEntered(e -> btnAceptar.setStyle(
                    "-fx-background-color: #005577; -fx-text-fill: #ffffff; -fx-border-color: #00fffa; " +
                            "-fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 95px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            ));
            btnAceptar.setOnMouseExited(e -> btnAceptar.setStyle(
                    "-fx-background-color: #222222; -fx-text-fill: #ffffff; -fx-border-color: #444444; " +
                            "-fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 95px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            ));
        }

        dialogPane.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        dialog.setResizable(true);
        dialog.showAndWait();
    }

    public void handleIPv4() {
        List<IPv4PacketModel> ipv4Packets = PacketFilter.getIPv4Packets();
        if (ipv4Packets.isEmpty()) {
            showNoPacketsAlert();
            return;
        }
        SceneManager.switchView("/com/javafx/views/IPv4Filter.fxml");
    }

    public void handleIPv6() {
        List<IPv6PacketModel> ipv6Packets = PacketFilter.getIPv6Packets();
        if (ipv6Packets.isEmpty()) {
            showNoPacketsAlert();
            return;
        }
        SceneManager.switchView("/com/javafx/views/IPv6Filter.fxml");
    }

    public void handleARP() {
        List<ArpPacketModel> arpPackets = PacketFilter.getArpPackets();
        if (arpPackets.isEmpty()) {
            showNoPacketsAlert();
            return;
        }
        SceneManager.switchView("/com/javafx/views/ARPFilter.fxml");
    }

    @FXML
    private void handleBack() {
        SceneManager.switchView("/com/javafx/views/SelectInterface.fxml");
    }
}