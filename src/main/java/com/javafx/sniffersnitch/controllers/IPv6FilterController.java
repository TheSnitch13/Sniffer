package com.javafx.sniffersnitch.controllers;

import com.javafx.sniffersnitch.models.network.IPv6PacketModel;
import com.javafx.sniffersnitch.models.network.NetworkPacket;
import com.javafx.sniffersnitch.services.CaptureService;
import com.javafx.sniffersnitch.utils.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Region;

public class IPv6FilterController {

    @FXML private TableView<IPv6PacketModel> ipv6Table;
    @FXML private TableColumn<IPv6PacketModel, Integer> colIndex;
    @FXML private TableColumn<IPv6PacketModel, String> colProtocol;
    @FXML private TableColumn<IPv6PacketModel, String> colSource;
    @FXML private TableColumn<IPv6PacketModel, String> colDestination;
    @FXML private TableColumn<IPv6PacketModel, String> colInfo;

    @FXML private TextField txtBuscar;
    @FXML private TextArea hexArea;

    // Etiquetas de detalle inferior
    @FXML private Label lblSourceMac, lblDestinationMac, lblEthertype, lblLength, lblTimestamp, lblProtocol;

    private ObservableList<IPv6PacketModel> masterData = FXCollections.observableArrayList();
    private FilteredList<IPv6PacketModel> filteredData;

