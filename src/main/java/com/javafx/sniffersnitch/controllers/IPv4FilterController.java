package com.javafx.sniffersnitch.controllers;

import com.javafx.sniffersnitch.models.network.IPv4PacketModel;
import com.javafx.sniffersnitch.services.PacketFilter;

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

        List<IPv4PacketModel> ipv4Packets =

                PacketFilter.getIPv4Packets();

        ipv4Table.getItems().setAll(ipv4Packets);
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

    @FXML
    private void handleProtocolClick() {
        // 1. Obtener el paquete actualmente seleccionado en la tabla IPv4
        IPv4PacketModel selectedPacket = ipv4Table.getSelectionModel().getSelectedItem();

        if (selectedPacket == null) {
            mostrarAlerta("Sin selección", "Por favor, selecciona un paquete de la tabla primero.");
            return;
        }

        // 2. Validar si el protocolo encapsulado es estrictamente TCP
        if ("TCP".equalsIgnoreCase(selectedPacket.getEncapsulatedProtocol())) {

            // Extraemos el segmento TCP a través del modelo (método getTcpSegment())
            com.javafx.sniffersnitch.models.transport.TcpSegmentModel tcpSegment = selectedPacket.getTcpSegment();

            if (tcpSegment != null) {
                // Si todo está correcto, abrimos la interfaz de TCP
                openTcpDetailWindow(tcpSegment);
            } else {
                mostrarAlerta("Error de segmento", "El paquete está marcado como TCP pero la cabecera no se pudo parsear.");
            }

        } else {
            // Alerta educativa si es UDP, ICMP, etc.
            mostrarAlerta("Protocolo no compatible",
                    "La vista de detalle estructurado solo está disponible para tráfico TCP.\n" +
                            "El paquete actual es: " + selectedPacket.getEncapsulatedProtocol());
        }
    }

    private void openTcpDetailWindow(com.javafx.sniffersnitch.models.transport.TcpSegmentModel tcpData) {
        try {
            // Asegúrate de que la ruta a tu archivo FXML de TCP sea la correcta en tus recursos
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/javafx/views/TcpIpv4.fxml")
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

    // Método utilitario para tus alertas internas
    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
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


}