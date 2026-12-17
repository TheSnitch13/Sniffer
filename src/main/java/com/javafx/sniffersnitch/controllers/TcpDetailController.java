package com.javafx.sniffersnitch.controllers;

import com.javafx.sniffersnitch.models.transport.TcpSegmentModel;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;

public class TcpDetailController {

    @FXML
    private Label lblTcpSourcePort;

    @FXML
    private Label lblTcpDestPort;

    @FXML
    private Label lblTcpSequence;

    @FXML
    private Label lblTcpAck;

    @FXML
    private Label lblTcpFlags;

    @FXML
    private Label lblTcpWindow;

    @FXML
    private Button lblTcpFlagsInfo;

    /**
     * Este método es invocado por el IPv4FilterController justo después de cargar el FXML
     */
    public void initData(TcpSegmentModel tcpData) {
        if (tcpData == null) return;

        lblTcpSourcePort.setText(String.valueOf(tcpData.getSourcePort()));
        lblTcpDestPort.setText(String.valueOf(tcpData.getDestinationPort()));
        lblTcpSequence.setText(String.valueOf(tcpData.getSequenceNumber()));
        lblTcpAck.setText(String.valueOf(tcpData.getAcknowledgmentNumber()));

        // 1. FORMATEAR TAMAÑO DE VENTANA REAL
        lblTcpWindow.setText(tcpData.getWindowSize() + " bytes");

        // 2. TRADUCIR BANDERAS REALES A CADENA HUMANA
        int flags = tcpData.getFlags();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("0x%02X (", flags));

        // Evaluamos los bits individuales de las banderas TCP estándar
        if ((flags & 0x10) != 0) sb.append("ACK ");
        if ((flags & 0x08) != 0) sb.append("PSH ");
        if ((flags & 0x02) != 0) sb.append("SYN ");
        if ((flags & 0x01) != 0) sb.append("FIN ");
        if ((flags & 0x04) != 0) sb.append("RST ");

        if (sb.toString().endsWith(" ")) {
            sb.setLength(sb.length() - 1); // Quitamos el último espacio
        }
        sb.append(")");

        lblTcpFlags.setText(sb.toString());
    }

    @FXML
    private void handleFlagsInfoClick() {
        // 1. Usar Dialog base
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Diccionario de Banderas TCP");

        javafx.scene.control.DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setHeaderText("Guía Rápida de Control de Flujo (Flags)");

        String mensaje = "Las banderas (Flags) son bits de control que dirigen la conexión:\n\n" +
                "• SYN (Synchronize): '¡Hola!' Se usa para iniciar la conexión (saludo inicial).\n\n" +
                "• ACK (Acknowledgment): '¡Recibido!' Confirma que los datos anteriores llegaron bien.\n\n" +
                "• PSH (Push): '¡Urgente!' Envía los datos directamente a la aplicación sin esperar.\n\n" +
                "• FIN (Finish): '¡Adiós!' Termina la conexión de manera educada y ordenada.\n\n" +
                "• RST (Reset): '¡Corta!' Aborta la conexión inmediatamente por un error grave o puerto cerrado.\n\n" +
                "• URG (Urgent): Indica que ciertos datos dentro del paquete son prioritarios.";

        // 2. Crear el Label con el ancho controlado
        javafx.scene.control.Label contentLabel = new javafx.scene.control.Label(mensaje);
        contentLabel.setWrapText(true);
        contentLabel.setPrefWidth(480); // Evita el estiramiento horizontal excesivo

        dialogPane.setContent(contentLabel);
        dialogPane.getButtonTypes().add(javafx.scene.control.ButtonType.OK);

        // 3. CARGA COMPLETA DEL ESTILO
        // Como en tu otra ventana sí funcionó, usemos exactamente la misma lógica de búsqueda de recurso:
        try {
            String cssPath = getClass().getResource("/com/javafx/css/Alerts.css").toExternalForm();
            dialogPane.getStylesheets().add(cssPath);
        } catch (Exception e) {
            try {
                String cssPathAlt = getClass().getResource("/com/javafx/css/Alerts.css").toExternalForm();
                dialogPane.getStylesheets().add(cssPathAlt);
            } catch (Exception ex) {
                // Si falla el archivo externo, le inyectamos estilos de emergencia directamente al panel
                dialogPane.setStyle("-fx-background-color: #000000; -fx-border-color: #333333;");
                contentLabel.setStyle("-fx-text-fill: #00FF00; -fx-font-family: 'Consolas'; -fx-font-size: 13px;");
            }
        }

        dialogPane.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        dialog.setResizable(true);
        dialog.showAndWait();
    }
}