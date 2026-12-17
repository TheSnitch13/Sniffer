package com.javafx.sniffersnitch.controllers;

import com.javafx.sniffersnitch.models.network.ArpPacketModel;
import com.javafx.sniffersnitch.models.network.NetworkPacket;
import com.javafx.sniffersnitch.services.CaptureService;
import com.javafx.sniffersnitch.utils.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ArpFilterController {

    @FXML private TableView<ArpPacketModel> arpTable;
    @FXML private TableColumn<ArpPacketModel, Integer> colIndex;
    @FXML private TableColumn<ArpPacketModel, String> colProtocol;
    @FXML private TableColumn<ArpPacketModel, String> colSource;
    @FXML private TableColumn<ArpPacketModel, String> colDestination;
    @FXML private TableColumn<ArpPacketModel, String> colInfo;

    @FXML private TextField txtBuscar;
    @FXML private TextArea hexArea;

    // Etiquetas de detalle inferior (Capa 2)
    @FXML private Label lblSourceMac, lblDestinationMac, lblEthertype, lblLength, lblTimestamp, lblProtocol;

    private ObservableList<ArpPacketModel> masterData = FXCollections.observableArrayList();
    private FilteredList<ArpPacketModel> filteredData;

    @FXML
    public void initialize() {
        // Autonumeración de índice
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

        // Configurar las propiedades de las columnas
        colProtocol.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : "ARP");
            }
        });
        colSource.setCellValueFactory(new PropertyValueFactory<>("sourceIp"));
        colDestination.setCellValueFactory(new PropertyValueFactory<>("destinationIp"));
        colInfo.setCellValueFactory(new PropertyValueFactory<>("informacionResumen"));

        // Cargar los paquetes ARP que se encuentren en el servicio
        for (NetworkPacket p : CaptureService.getPackets()) {
            if (p instanceof ArpPacketModel) {
                masterData.add((ArpPacketModel) p);
            }
        }

        filteredData = new FilteredList<>(masterData, p -> true);
        arpTable.setItems(filteredData);

        // Filtro de búsqueda dinámico
        txtBuscar.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(packet -> {
                if (newValue == null || newValue.isEmpty()) return true;
                String lowerCaseFilter = newValue.toLowerCase();

                if (packet.getSourceIp().toLowerCase().contains(lowerCaseFilter)) return true;
                if (packet.getDestinationIp().toLowerCase().contains(lowerCaseFilter)) return true;
                if (packet.getSenderHardwareAddress().toLowerCase().contains(lowerCaseFilter)) return true;
                if (packet.getInformacionResumen().toLowerCase().contains(lowerCaseFilter)) return true;
                return false;
            });
        });

        // Evento al seleccionar una fila de la tabla
        arpTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                mostrarDetallesPaquete(newSelection);
            }
        });
    }

    private void mostrarDetallesPaquete(ArpPacketModel packet) {
        hexArea.setText(packet.getHexDump());

        // Renderizar Capa 2
        lblSourceMac.setText(packet.getSourceMac());
        lblDestinationMac.setText(packet.getDestinationMac());
        lblEthertype.setText("0x0806 (ARP)");

        // Detalles globales inferiores
        lblLength.setText(packet.getLength() + " bytes");
        lblTimestamp.setText(packet.getTimestamp());
        lblProtocol.setText("ARP");
    }

    @FXML private void handleLimpiarBuscador() { txtBuscar.clear(); }

    @FXML private void handleBackMenu() {
        SceneManager.switchView("/com/javafx/views/SelectProtocol.fxml");
    }

    @FXML
    private void handleShowInterfaceInfo() {
        String infoInterfaz;
        if (!masterData.isEmpty()) {
            infoInterfaz = "Dirección Física (MAC) activa: " + masterData.get(0).getDestinationMac().toUpperCase()
                    + "\nTipo de Tráfico: Ethernet II (0x0806)";
        } else {
            infoInterfaz = "Interfaz: Adaptador LAN/Wi-Fi Activo\n"
                    + "Nota: Captura tráfico en tu red local para deducir dinámicamente los parámetros físicos.";
        }

        String mensaje = "Estado: Escuchando solicitudes y respuestas de resolución de direcciones.\n\n" + infoInterfaz;

        crearYMostrarDialogoOscuro("Info Tarjeta", "Modo ARP Activo", mensaje);
    }

    /* =========================================================================
       ACCIONES DE LOS BOTONES DINÁMICOS SUPERIORES (CABECERA ARP)
       ========================================================================= */

    @FXML
    private void showHardwareTypeDetail() {
        ArpPacketModel sel = arpTable.getSelectionModel().getSelectedItem();
        if (sel != null) {
            String tipo = (sel.getHardwareType() == 1) ? "Ethernet (1)" : String.valueOf(sel.getHardwareType());
            crearYMostrarDialogoOscuro("Detalle de Campo ARP", "Hardware Type", "Valor: " + tipo + "\n\nEspecifica el tipo de protocolo de red física utilizado.");
        } else { mostrarAlertaSinSeleccion(); }
    }

    @FXML
    private void showProtocolTypeDetail() {
        ArpPacketModel sel = arpTable.getSelectionModel().getSelectedItem();
        if (sel != null) {
            String proto = String.format("0x%04X", sel.getProtocolType());
            crearYMostrarDialogoOscuro("Detalle de Campo ARP", "Protocol Type", "Valor: " + proto + " (IPv4)\n\nIndica el protocolo de red superior que ARP mapea.");
        } else { mostrarAlertaSinSeleccion(); }
    }

    @FXML
    private void showHardwareLengthDetail() {
        ArpPacketModel sel = arpTable.getSelectionModel().getSelectedItem();
        if (sel != null) {
            crearYMostrarDialogoOscuro("Detalle de Campo ARP", "Hardware Length", "Valor: " + sel.getHardwareLength() + " bytes\n\nTamaño en bytes de la dirección física (6 bytes para direcciones MAC).");
        } else { mostrarAlertaSinSeleccion(); }
    }

    @FXML
    private void showProtocolLengthDetail() {
        ArpPacketModel sel = arpTable.getSelectionModel().getSelectedItem();
        if (sel != null) {
            crearYMostrarDialogoOscuro("Detalle de Campo ARP", "Protocol Length", "Valor: " + sel.getProtocolLength() + " bytes\n\nTamaño en bytes del protocolo lógico (4 bytes para direcciones IPv4).");
        } else { mostrarAlertaSinSeleccion(); }
    }

    @FXML
    private void showOperationDetail() {
        ArpPacketModel sel = arpTable.getSelectionModel().getSelectedItem();
        if (sel != null) {
            String op = (sel.getOperation() == 1) ? "1 (ARP Request / Solicitud)" : "2 (ARP Reply / Respuesta)";
            crearYMostrarDialogoOscuro("Detalle de Campo ARP", "Operation (Opcode)", "Valor: " + op + "\n\nDetermina si el paquete está preguntando por una dirección física o respondiendo a una petición.");
        } else { mostrarAlertaSinSeleccion(); }
    }

    @FXML
    private void showSenderHardwareDetail() {
        ArpPacketModel sel = arpTable.getSelectionModel().getSelectedItem();
        if (sel != null) {
            crearYMostrarDialogoOscuro("Detalle de Campo ARP", "Sender Hardware Address", "Dirección MAC del Emisor:\n" + sel.getSenderHardwareAddress());
        } else { mostrarAlertaSinSeleccion(); }
    }

    @FXML
    private void showSenderProtocolDetail() {
        ArpPacketModel sel = arpTable.getSelectionModel().getSelectedItem();
        if (sel != null) {
            crearYMostrarDialogoOscuro("Detalle de Campo ARP", "Sender Protocol Address", "Dirección IP del Emisor:\n" + sel.getSenderProtocolAddress());
        } else { mostrarAlertaSinSeleccion(); }
    }

    @FXML
    private void showTargetHardwareDetail() {
        ArpPacketModel sel = arpTable.getSelectionModel().getSelectedItem();
        if (sel != null) {
            crearYMostrarDialogoOscuro("Detalle de Campo ARP", "Target Hardware Address", "Dirección MAC Objetivo (Buscada):\n" + sel.getTargetHardwareAddress());
        } else { mostrarAlertaSinSeleccion(); }
    }

    @FXML
    private void showTargetProtocolDetail() {
        ArpPacketModel sel = arpTable.getSelectionModel().getSelectedItem();
        if (sel != null) {
            crearYMostrarDialogoOscuro("Detalle de Campo ARP", "Target Protocol Address", "Dirección IP Objetivo:\n" + sel.getTargetProtocolAddress());
        } else { mostrarAlertaSinSeleccion(); }
    }

    private void mostrarAlertaSinSeleccion() {
        crearYMostrarDialogoOscuro("Atención", "Sin selección", "Por favor, selecciona primero una fila de la tabla ARP.");
    }

    private void mostrarAlertaCampo(String titulo, String contenido) {
        crearYMostrarDialogoOscuro("Detalle de Campo ARP", titulo, contenido);
    }

    @FXML
    private void handleSaveSelectedPacket() {
        ArpPacketModel selectedModel = arpTable.getSelectionModel().getSelectedItem();
        if (selectedModel == null || selectedModel.getOriginalPacket() == null) {
            crearYMostrarDialogoOscuro("Sin selección", "Falta Selección", "Por favor, selecciona primero un paquete ARP de la tabla.");
            return;
        }

        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Guardar Evidencia PCAP ARP");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Archivo PCAP (*.pcap)", "*.pcap"));
        fileChooser.setInitialFileName("arp_packet_" + selectedModel.getTimestamp().replace(":", "-") + ".pcap");

        java.io.File file = fileChooser.showSaveDialog(arpTable.getScene().getWindow());
        if (file != null) {
            org.pcap4j.core.PcapDumper dumper = null;
            org.pcap4j.core.PcapHandle deadHandle = null;
            try {
                org.pcap4j.packet.namednumber.DataLinkType dlt = org.pcap4j.packet.namednumber.DataLinkType.getInstance(1);
                deadHandle = org.pcap4j.core.Pcaps.openDead(dlt, 65536);
                dumper = deadHandle.dumpOpen(file.getAbsolutePath());
                dumper.dump(selectedModel.getOriginalPacket(), java.sql.Timestamp.from(java.time.Instant.now()));

                crearYMostrarDialogoOscuro("Éxito", "Exportación Exitosa", "Paquete ARP exportado con éxito.");
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (dumper != null) dumper.close();
                if (deadHandle != null) deadHandle.close();
            }
        }
    }

    /**
     * MÉTODO CENTRALIZADO DE SOPORTE: Fuerza el renderizado Cyberpunk de los diálogos
     * mediante inyección segura de estilos directos sobre los nodos internos.
     */
    private void crearYMostrarDialogoOscuro(String tituloVentana, String encabezado, String mensajeCuerpo) {
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle(tituloVentana);

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setHeaderText(encabezado);

        // Controlar el Label para estructurar el salto de línea y evitar desborde
        Label contentLabel = new Label(mensajeCuerpo);
        contentLabel.setWrapText(true);
        contentLabel.setPrefWidth(450);

        dialogPane.setContent(contentLabel);
        dialogPane.getButtonTypes().add(ButtonType.OK);

        // Forzar look negro y bordes grises de consola hacker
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

        // Estilizar botón "Aceptar" para mantener dimensiones proporcionadas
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

        dialogPane.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        dialog.setResizable(true);
        dialog.showAndWait();
    }
}