package com.javafx.sniffersnitch.controllers;

import com.javafx.sniffersnitch.models.network.IPv4PacketModel;
import com.javafx.sniffersnitch.services.PacketFilter;

import com.javafx.sniffersnitch.utils.SceneManager;
import javafx.beans.property.SimpleStringProperty;

import javafx.fxml.FXML;

import javafx.scene.control.*;

import java.util.List;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class IPv4FilterController {

    @FXML
    private TableView<IPv4PacketModel> ipv4Table;

    @FXML
    private TableColumn<IPv4PacketModel, Number> colIndex;

    @FXML
    private TableColumn<IPv4PacketModel, String> colProtocol;

    @FXML
    private TableColumn<IPv4PacketModel, String> colSource;

    @FXML
    private TableColumn<IPv4PacketModel, String> colDestination;

    @FXML
    private TableColumn<IPv4PacketModel, String> colInfo;

    @FXML
    private Label lblSourceMac;

    @FXML
    private Label lblDestinationMac;

    @FXML
    private Label lblEthertype;

    @FXML
    private Label lblLength;

    @FXML
    private Label lblTimestamp;

    @FXML
    private Label lblProtocol;

    @FXML
    private Label lblFragmented;

    //regresar

    // --- NUEVOS ATRIBUTOS PARA LA VISTA TCP ---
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
    private TextArea hexArea;

    @FXML
    private TextField txtBuscar;

    // Nueva propiedad global para controlar el filtro dinámico
    private javafx.collections.transformation.FilteredList<IPv4PacketModel> listaFiltrada;



    @FXML
    public void initialize() {
        hexArea.setWrapText(true);

        configureTable();

        loadPackets();

        setupSelectionListener();
    }



    private void configureTable() {

        colIndex.setCellFactory(column -> new TableCell<>() {

            @Override
            protected void updateItem(Number item, boolean empty) {

                super.updateItem(item, empty);

                if (empty) {

                    setText(null);

                } else {

                    setText(String.valueOf(getIndex() + 1));
                }
            }
        });

        colProtocol.setCellValueFactory(data ->

                new SimpleStringProperty(
                        data.getValue()
                                .getEncapsulatedProtocol()
                )
        );



        colSource.setCellValueFactory(data ->

                new SimpleStringProperty(
                        data.getValue()
                                .getSourceIp()
                )
        );



        colDestination.setCellValueFactory(data ->

                new SimpleStringProperty(
                        data.getValue()
                                .getDestinationIp()
                )
        );



        colInfo.setCellValueFactory(data ->

                new SimpleStringProperty(

                        "TTL: "

                                + data.getValue().getTtl()

                                + " | Length: "

                                + data.getValue().getLength()
                )
        );
    }



    private void loadPackets() {
        // 1. Obtenemos la lista original de paquetes
        List<IPv4PacketModel> ipv4Packets = PacketFilter.getIPv4Packets();

        // 2. Convertimos la lista a una ObservableList nativa de JavaFX
        javafx.collections.ObservableList<IPv4PacketModel> masterData =
                javafx.collections.FXCollections.observableArrayList(ipv4Packets);

        // 3. Envolvemos los datos en una FilteredList (por defecto acepta todos los paquetes -> p -> true)
        listaFiltrada = new javafx.collections.transformation.FilteredList<>(masterData, p -> true);

        // 4. Escuchamos en tiempo real cada cambio de texto en el TextField de búsqueda
        txtBuscar.textProperty().addListener((observable, oldValue, newValue) -> {
            listaFiltrada.setPredicate(packet -> {
                // Si el buscador está vacío, mostramos todos los paquetes
                if (newValue == null || newValue.strip().isEmpty()) {
                    return true;
                }

                // Convertimos la búsqueda a minúsculas para ignorar mayúsculas/minúsculas
                String lowerCaseFilter = newValue.toLowerCase().trim();

                // Evaluamos si el paquete coincide con IP Origen, IP Destino, MAC Origen o Protocolo
                if (packet.getSourceIp() != null && packet.getSourceIp().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (packet.getDestinationIp() != null && packet.getDestinationIp().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (packet.getSourceMac() != null && packet.getSourceMac().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (packet.getEncapsulatedProtocol() != null && packet.getEncapsulatedProtocol().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }

                // Si no coincide con nada, se descarta de la vista de la tabla
                return false;
            });
        });

        // 5. Vinculamos la lista filtrada a la tabla en lugar de la lista cruda
        ipv4Table.setItems(listaFiltrada);
    }



    private void setupSelectionListener() {
        ipv4Table.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldSelection, selected) -> {
                    if (selected == null) {
                        return;
                    }

                    // Inyección de Capa 2 (Ethernet) con protección contra nulos
                    if (lblSourceMac != null) {
                        lblSourceMac.setText(selected.getSourceMac());
                    }
                    if (lblDestinationMac != null) {
                        lblDestinationMac.setText(selected.getDestinationMac());
                    }

                    // Inyección de Capa 3 y Detalles Generales con protección contra nulos
                    if (lblEthertype != null) {
                        lblEthertype.setText(selected.getEtherType());
                    }
                    if (lblLength != null) {
                        lblLength.setText(String.valueOf(selected.getLength()));
                    }
                    if (lblTimestamp != null) {
                        lblTimestamp.setText(selected.getTimestamp());
                    }
                    if (lblProtocol != null) {
                        lblProtocol.setText(selected.getEncapsulatedProtocol());
                    }

                    if (lblFragmented != null) {
                        lblFragmented.setText(selected.isFragmented() ? "Yes" : "No");
                    }

                    // === INTEGRACIÓN DE CAPA 4 (TCP) ===
                    // Extraemos el segmento TCP desde el paquete IPv4 seleccionado
                    com.javafx.sniffersnitch.models.transport.TcpSegmentModel tcp = selected.getTcpSegment();

                    if (tcp != null) {
                        // Si el paquete es TCP, inyectamos los datos del modelo de transporte
                        if (lblTcpSourcePort != null) lblTcpSourcePort.setText(String.valueOf(tcp.getSourcePort()));
                        if (lblTcpDestPort != null) lblTcpDestPort.setText(String.valueOf(tcp.getDestinationPort()));
                        if (lblTcpSequence != null) lblTcpSequence.setText(String.valueOf(tcp.getSequenceNumber()));
                        if (lblTcpAck != null) lblTcpAck.setText(String.valueOf(tcp.getAcknowledgmentNumber()));

                        // Nota: Como 'Flags' y 'Window' no están mapeados aún en tu modelo físico,
                        // los dejamos preparados para cuando extiendas tu TcpSegmentModel.
                        if (lblTcpFlags != null) lblTcpFlags.setText("0x00 (Ver Detalle)");
                        if (lblTcpWindow != null) lblTcpWindow.setText("Calculando...");
                    } else {
                        // Si el paquete NO es TCP (ej: es UDP o ICMP), reseteamos los labels limpiamente
                        if (lblTcpSourcePort != null) lblTcpSourcePort.setText("N/A");
                        if (lblTcpDestPort != null) lblTcpDestPort.setText("N/A");
                        if (lblTcpSequence != null) lblTcpSequence.setText("N/A");
                        if (lblTcpAck != null) lblTcpAck.setText("N/A");
                        if (lblTcpFlags != null) lblTcpFlags.setText("N/A");
                        if (lblTcpWindow != null) lblTcpWindow.setText("N/A");
                    }

                    // Formateamos los bytes crudos a la vista profesional si el hexArea está listo
                    if (hexArea != null) {
                        String professionalDump = com.javafx.sniffersnitch.utils.HexFormatUtil.convertToProfessionalDump(
                                selected.getHexDump()
                        );
                        hexArea.setText(professionalDump);
                    }
                });
    }
    private void openDetailWindow(
            String protocol,
            String fieldName,
            String fieldValue,
            String description
    ) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/javafx/views/Detail.fxml")
            );

            Parent root = loader.load();

            DetailController controller = loader.getController();

            controller.setDetailData(
                    protocol,
                    fieldName,
                    fieldValue,
                    description
            );

            Stage stage = new Stage();
            stage.setTitle("Field Detail");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show(); // 👈 NO showAndWait -> no bloquea IPv4

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void showVersionDetail() {
        IPv4PacketModel p = ipv4Table.getSelectionModel().getSelectedItem();
        if (p == null) return;

        String versionHex = String.format("0x%X", p.getVersion());

        openDetailWindow(
                "IPv4",
                "Version",
                versionHex,
                "Indica la versión del protocolo.\n" +
                        "0x4 se refiere a la versión IPv4."
        );
    }
    @FXML
    private void showHeaderLengthDetail() {
        IPv4PacketModel p = ipv4Table.getSelectionModel().getSelectedItem();
        if (p == null) return;

        int rawValue = p.getHeaderLength();
        int bytesValue = rawValue * 4;

        String fieldValue = String.format("0x%X (%d bytes)", rawValue, bytesValue);

        String description = String.format(
                "Longitud del Encabezado (HLEN):\n" +
                        "Especifica el tamaño del encabezado del paquete IPv4.\n\n" +
                        "El valor dentro del paquete representa la cantidad de bloques de 4 bytes " +
                        "que mide el encabezado. Por eso se realiza la siguiente operación:\n\n" +
                        "• Valor en el paquete: 0x%X (%d)\n" +
                        "• Cálculo real: %d bloques × 4 bytes = %d bytes totales.\n\n" +
                        "Nota: El tamaño mínimo para un encabezado válido es de 20 bytes (0x5) " +
                        "y el máximo es de 60 bytes (0xF) si incluye el campo de Opciones.",
                rawValue, rawValue, rawValue, bytesValue
        );

        openDetailWindow(
                "IPv4",
                "Longitud del encabezado (HLEN)",
                fieldValue,
                description
        );
    }
    @FXML
    private void showDsDetail() {
        IPv4PacketModel p = ipv4Table.getSelectionModel().getSelectedItem();
        if (p == null) return;

        int dsValue = p.getDifferentiatedServices();

        String fieldValue = String.format("0x%02X (%d)", dsValue, dsValue);

        String significadoEspecifico;
        switch (dsValue) {
            case 0x00:
                significadoEspecifico = "• Significado de tu valor: Best Effort (Esfuerzo Óptimo).\n" +
                        "Es el valor por defecto para el tráfico normal de internet (web, descargas, etc.). " +
                        "No tiene ninguna prioridad especial, se procesa en orden de llegada.";
                break;
            case 0xB8: // 184 en decimal
                significadoEspecifico = "• Significado de tu valor: Expedited Forwarding (EF - Envío Expedito).\n" +
                        "Este paquete pertenece a tráfico crítico en tiempo real, típicamente Voz sobre IP (VoIP) " +
                        "o llamadas de video. Tiene la máxima prioridad para evitar retrasos (lag).";
                break;
            case 0x48: // 72 en decimal
            case 0x50: // 80 en decimal
            case 0x58: // 88 en decimal
                significadoEspecifico = "• Significado de tu valor: Assured Forwarding (AF - Reenvío Asegurado).\n" +
                        "Tráfico multimedia o streaming de video. Se le asigna un ancho de banda asegurado " +
                        "pero con menor prioridad que la voz en tiempo real.";
                break;
            case 0xC0: // 192 en decimal
                significadoEspecifico = "• Significado de tu valor: CS6 (Network Control).\n" +
                        "Tráfico de control de protocolo de enrutamiento. Son paquetes internos que usan los routers " +
                        "para decirse entre sí cómo dirigir el tráfico de la red. Altísima prioridad.";
                break;
            default:
                if (dsValue > 0) {
                    significadoEspecifico = "• Significado de tu valor: Prioridad Personalizada / Desconocida.\n" +
                            "El paquete tiene configurada una prioridad personalizada por el administrador de la red local.";
                } else {
                    significadoEspecifico = "• Significado de tu valor: Tráfico rutinario estándar.";
                }
                break;
        }

        // Unimos todo en la descripción final
        String description = String.format(
                "Servicios Diferenciados / Tipo de Servicio (DS/ToS):\n" +
                        "Este campo de 8 bits se utiliza para la Calidad de Servicio (QoS) " +
                        "y la priorización de tráfico en la red.\n\n" +
                        "• Valor capturado: 0x%02X (%d)\n\n" +
                        "%s\n\n" +
                        "¿Cómo se compone técnicamente?\n" +
                        "1. DSCP (6 bits): Define la clase de prioridad del tráfico.\n" +
                        "2. ECN (2 bits): Permite a los routers notificar si hay congestión física en el cable.",
                dsValue, dsValue, significadoEspecifico
        );

        openDetailWindow(
                "IPv4",
                "Differentiated Services (DS)",
                fieldValue,
                description
        );
    }
    @FXML
    private void showTotalLengthDetail() {
        IPv4PacketModel p = ipv4Table.getSelectionModel().getSelectedItem();
        if (p == null) return;

        int totalLength = p.getLength();

        int headerLengthBytes = p.getHeaderLength() * 4;

        int payloadLength = totalLength - headerLengthBytes;

        String fieldValue = String.format("0x%04X (%d bytes)", totalLength, totalLength);

        String description = String.format(
                "Longitud Total (Total Length):\n" +
                        "Especifica el tamaño completo del paquete IPv4, midiendo tanto el " +
                        "encabezado como los datos encapsulados (payload) en bytes.\n\n" +
                        "• Valor capturado: 0x%04X (%d bytes)\n\n" +
                        "Estructura de este paquete:\n" +
                        "1. Tamaño del encabezado: %d bytes.\n" +
                        "2. Tamaño de los datos (Payload): %d bytes.\n\n" +
                        "Nota: Al tener 16 bits de espacio en la cabecera, el tamaño máximo " +
                        "teórico de un paquete IPv4 es de 65,535 bytes.",
                totalLength, totalLength, headerLengthBytes, payloadLength
        );

        openDetailWindow(
                "IPv4",
                "Total Length",
                fieldValue,
                description
        );
    }
    @FXML
    private void showIdentificationDetail() {
        IPv4PacketModel p = ipv4Table.getSelectionModel().getSelectedItem();
        if (p == null) return;

        int idValue = p.getIdentification();

        String fieldValue = String.format("0x%04X (%d)", idValue, idValue);

        String estadoFragmentacion = p.isFragmented()
                ? "¡Atención! Este paquete se encuentra actualmente fragmentado. " +
                "El sistema receptor usará este ID para agruparlo con sus otras partes."
                : "Este paquete viaja completo (no está fragmentado). " +
                "Su ID sirve como etiqueta de identificación única en la transmisión actual.";

        String description = String.format(
                "Identificación del Paquete (Identification):\n" +
                        "Un campo de 16 bits asignado por el emisor para identificar de forma única " +
                        "un paquete IP o los fragmentos de un paquete original.\n\n" +
                        "• Valor capturado: 0x%04X (%d)\n\n" +
                        "Contexto de tu paquete:\n" +
                        "%s\n\n" +
                        "¿Para qué sirve en la red?\n" +
                        "Si un router intermedio necesita fragmentar este paquete debido a las restricciones " +
                        "del tamaño físico del enlace (MTU), duplicará este ID en cada fragmento. Al llegar " +
                        "al destino, el equipo receptor sabrá que todos los trozos con el ID %d " +
                        "deben unirse para reconstruir el mensaje original.",
                idValue, idValue, estadoFragmentacion, idValue
        );

        openDetailWindow(
                "IPv4",
                "Identification",
                fieldValue,
                description
        );
    }
    @FXML
    private void showFlagsDetail() {
        IPv4PacketModel p = ipv4Table.getSelectionModel().getSelectedItem();
        if (p == null) return;

        int flagsValue = p.getFlags();

        String binaryFlags = String.format("%3s", Integer.toBinaryString(flagsValue)).replace(' ', '0');
        String fieldValue = String.format("0x%X (%s)", flagsValue, binaryFlags);

        boolean df = (flagsValue & 2) != 0;
        boolean mf = (flagsValue & 1) != 0;

        String dfString = df ? "1 (Activo - No Fragmentar)" : "0 (Inactivo - Se puede fragmentar)";
        String mfString = mf ? "1 (Activo - Quedan más fragmentos por llegar)" : "0 (Inactivo - Último o único fragmento)";

        String description = String.format(
                "Banderas de Fragmentación (Flags):\n" +
                        "Un campo de 3 bits utilizado para controlar si el paquete puede ser " +
                        "dividido en bloques más pequeños por los routers.\n\n" +
                        "• Valor capturado: 0x%X (Binario: %s)\n\n" +
                        "Análisis de los bits:\n" +
                        " Bit Reservado: 0\n" +
                        " Bit DF (Don't Fragment): %s\n" +
                        " Bit MF (More Fragments): %s\n\n" +
                        "¿Qué significa este estado actual?\n" +
                        "%s",
                flagsValue, binaryFlags, dfString, mfString,
                generarExplicacionFlags(df, mf)
        );

        openDetailWindow(
                "IPv4",
                "Flags",
                fieldValue,
                description
        );
    }

    // Método auxiliar de FlagsDetails
    private String generarExplicacionFlags(boolean df, boolean mf) {
        if (df && !mf) {
            return "El emisor marcó 'Don't Fragment'. Si este paquete se encuentra con un " +
                    "enlace de red demasiado pequeño, el router lo destruirá y enviará un error ICMP de vuelta.";
        } else if (!df && mf) {
            return "El paquete ha sido fragmentado en el camino. Este pedazo NO es el último, " +
                    "por lo que el receptor debe esperar a que lleguen los demás fragmentos con el mismo ID.";
        } else if (!df && !mf) {
            return "Estado estándar. El paquete tiene permiso de fragmentarse si es necesario, " +
                    "y actualmente viaja completo en una sola pieza (es el único o el último fragmento).";
        }
        return "Configuración de banderas inusual o personalizada.";
    }
    @FXML
    private void showFragmentOffsetDetail() {
        IPv4PacketModel p = ipv4Table.getSelectionModel().getSelectedItem();
        if (p == null) return;

        int rawOffset = p.getFragmentOffset();

        int bytesOffset = rawOffset * 8;

        String fieldValue = String.format("0x%04X (Byte %d)", rawOffset, bytesOffset);

        String contextoPaquete = rawOffset == 0
                ? "Este fragmento tiene un desplazamiento de 0, lo que significa que es el primer " +
                "fragmento del paquete original (o que el paquete nunca se fragmentó)."
                : String.format("Este fragmento empieza exactamente en el byte %d de los datos " +
                "del paquete original reconstruido.", bytesOffset);

        String description = String.format(
                "Desplazamiento de Fragmentación (Fragment Offset):\n" +
                        "Un campo de 13 bits que indica la posición exacta de este fragmento " +
                        "con respecto al inicio del paquete original antes de ser dividido.\n\n" +
                        "• Valor en el paquete: 0x%04X (%d)\n" +
                        "• Posición real: %d bloques × 8 bytes = Byte %d.\n\n" +
                        "Contexto actual:\n" +
                        "%s\n\n" +
                        "¿Por qué se multiplica por 8?\n" +
                        "Debido al espacio limitado en el encabezado, el protocolo no puede contar los bytes " +
                        "uno por uno. En su lugar, cuenta en grupos de 8 bytes. Al llegar al destino, " +
                        "el receptor multiplica este valor por 8 para saber exactamente dónde encajar " +
                        "esta pieza del rompecabezas de datos.",
                rawOffset, rawOffset, rawOffset, bytesOffset, contextoPaquete
        );

        openDetailWindow(
                "IPv4",
                "Fragment Offset",
                fieldValue,
                description
        );
    }
    @FXML
    private void showTtlDetail() {
        IPv4PacketModel p = ipv4Table.getSelectionModel().getSelectedItem();
        if (p == null) return;

        int ttlValue = p.getTtl();

        String fieldValue = String.format("%d (0x%02X)", ttlValue, ttlValue);

        String analisisSO;
        int saltosRealizados;

        if (ttlValue <= 64) {
            saltosRealizados = 64 - ttlValue;
            analisisSO = String.format("• Probable origen: Linux, Android o macOS (TTL base típico: 64).\n" +
                    "• Estimación: El paquete ha cruzado aproximadamente %d router(s) hasta llegar aquí.", saltosRealizados);
        } else if (ttlValue <= 128) {
            saltosRealizados = 128 - ttlValue;
            analisisSO = String.format("• Probable origen: Microsoft Windows (TTL base típico: 128).\n" +
                    "• Estimación: El paquete ha cruzado aproximadamente %d router(s) hasta llegar aquí.", saltosRealizados);
        } else {
            saltosRealizados = 255 - ttlValue;
            analisisSO = String.format("• Probable origen: Equipos de red/Cisco o sistemas operativos antiguos (TTL base típico: 255).\n" +
                    "• Estimación: El paquete ha cruzado aproximadamente %d router(s) hasta llegar aquí.", saltosRealizados);
        }

        String description = String.format(
                "Tiempo de Vida (Time To Live - TTL):\n" +
                        "Un campo de 8 bits diseñado para evitar que los paquetes se queden atrapados " +
                        "dando vueltas infinitamente en bucles de enrutamiento dentro de la red.\n\n" +
                        "• Valor capturado: %d (0x%02X)\n\n" +
                        "Análisis inteligente del paquete:\n" +
                        "%s\n\n" +
                        "¿Cómo funciona?\n" +
                        "Cada router que procesa y reenvía este paquete decrementa el valor de este campo en 1. " +
                        "Si el TTL llega a 0 en el camino, el router descarta el paquete de inmediato y " +
                        "normalmente envía una notificación ICMP 'Time Exceeded' al remitente.",
                ttlValue, ttlValue, analisisSO
        );

        openDetailWindow(
                p.getEncapsulatedProtocol(),
                "Time To Live (TTL)",
                fieldValue,
                description
        );
    }

    // 1. Modifica el condicional de handleProtocolClick() para que quede así:
    @FXML
    private void handleProtocolClick() {
        IPv4PacketModel selectedPacket = ipv4Table.getSelectionModel().getSelectedItem();
        if (selectedPacket == null) {
            mostrarAlerta("Sin selección", "Por favor, selecciona un paquete de la tabla primero.");
            return;
        }

        String proto = selectedPacket.getEncapsulatedProtocol();

        if ("TCP".equalsIgnoreCase(proto)) {
            com.javafx.sniffersnitch.models.transport.TcpSegmentModel tcpSegment = selectedPacket.getTcpSegment();
            if (tcpSegment != null) openTcpDetailWindow(tcpSegment);
            else mostrarAlerta("Error", "No se pudo parsear TCP.");
        }
        else if ("UDP".equalsIgnoreCase(proto)) {
            com.javafx.sniffersnitch.models.transport.UdpSegmentModel udpSegment = selectedPacket.getUdpSegment();
            if (udpSegment != null) openUdpDetailWindow(udpSegment);
            else mostrarAlerta("Error", "No se pudo parsear UDP.");
        }
        // === NUEVA INCLUSIÓN COMPATIBLE CON ICMP ===
        else if ("ICMP".equalsIgnoreCase(proto)) {
            com.javafx.sniffersnitch.models.transport.IcmpSegmentModel icmpSegment = selectedPacket.getIcmpSegment();
            if (icmpSegment != null) {
                openIcmpDetailWindow(icmpSegment);
            } else {
                mostrarAlerta("Error de segmento", "La cabecera ICMP no se pudo parsear.");
            }
        }
        else {
            mostrarAlerta("Protocolo no compatible", "Vista estructurada no disponible para: " + proto);
        }
    }

    // 2. Agrega este nuevo método abajo para instanciar la escena
    private void openIcmpDetailWindow(com.javafx.sniffersnitch.models.transport.IcmpSegmentModel icmpData) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/javafx/views/IcmpIpv4.fxml"));
            Parent root = loader.load();

            IcmpDetailController controller = loader.getController();
            controller.initData(icmpData);

            Stage stage = new Stage();
            stage.setTitle("Análisis de Control ICMP");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error de carga", "No se pudo cargar el archivo IcmpIpv4.fxml");
        }
    }

    // NUEVO MÉTODO DE CONTROL: Despliega la interfaz FXML de UDP que me diste
    private void openUdpDetailWindow(com.javafx.sniffersnitch.models.transport.UdpSegmentModel udpData) {
        try {
            // Buscamos el archivo que modificamos hace un momento en tus recursos
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/javafx/views/UDPIpv4.fxml")
            );

            Parent root = loader.load();

            // Vinculamos su controlador nativo pasándole el modelo
            UdpDetailController controller = loader.getController();
            controller.initData(udpData);

            Stage stage = new Stage();
            stage.setTitle("Análisis de Datagrama UDP");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error de carga", "No se pudo cargar el archivo de interfaz UDPIpv4.fxml");
        }
    }

    private void openTcpDetailWindow(com.javafx.sniffersnitch.models.transport.TcpSegmentModel tcpData) {
        try {
            // Asegúrate de que la ruta a tu archivo FXML de TCP sea la correcta en tus recursos
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/javafx/views/TCPIpv4.fxml")
            );

            Parent root = loader.load();

            // Recuperamos el controlador de TCP y le pasamos el objeto con los datos
            TcpDetailController controller = loader.getController();
            controller.initData(tcpData);

            // Creamos y mostramos la escena de forma independiente (no bloqueante)
            Stage stage = new Stage();
            stage.setTitle("Análisis de Segmento TCP");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error de carga", "No se pudo cargar el archivo de interfaz TcpDetail.fxml");
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        // 1. Usamos Dialog en lugar de Alert para poder forzar el fondo negro sin bloqueos
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle(titulo);

        javafx.scene.control.DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setHeaderText(titulo);

        // 2. Envolver el mensaje para evitar que el texto se trunque
        javafx.scene.control.Label contentLabel = new javafx.scene.control.Label(mensaje);
        contentLabel.setWrapText(true);
        contentLabel.setPrefWidth(420); // Ancho ideal para cuadros de alerta

        dialogPane.setContent(contentLabel);
        dialogPane.getButtonTypes().add(javafx.scene.control.ButtonType.OK);

        // =========================================================================
        // INYECCIÓN CYBERPUNK POR CÓDIGO (Look oscuro garantizado)
        // =========================================================================

        // Panel base: Fondo negro y borde gris
        dialogPane.setStyle("-fx-background-color: #000000; -fx-border-color: #333333; -fx-border-width: 1px;");

        // Texto informativo: Verde neón terminal
        contentLabel.setStyle("-fx-text-fill: #00FF00 !important; -fx-font-family: 'Consolas'; -fx-font-size: 13px;");

        // Quitar el color gris nativo al panel superior del Header
        javafx.scene.Node headerPanel = dialogPane.lookup(".header-panel");
        if (headerPanel != null) {
            headerPanel.setStyle("-fx-background-color: #000000;");
        }

        // Forzar el título del header a verde brillante
        for (javafx.scene.Node node : dialogPane.lookupAll(".label")) {
            if (node != contentLabel) {
                node.setStyle("-fx-text-fill: #00FF00; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold;");
            }
        }

        // Cambiar a negro el fondo de la barra de botones inferior
        javafx.scene.Node buttonBar = dialogPane.lookup(".button-bar");
        if (buttonBar != null) {
            buttonBar.setStyle("-fx-background-color: #0a0a0a;");
        }

        // 3. CONTROLAR TAMAÑO Y COLOR DEL BOTÓN "OK"
        javafx.scene.control.Button btnAceptar = (javafx.scene.control.Button) dialogPane.lookupButton(javafx.scene.control.ButtonType.OK);
        if (btnAceptar != null) {
            btnAceptar.setStyle(
                    "-fx-background-color: #222222; -fx-text-fill: #ffffff; -fx-border-color: #444444; " +
                            "-fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 95px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            );

            // Animación hover del botón (Se ilumina en azul al pasar el mouse)
            btnAceptar.setOnMouseEntered(e -> btnAceptar.setStyle(
                    "-fx-background-color: #005577; -fx-text-fill: #ffffff; -fx-border-color: #00fffa; " +
                            "-fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 95px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            ));
            btnAceptar.setOnMouseExited(e -> btnAceptar.setStyle(
                    "-fx-background-color: #222222; -fx-text-fill: #ffffff; -fx-border-color: #444444; " +
                            "-fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 95px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            ));
        }

        // Ajustar dimensiones globales automáticas
        dialogPane.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        dialog.setResizable(true);

        // Lanzar
        dialog.showAndWait();
    }

    @FXML
    private void showChecksumDetail() {
        IPv4PacketModel p = ipv4Table.getSelectionModel().getSelectedItem();
        if (p == null) return;

        String checksumValue = p.getChecksum();

        if (checksumValue == null || checksumValue.strip().isEmpty()) {
            checksumValue = "0x0000";
        }

        String description = String.format(
                "Suma de Verificación del Encabezado (Header Checksum):\n" +
                        "Un valor de 16 bits utilizado exclusivamente para la detección de errores " +
                        "en los campos del encabezado IPv4.\n\n" +
                        "• Valor en el paquete: %s\n\n" +
                        "¿Cómo funciona este control?\n" +
                        "1. El emisor calcula el valor matemático de todo el encabezado y guarda el resultado aquí.\n" +
                        "2. Cada router que recibe el paquete realiza el mismo cálculo físico matemático.\n" +
                        "3. Si el resultado del router no coincide con el valor guardado (%s), el paquete " +
                        "se descarta inmediatamente de forma silenciosa porque se considera corrupto.\n\n" +
                        "Nota importante:\n" +
                        "Como el campo 'Time To Live' (TTL) disminuye en 1 con cada salto, el encabezado cambia " +
                        "constantemente. Por lo tanto, ¡cada router de la ruta está obligado a recalcular este " +
                        "checksum antes de reenviar el paquete!",
                checksumValue, checksumValue
        );

        openDetailWindow(
                "IPv4",
                "Header Checksum",
                checksumValue,
                description
        );
    }
    @FXML
    private void showSourceIpDetail() {
        IPv4PacketModel p = ipv4Table.getSelectionModel().getSelectedItem();
        if (p == null) return;

        String ip = p.getSourceIp();

        String hexIp = convertIpToHex(ip);
        String fieldValue = String.format("%s (%s)", ip, hexIp);

        String tipoRango = evaluarRangoIp(ip);

        String description = String.format(
                "Dirección IP de Origen (Source IP):\n" +
                        "Un campo de 32 bits (4 bytes) que identifica al dispositivo emisor original del paquete.\n\n" +
                        "• IP Capturada: %s\n" +
                        "• En bytes (Hex): %s\n\n" +
                        "Análisis del direccionamiento:\n" +
                        "%s\n\n" +
                        "¿Cómo se lee en el volcado Hex?\n" +
                        "En el visor hexadecimal inferior, verás estos 4 bytes seguidos. Cada bloque " +
                        "de la IP equivale a un par de caracteres hexadecimales.",
                ip, hexIp, tipoRango
        );

        openDetailWindow(
                p.getEncapsulatedProtocol(),
                "Source IP",
                fieldValue,
                description
        );
    }

    @FXML
    private void showDestinationIpDetail() {
        IPv4PacketModel p = ipv4Table.getSelectionModel().getSelectedItem();
        if (p == null) return;

        String ip = p.getDestinationIp();

        String hexIp = convertIpToHex(ip);
        String fieldValue = String.format("%s (%s)", ip, hexIp);

        String tipoRango = evaluarRangoIp(ip);

        String description = String.format(
                "Dirección IP de Destino (Destination IP):\n" +
                        "Un campo de 32 bits (4 bytes) que identifica al dispositivo receptor final del paquete.\n\n" +
                        "• IP Capturada: %s\n" +
                        "• En bytes (Hex): %s\n\n" +
                        "Análisis del direccionamiento:\n" +
                        "%s\n\n" +
                        "¿Por qué es crítica en el enrutamiento?\n" +
                        "Los routers intermedios de Internet abren el paquete y leen EXCLUSIVAMENTE este campo " +
                        "para decidir, consultando sus tablas de enrutamiento, por cuál interfaz física deben " +
                        "despachar el paquete para que llegue a su destino.",
                ip, hexIp, tipoRango
        );

        openDetailWindow(
                p.getEncapsulatedProtocol(),
                "Destination IP",
                fieldValue,
                description
        );
    }

    //Metodos auxiliares para IP
    private String convertIpToHex(String ip) {
        try {
            String[] parts = ip.split("\\.");
            if (parts.length != 4) return "0x00000000";
            return String.format("0x%02X%02X%02X%02X",
                    Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2]),
                    Integer.parseInt(parts[3])
            );
        } catch (Exception e) {
            return "0x00000000";
        }
    }

    private String evaluarRangoIp(String ip) {
        if (ip == null || ip.isEmpty()) return "• Rango: Desconocido.";

        // Caso especial: Loopback
        if (ip.startsWith("127.")) {
            return "• Rango: Dirección de Loopback (Localhost).\n" +
                    "• Detalle: Tráfico interno del propio equipo, nunca sale a la red física.";
        }

        // Caso especial: Broadcast total
        if (ip.equals("255.255.255.255")) {
            return "• Rango: Transmisión por Difusión (Broadcast General).\n" +
                    "• Detalle: El paquete va dirigido a ABSOLUTAMENTE TODOS los equipos de la red local.";
        }

        try {
            String[] parts = ip.split("\\.");
            int p1 = Integer.parseInt(parts[0]);
            int p2 = Integer.parseInt(parts[1]);

            // Rangos Privados RFC 1918
            if (p1 == 10) {
                return "• Rango: Dirección Privada (Clase A).\n" +
                        "• Detalle: Utilizada en redes empresariales o domésticas locales. No es enrutable en Internet.";
            }
            if (p1 == 172 && (p2 >= 16 && p2 <= 31)) {
                return "• Rango: Dirección Privada (Clase B).\n" +
                        "• Detalle: Espacio local privado común en corporativos o entornos virtuales.";
            }
            if (p1 == 192 && p2 == 168) {
                return "• Rango: Dirección Privada (Clase C).\n" +
                        "• Detalle: Típica red doméstica local (como la de tu módem de casa). No accesible directamente desde fuera.";
            }

            // Multicast (Clase D)
            if (p1 >= 224 && p1 <= 239) {
                return "• Rango: Dirección de Multidifusión (Multicast - Clase D).\n" +
                        "• Detalle: Diseñada para transmitir datos a un grupo específico de suscripción (ej. streaming de video local o protocolos de enrutamiento).";
            }

            return "• Rango: Dirección Pública de Internet.\n" +
                    "• Detalle: Enrutable globalmente a través de la infraestructura mundial de Internet.";
        } catch (Exception e) {
            return "• Rango: Formato de dirección estándar.";
        }
    }
    @FXML
    private void showOptionsDetail() {
        IPv4PacketModel p = ipv4Table.getSelectionModel().getSelectedItem();
        if (p == null) return;

        String options = p.getOptionsAndPadding();
        boolean tieneOpciones = (options != null && !options.strip().isEmpty());

        if (!tieneOpciones) {
            options = "Ninguna (0x00)";
        }

        String analisisOpciones = tieneOpciones
                ? "• Estado actual: El paquete CONTIENE parámetros adicionales en su encabezado.\n" +
                "El receptor deberá procesar estas instrucciones antes de pasar los datos a la capa superior."
                : "• Estado actual: Sin opciones adicionales (Configuración estándar de Internet).\n" +
                "El encabezado mide exactamente los 20 bytes mínimos obligatorios.";

        String description = String.format(
                "Opciones y Relleno (Options & Padding):\n" +
                        "Un campo de longitud variable (de 0 a 40 bytes) utilizado para pruebas de diagnóstico, " +
                        "seguridad especial o control de ruta específico.\n\n" +
                        "• Valor capturado: %s\n\n" +
                        "Análisis del paquete:\n" +
                        "%s\n\n" +
                        "¿Para qué sirve el Relleno (Padding)?\n" +
                        "El protocolo IPv4 exige de forma estricta que el tamaño de su encabezado sea siempre un " +
                        "múltiplo exacto de 4 bytes. Si las opciones añadidas miden, por ejemplo, 3 bytes, " +
                        "el emisor se ve obligado a meter 1 byte de ceros puros al final (Relleno) " +
                        "para que los bloques cierren de forma matemáticamente perfecta.",
                options, analisisOpciones
        );

        openDetailWindow(
                "IPv4",
                "Opciones y Relleno",
                options,
                "Opciones: Campos opcionales utilizados para pruebas, enrutamiento o seguridad."
        );
    }
    @FXML
    private void handleBackMenu() {

        SceneManager.switchView(
                "/com/javafx/views/SelectProtocol.fxml"
        );
    }

    @FXML
    private void handleLimpiarBuscador() {
        if (txtBuscar != null) {
            txtBuscar.clear(); // Esto borra el texto y restaura automáticamente toda la tabla
        }
    }

    @FXML
    private void handleShowInterfaceInfo() {
        StringBuilder sb = new StringBuilder();

        try {
            java.util.Enumeration<java.net.NetworkInterface> interfaces = java.net.NetworkInterface.getNetworkInterfaces();
            boolean encontroActiva = false;

            sb.append("--- Monitoreo de Interfaces de Red ---\n\n");

            while (interfaces.hasMoreElements()) {
                java.net.NetworkInterface ni = interfaces.nextElement();

                // Saltamos interfaces inactivas o de loopback
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
                if (ni.getInterfaceAddresses().isEmpty()) continue;

                encontroActiva = true;
                sb.append("• Interfaz: ").append(ni.getDisplayName()).append(" (").append(ni.getName()).append(")\n");

                // Dirección MAC
                byte[] mac = ni.getHardwareAddress();
                if (mac != null) {
                    StringBuilder macSb = new StringBuilder();
                    for (int i = 0; i < mac.length; i++) {
                        macSb.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? ":" : ""));
                    }
                    sb.append("  ↳ MAC Address: ").append(macSb.toString()).append("\n");
                }

                // Datos de Direccionamiento IP y Red
                for (java.net.InterfaceAddress addr : ni.getInterfaceAddresses()) {
                    java.net.InetAddress ip = addr.getAddress();

                    if (ip instanceof java.net.Inet4Address) {
                        short prefixLength = addr.getNetworkPrefixLength();
                        String ipLocal = ip.getHostAddress();

                        sb.append("  ↳ IP Asignada: ").append(ipLocal).append("\n");
                        sb.append("  ↳ Máscara: /").append(prefixLength).append("\n");

                        // --- NUEVA MÁGICA: CALCULAR LA RED ESCUCHADA ---
                        try {
                            String direccionRed = calcularDireccionRed(ipLocal, prefixLength);
                            sb.append("  ↳ ESCUCHANDO EN LA RED: ").append(direccionRed).append("/").append(prefixLength).append("\n");
                        } catch (Exception e) {
                            sb.append("  ↳ Red Escuchada: No se pudo calcular\n");
                        }
                    }
                }
                sb.append("\n");
            }

            if (!encontroActiva) {
                sb.append("No se detectaron interfaces físicas activas en este momento.");
            }

        } catch (Exception e) {
            sb.append("Error al escanear el hardware de red: ").append(e.getMessage());
        }

        // 1. Instanciar la alerta original
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Estadísticas de Red");
        alert.setHeaderText("Segmento de Red Bajo Escucha");

        // 2. MEJORA CRÍTICA: Envolver el texto en un Label con wrap explícito para evitar recortes de texto
        javafx.scene.control.Label contentLabel = new javafx.scene.control.Label(sb.toString());
        contentLabel.setWrapText(true);
        contentLabel.setStyle("-fx-text-fill: white; -fx-font-family: 'Consolas'; -fx-font-size: 13px;");
        alert.getDialogPane().setContent(contentLabel);

        alert.getDialogPane().setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        alert.setResizable(true);

        // 3. LA MAGIA: Obtener el panel del diálogo e inyectarle tu CSS corporativo
        try {
            javafx.scene.control.DialogPane dialogPane = alert.getDialogPane();
            dialogPane.getStylesheets().add(getClass().getResource("/com/javafx/css/Alerts.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("No se pudo cargar el archivo CSS en la alerta, verificando ruta...");
        }

        alert.showAndWait();
    }

    /**
     * Método matemático auxiliar para obtener la Dirección de Red (Network ID)
     * mediante operaciones de bits entre la IP y la Máscara.
     */
    private String calcularDireccionRed(String ipStr, short prefijo) throws Exception {
        String[] octetos = ipStr.split("\\.");
        int ipRaw = 0;

        // Convertimos la IP en un entero de 32 bits
        for (int i = 0; i < 4; i++) {
            ipRaw |= (Integer.parseInt(octetos[i]) << (24 - (i * 8)));
        }

        // Creamos la máscara de bits según el prefijo (ej: /24 -> 11111111 11111111 11111111 00000000)
        int mascaraRaw = (prefijo == 0) ? 0 : 0xFFFFFFFF << (32 - prefijo);

        // Operación lógica AND para obtener el identificador de red puro
        int redRaw = ipRaw & mascaraRaw;

        // Reconstruimos el formato de cuatro octetos separados por puntos
        return String.format("%d.%d.%d.%d",
                (redRaw >>> 24) & 0xFF,
                (redRaw >>> 16) & 0xFF,
                (redRaw >>> 8) & 0xFF,
                redRaw & 0xFF
        );
    }

    @FXML
    private void handleSaveSelectedPacket() {
        // 1. Obtener la fila seleccionada de la tabla
        IPv4PacketModel selectedModel = ipv4Table.getSelectionModel().getSelectedItem();

        if (selectedModel == null) {
            // =========================================================================
            // ALERTA OSCURA DE ADVERTENCIA (SIN SELECCIÓN)
            // =========================================================================
            javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialogError = new javafx.scene.control.Dialog<>();
            dialogError.setTitle("Sin selección");

            javafx.scene.control.DialogPane dpError = dialogError.getDialogPane();
            dpError.setHeaderText("Falta Selección de Paquete");

            javafx.scene.control.Label lblError = new javafx.scene.control.Label(
                    "Por favor, selecciona un paquete de la tabla antes de guardar la evidencia forense."
            );
            lblError.setWrapText(true);
            lblError.setPrefWidth(400);

            dpError.setContent(lblError);
            dpError.getButtonTypes().add(javafx.scene.control.ButtonType.OK);

            // Estilos inline de emergencia (look oscuro + verde terminal)
            aplicarEstiloOscuroDialogo(dpError, lblError);

            // CORRECCIÓN: Aplicar el minHeight al dialog pane, no al dialog base
            dpError.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
            dialogError.setResizable(true);
            dialogError.showAndWait();
            return;
        }

        // 2. Extraer el paquete de Pcap4J que inyectamos en el Paso 1 y Paso 2
        org.pcap4j.packet.Packet originalPacket = selectedModel.getOriginalPacket();

        if (originalPacket == null) {
            System.err.println("Error: El paquete seleccionado no contiene el objeto Packet original.");
            return;
        }

        // 3. Crear el explorador para guardar el archivo con formato .pcap
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Guardar Evidencia PCAP");
        fileChooser.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("Archivo PCAP (*.pcap)", "*.pcap")
        );
        // Le asignamos un nombre automático limpio basado en la hora del paquete
        String timestampLimpio = selectedModel.getTimestamp().replace(":", "-").replace(".", "-");
        fileChooser.setInitialFileName("packet_" + timestampLimpio + ".pcap");

        javafx.stage.Stage stage = (javafx.stage.Stage) ipv4Table.getScene().getWindow();
        java.io.File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            org.pcap4j.core.PcapDumper dumper = null;
            org.pcap4j.core.PcapHandle deadHandle = null;
            try {
                // Instanciamos el DataLinkType correcto para Ethernet (Capa 2) usando el ID 1 nativo
                org.pcap4j.packet.namednumber.DataLinkType dlt = org.pcap4j.packet.namednumber.DataLinkType.getInstance(1);

                // Abrimos el manejador offline y el dumper apuntando al archivo seleccionado
                deadHandle = org.pcap4j.core.Pcaps.openDead(dlt, 65536);
                dumper = deadHandle.dumpOpen(file.getAbsolutePath());

                // Convertimos la hora actual al Timestamp clásico compatible con PcapDumper
                java.sql.Timestamp timestampPcap = java.sql.Timestamp.from(java.time.Instant.now());

                // Escribimos el paquete físico directamente al disco duro
                dumper.dump(originalPacket, timestampPcap);

                // =========================================================================
                // ALERTA OSCURA DE ÉXITO (EXPORTACIÓN COMPLETADA)
                // =========================================================================
                javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialogExito = new javafx.scene.control.Dialog<>();
                dialogExito.setTitle("Éxito");

                javafx.scene.control.DialogPane dpExito = dialogExito.getDialogPane();
                dpExito.setHeaderText("Exportación Exitosa");

                javafx.scene.control.Label lblExito = new javafx.scene.control.Label(
                        "El paquete se ha exportado correctamente en formato PCAP al almacenamiento local."
                );
                lblExito.setWrapText(true);
                lblExito.setPrefWidth(400);

                dpExito.setContent(lblExito);
                dpExito.getButtonTypes().add(javafx.scene.control.ButtonType.OK);

                // Estilos inline de emergencia (look oscuro + verde terminal)
                aplicarEstiloOscuroDialogo(dpExito, lblExito);

                // CORRECCIÓN: Aplicar el minHeight al dialog pane correspondiente
                dpExito.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
                dialogExito.setResizable(true);
                dialogExito.showAndWait();

            } catch (Exception e) {
                e.printStackTrace();
                System.err.println("Ocurrió un problema al escribir el archivo PCAP: " + e.getMessage());
            } finally {
                // Cerramos de forma segura los hilos de escritura de archivos para evitar bloqueos
                if (dumper != null) dumper.close();
                if (deadHandle != null) deadHandle.close();
            }
        }
    }

    /**
     * Método de soporte privado para inyectar de forma homogénea el look Cyberpunk a los DialogPanes
     */
    private void aplicarEstiloOscuroDialogo(javafx.scene.control.DialogPane dialogPane, javafx.scene.control.Label contentLabel) {
        // 1. Panel de Fondo Principal
        dialogPane.setStyle("-fx-background-color: #000000; -fx-border-color: #333333; -fx-border-width: 1px;");

        // 2. Etiqueta de Contenido
        contentLabel.setStyle("-fx-text-fill: #00FF00 !important; -fx-font-family: 'Consolas'; -fx-font-size: 13px;");

        // 3. Modificar subcomponente Header
        javafx.scene.Node headerPanel = dialogPane.lookup(".header-panel");
        if (headerPanel != null) {
            headerPanel.setStyle("-fx-background-color: #000000;");
        }

        for (javafx.scene.Node node : dialogPane.lookupAll(".label")) {
            if (node != contentLabel) {
                node.setStyle("-fx-text-fill: #00FF00; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold;");
            }
        }

        // 4. Modificar la Barra del Botón Inferior
        javafx.scene.Node buttonBar = dialogPane.lookup(".button-bar");
        if (buttonBar != null) {
            buttonBar.setStyle("-fx-background-color: #0a0a0a;");
        }

        // 5. Dimensionar e Interactuar con el Botón OK
        javafx.scene.control.Button btnAceptar = (javafx.scene.control.Button) dialogPane.lookupButton(javafx.scene.control.ButtonType.OK);
        if (btnAceptar != null) {
            btnAceptar.setStyle(
                    "-fx-background-color: #222222; -fx-text-fill: #ffffff; -fx-border-color: #444444; " +
                            "-fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 100px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            );

            btnAceptar.setOnMouseEntered(e -> btnAceptar.setStyle(
                    "-fx-background-color: #005577; -fx-text-fill: #ffffff; -fx-border-color: #00fffa; " +
                            "-fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 100px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            ));
            btnAceptar.setOnMouseExited(e -> btnAceptar.setStyle(
                    "-fx-background-color: #222222; -fx-text-fill: #ffffff; -fx-border-color: #444444; " +
                            "-fx-background-radius: 4px; -fx-border-radius: 4px; -fx-pref-width: 100px; -fx-pref-height: 28px; -fx-font-size: 12px;"
            ));
        }

        // Intento de enlace de hoja de estilos global por seguridad
        try {
            dialogPane.getStylesheets().add(getClass().getResource("/css/Fase1.css").toExternalForm());
        } catch (Exception e) {
            // Mantiene estilos inline si la ruta falla
        }
    }


}