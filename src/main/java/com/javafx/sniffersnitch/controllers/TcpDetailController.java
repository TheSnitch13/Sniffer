package com.javafx.sniffersnitch.controllers;

import com.javafx.sniffersnitch.models.transport.TcpSegmentModel;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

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
    private void showFlagsHelp() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Guía de Banderas TCP (Flags)");
        alert.setHeaderText("¿Qué significan estas señales de control?");
        alert.setContentText(
                "• SYN: Inicia la conexión (Saludo inicial).\n" +
                        "• ACK: Confirma la recepción de datos previos.\n" +
                        "• PSH: Empuja los datos a la aplicación de inmediato.\n" +
                        "• FIN: Termina la conexión de forma ordenada.\n" +
                        "• RST: Aborta/Resetea la conexión por un error."
        );
        alert.showAndWait();
    }

    @FXML
    private void handleFlagsInfoClick() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Diccionario de Banderas TCP");
        alert.setHeaderText("Guía Rápida de Control de Flujo (Flags)");

        String mensaje = "Las banderas (Flags) son bits de control que dirigen la conexión:\n\n" +
                "• SYN (Synchronize): '¡Hola!' Se usa para iniciar la conexión (saludo inicial).\n\n" +
                "• ACK (Acknowledgment): '¡Recibido!' Confirma que los datos anteriores llegaron bien.\n\n" +
                "• PSH (Push): '¡Urgente!' Envía los datos directamente a la aplicación sin esperar.\n\n" +
                "• FIN (Finish): '¡Adiós!' Termina la conexión de manera educada y ordenada.\n\n" +
                "• RST (Reset): '¡Corta!' Aborta la conexión inmediatamente por un error grave o puerto cerrado.\n\n" +
                "• URG (Urgent): Indica que ciertos datos dentro del paquete son prioritarios.";

        alert.setContentText(mensaje);

        // Esto hace que la alerta tenga el estilo nativo de tu sistema operativo y espere el "Ok"
        alert.showAndWait();
    }
}