    @FXML
    public void initialize() {
        // Mapear columnas con el modelo
        colIndex.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(String.valueOf(getIndex() + 1));
                }
            }
        });
        colProtocol.setCellValueFactory(new PropertyValueFactory<>("encapsulatedProtocol"));
        colSource.setCellValueFactory(new PropertyValueFactory<>("sourceIp"));
        colDestination.setCellValueFactory(new PropertyValueFactory<>("destinationIp"));
        colInfo.setCellValueFactory(new PropertyValueFactory<>("informacionResumen"));

        // Llenar datos filtrando desde el servicio de captura solo los paquetes IPv6
        for (NetworkPacket p : CaptureService.getPackets()) {
            if (p instanceof IPv6PacketModel) {
                masterData.add((IPv6PacketModel) p);
            }
        }

        filteredData = new FilteredList<>(masterData, p -> true);
        ipv6Table.setItems(filteredData);

        // Listener del buscador dinámico
        txtBuscar.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(packet -> {
                if (newValue == null || newValue.isEmpty()) return true;
                String lowerCaseFilter = newValue.toLowerCase();

                if (packet.getSourceIp().toLowerCase().contains(lowerCaseFilter)) return true;
                if (packet.getDestinationIp().toLowerCase().contains(lowerCaseFilter)) return true;
                if (packet.getEncapsulatedProtocol().toLowerCase().contains(lowerCaseFilter)) return true;
                return false;
            });
        });

        // Listener de selección de filas
        ipv6Table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                mostrarDetallesPaquete(newSelection);
            }
        });
    }

    private void mostrarDetallesPaquete(IPv6PacketModel packet) {
        // Volcar el Hexadecimal crudo
        hexArea.setText(packet.getHexDump());

        // Renderizar Capa 2 (Datos Reales extraídos del paquete)
        lblSourceMac.setText(packet.getSourceMac());
        lblDestinationMac.setText(packet.getDestinationMac());
        lblEthertype.setText("0x86DD (IPv6)");

        // Datos de control inferiores
        lblLength.setText(String.valueOf(packet.getLength()) + " bytes");
        lblTimestamp.setText(packet.getTimestamp());
        lblProtocol.setText(packet.getEncapsulatedProtocol());
    }

    @FXML private void handleLimpiarBuscador() { txtBuscar.clear(); }

    @FXML
    private void handleBackMenu() {
        SceneManager.switchView("/com/javafx/views/SelectProtocol.fxml");
    }

    @FXML
    private void handleShowInterfaceInfo() {
        String infoInterfaz = "Detectando interfaz...";

        if (!masterData.isEmpty()) {
            IPv6PacketModel primerPaquete = masterData.get(0);
            String macPosible = primerPaquete.getDestinationMac();
            if (macPosible.equalsIgnoreCase("ff:ff:ff:ff:ff:ff") || macPosible.toLowerCase().startsWith("33:33")) {
                macPosible = primerPaquete.getSourceMac();
            }

            infoInterfaz = "Dirección Física (MAC) activa: " + macPosible.toUpperCase()
                    + "\nTipo de Tráfico: Ethernet II (0x86DD)";
        } else {
            infoInterfaz = "Interfaz: Adaptador de Red Activo Nativo\n"
                    + "Nota: Inicia la captura y selecciona o procesa un paquete para visualizar los parámetros físicos de la tarjeta de red.";
        }

        String mensaje = "Estado: Escuchando direcciones unicast/multicast IPv6 globales y de enlace local.\n\n"
                + infoInterfaz;

        crearYMostrarDialogoOscuro("Info Tarjeta", "Modo IPv6 Activo", mensaje);
    }

    /* =========================================================================
       ACCIONES DE LOS BOTONES DINÁMICOS CON DATOS REALES DEL PAQUETE SELECTO
       ========================================================================= */

    @FXML
    private void showVersionDetail() {
        IPv6PacketModel sel = ipv6Table.getSelectionModel().getSelectedItem();
        if (sel != null) {
            crearYMostrarDialogoOscuro("Detalle de Campo IPv6", "Version", "Valor real en el paquete: " + sel.getVersion() + "\n\nIndica la versión del protocolo IP (Fijo 6).");
        } else {
            mostrarAlertaSinSeleccion();
        }
    }

    @FXML
    private void showHeaderLengthDetail() {
        IPv6PacketModel sel = ipv6Table.getSelectionModel().getSelectedItem();
        if (sel != null) {
            crearYMostrarDialogoOscuro("Detalle de Campo IPv6", "Traffic Class", "Valor real: 0x" + Integer.toHexString(sel.getTrafficClass()).toUpperCase() + " (" + sel.getTrafficClass() + ")\n\nEquivalente al TOS de IPv4. Maneja la prioridad del paquete (DSCP/ECN).");
        } else {
            mostrarAlertaSinSeleccion();
        }
    }

    @FXML
    private void showTotalLengthDetail() {
        IPv6PacketModel sel = ipv6Table.getSelectionModel().getSelectedItem();
        if (sel != null) {
            crearYMostrarDialogoOscuro("Detalle de Campo IPv6", "Flow Label", "Valor real: 0x" + Integer.toHexString(sel.getFlowLabel()).toUpperCase() + "\n\nMantiene la secuencia de paquetes de un flujo específico para evitar reordenamiento.");
        } else {
            mostrarAlertaSinSeleccion();
        }
    }

    @FXML
    private void showIdentificationDetail() {
        IPv6PacketModel sel = ipv6Table.getSelectionModel().getSelectedItem();
        if (sel != null) {
            crearYMostrarDialogoOscuro("Detalle de Campo IPv6", "Payload Length", "Valor real: " + sel.getPayloadLength() + " bytes\n\nTamaño útil de los datos transportados en bytes, excluyendo los 40 bytes de la cabecera fija.");
        } else {
            mostrarAlertaSinSeleccion();
        }
    }

    @FXML
    private void showFlagsDetail() {
        IPv6PacketModel sel = ipv6Table.getSelectionModel().getSelectedItem();
        if (sel != null) {
            crearYMostrarDialogoOscuro("Detalle de Campo IPv6", "Next Header", "Valor real: " + sel.getNextHeader() + " [" + sel.getEncapsulatedProtocol() + "]\n\nIdentifica el tipo de cabecera que sigue inmediatamente (TCP=6, UDP=17, ICMPv6=58).");
        } else {
            mostrarAlertaSinSeleccion();
        }
    }

    @FXML
    private void showFragmentOffsetDetail() {
        IPv6PacketModel sel = ipv6Table.getSelectionModel().getSelectedItem();
        if (sel != null) {
            crearYMostrarDialogoOscuro("Detalle de Campo IPv6", "Hop Limit", "Valor real: " + sel.getHopLimit() + " saltos restantes\n\nContador de saltos decrementado por cada router. Reemplaza al TTL de IPv4.");
        } else {
            mostrarAlertaSinSeleccion();
        }
    }

    @FXML
    private void showSourceIpDetail() {
        IPv6PacketModel sel = ipv6Table.getSelectionModel().getSelectedItem();
        if (sel != null) {
            crearYMostrarDialogoOscuro("Detalle de Campo IPv6", "Source IP Address", "Dirección Origen Completa:\n" + sel.getSourceIp());
        } else {
            mostrarAlertaSinSeleccion();
        }
    }

    @FXML
    private void showDestinationIpDetail() {
        IPv6PacketModel sel = ipv6Table.getSelectionModel().getSelectedItem();
        if (sel != null) {
            crearYMostrarDialogoOscuro("Detalle de Campo IPv6", "Destination IP Address", "Dirección Destino Completa:\n" + sel.getDestinationIp());
        } else {
            mostrarAlertaSinSeleccion();
        }
    }

    private void mostrarAlertaSinSeleccion() {
        crearYMostrarDialogoOscuro(
                "Atención",
                "Ningún paquete seleccionado",
                "Por favor, selecciona primero un paquete de la tabla superior para analizar sus campos binarios."
        );
    }

    private void mostrarAlertaCampo(String titulo, String contenido) {
        crearYMostrarDialogoOscuro("Detalle de Campo IPv6", titulo, contenido);
    }

    @FXML
    private void handleSaveSelectedPacket() {
        IPv6PacketModel selectedModel = ipv6Table.getSelectionModel().getSelectedItem();
        if (selectedModel == null) {
            crearYMostrarDialogoOscuro("Sin selección", "Falta Selección", "Selecciona un paquete IPv6 de la tabla primero.");
            return;
        }

        org.pcap4j.packet.Packet originalPacket = selectedModel.getOriginalPacket();
        if (originalPacket == null) return;

        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Guardar Evidencia PCAP IPv6");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Archivo PCAP (*.pcap)", "*.pcap"));
        fileChooser.setInitialFileName("ipv6_packet_" + selectedModel.getTimestamp().replace(":", "-") + ".pcap");

        java.io.File file = fileChooser.showSaveDialog(ipv6Table.getScene().getWindow());
        if (file != null) {
            org.pcap4j.core.PcapDumper dumper = null;
            org.pcap4j.core.PcapHandle deadHandle = null;
            try {
                org.pcap4j.packet.namednumber.DataLinkType dlt = org.pcap4j.packet.namednumber.DataLinkType.getInstance(1);
                deadHandle = org.pcap4j.core.Pcaps.openDead(dlt, 65536);
                dumper = deadHandle.dumpOpen(file.getAbsolutePath());

                dumper.dump(originalPacket, java.sql.Timestamp.from(java.time.Instant.now()));

                crearYMostrarDialogoOscuro("Éxito", "Exportación Exitosa", "Paquete IPv6 exportado con éxito.");
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (dumper != null) dumper.close();
                if (deadHandle != null) deadHandle.close();
            }
        }
    }

    /**
     * MÉTODO CENTRALIZADO DE SOPORTE: Genera y despliega un diálogo con look Cyberpunk/Terminal
     * de forma segura e independiente de los problemas de carga de archivos CSS externos.
     */
    private void crearYMostrarDialogoOscuro(String tituloVentana, String encabezado, String mensajeCuerpo) {
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle(tituloVentana);

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setHeaderText(encabezado);

        // Controlar el contenedor del texto para evitar cortes visuales
        Label contentLabel = new Label(mensajeCuerpo);
        contentLabel.setWrapText(true);
        contentLabel.setPrefWidth(450); // Proporción cuadrada perfecta uniforme

        dialogPane.setContent(contentLabel);
        dialogPane.getButtonTypes().add(ButtonType.OK);

        // Inyección de estilos inline modo oscuro hacker
        dialogPane.setStyle("-fx-background-color: #000000; -fx-border-color: #333333; -fx-border-width: 1px;");
        contentLabel.setStyle("-fx-text-fill: #00FF00 !important; -fx-font-family: 'Consolas'; -fx-font-size: 13px;");

        javafx.scene.Node headerPanel = dialogPane.lookup(".header-panel");
        if (headerPanel != null) {
            headerPanel.setStyle("-fx-background-color: #000000;");
        }

        for (javafx.scene.Node node : dialogPane.lookupAll(".label")) {
            if (node != contentLabel) {
                node.setStyle("-fx-text-fill: #00FF00; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold;");
            }
        }

        javafx.scene.Node buttonBar = dialogPane.lookup(".button-bar");
        if (buttonBar != null) {
            buttonBar.setStyle("-fx-background-color: #0a0a0a;");
        }

        // Darle un tamaño elegante y controlado al botón OK (Evita botones masivos)
        Button btnAceptar = (Button) dialogPane.lookupButton(ButtonType.OK);
        if (btnAceptar != null) {
            btnAceptar.setStyle(
                    "-fx-background-color: #222222; -fx-text-fill: #ffffff; -fx-border-color: #444444; " +
                            "-fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 95px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            );

            btnAceptar.setOnMouseEntered(e -> btnAceptar.setStyle(
                    "-fx-background-color: #005577; -fx-text-fill: #ffffff; -fx-border-color: #00fffa; " +
                            "-fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 95px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            ));
            btnAceptar.setOnMouseExited(e -> btnAceptar.setStyle(
                    "-fx-background-color: #222222; -fx-text-fill: #ffffff; -fx-border-color: #444444; " +
                            "-fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 95px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            ));
        }

        dialogPane.setMinHeight(Region.USE_PREF_SIZE);
        dialog.setResizable(true);
        dialog.showAndWait();
    }
}