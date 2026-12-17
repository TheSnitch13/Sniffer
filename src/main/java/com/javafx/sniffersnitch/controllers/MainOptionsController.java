package com.javafx.sniffersnitch.controllers;

import com.javafx.sniffersnitch.models.network.IPv4PacketModel;
import com.javafx.sniffersnitch.models.network.IPv6PacketModel;
import com.javafx.sniffersnitch.models.network.ArpPacketModel;
import com.javafx.sniffersnitch.models.network.NetworkPacket;
import com.javafx.sniffersnitch.services.CaptureService;
import com.javafx.sniffersnitch.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import org.pcap4j.core.PcapHandle;
import org.pcap4j.core.Pcaps;
import org.pcap4j.packet.Packet;

import java.io.File;
import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class MainOptionsController {

    @FXML
    private void handleLiveCapture() {
        SceneManager.switchView(
                "/com/javafx/views/SelectInterface.fxml"
        );
    }

    @FXML
    private void handleOpenCapture() {
        // 1. Configurar el explorador de archivos nativo para buscar el .pcap
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Abrir Evidencia PCAP");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivos de Red PCAP (*.pcap)", "*.pcap")
        );

        // Abrir la ventana de diálogo usando el truco de buscar una escena activa para el OwnerWindow
        File file = fileChooser.showOpenDialog(null);
        if (file == null) {
            return; // El usuario canceló la selección o cerró la ventana
        }

        PcapHandle handle = null;
        try {
            // 2. Abrir el archivo .pcap en modo lectura Offline usando Pcap4J
            handle = Pcaps.openOffline(file.getAbsolutePath());

            // Extraer el primer paquete guardado en el archivo
            Packet packet = handle.getNextPacket();

            if (packet != null) {
                // 3. Limpiar la lista estática del servicio para que no se mezclen capturas viejas
                CaptureService.getPackets().clear();

                // 4. Calcular los metadatos globales del paquete
                int length = packet.length();

                Timestamp ts = handle.getTimestamp();
                String timestamp = (ts != null)
                        ? ts.toInstant().atZone(ZoneId.systemDefault()).toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSSSSS"))
                        : "00:00:00.000000";

                String hexDump = org.pcap4j.util.ByteArrays.toHexString(packet.getRawData(), " ");

                // 5. Invocamos directamente tu motor en CaptureService para clasificarlo
                CaptureService.processPacket(packet);

                // 6. Revisar qué tipo de paquete se insertó en la lista y redirigir
                if (!CaptureService.getPackets().isEmpty()) {
                    NetworkPacket parsedPacket = CaptureService.getPackets().get(0);

                    if (parsedPacket instanceof IPv4PacketModel) {
                        SceneManager.switchView("/com/javafx/views/IPv4Filter.fxml");
                    } else if (parsedPacket instanceof IPv6PacketModel) {
                        SceneManager.switchView("/com/javafx/views/IPv6Filter.fxml");
                    } else if (parsedPacket instanceof ArpPacketModel) {
                        SceneManager.switchView("/com/javafx/views/ARPFilter.fxml");
                    } else {
                        mostrarAlertaError("Protocolo No Soportado", "El paquete se procesó pero no coincide con IPv4, IPv6 o ARP.");
                    }
                } else {
                    mostrarAlertaError("No clasificado", "El paquete no pudo ser interpretado por los filtros del sistema.");
                }

            } else {
                mostrarAlertaError("Archivo Vacío", "El archivo .pcap seleccionado no contiene ningún paquete.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlertaError("Error de Lectura", "Ocurrió un error al abrir el archivo forense: " + e.getMessage());
        } finally {
            if (handle != null) {
                handle.close();
            }
        }
    }

    private void mostrarAlertaError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error de Apertura");
        alert.setHeaderText(titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}