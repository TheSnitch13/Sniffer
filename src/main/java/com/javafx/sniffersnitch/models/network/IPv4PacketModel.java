package com.javafx.sniffersnitch.models.network;

public class IPv4PacketModel extends NetworkPacket {

    private final org.pcap4j.packet.Packet originalPacket; // <-- Atributo para respaldar el paquete original

    /* =========================
       GENERAL & CAPA 2 (ETHERNET)
    ========================= */
    private final String sourceIp;
    private final String destinationIp;
    private final String encapsulatedProtocol;
    private final String etherType;
    private final boolean fragmented;
    private final String sourceMac;
    private final String destinationMac;

    /* =========================
       IPv4 HEADER
    ========================= */
    private final int version;
    private final int headerLength;
    private final int differentiatedServices;
    private final int identification;
    private final int flags;
    private final int fragmentOffset;
    private final int ttl;
    private final int protocolNumber;
    private final String checksum;
    private final String optionsAndPadding;

    public IPv4PacketModel(
            String sourceIp,
            String destinationIp,
            String encapsulatedProtocol,
            int totalLength,
            String etherType,
            String timestamp,
            boolean fragmented,
            String hexDump,
            int version,
            int headerLength,
            int differentiatedServices,
            int identification,
            int flags,
            int fragmentOffset,
            int ttl,
            int protocolNumber,
            String checksum,
            String optionsAndPadding,
            org.pcap4j.packet.Packet originalPacket // <-- Parámetro agregado al final del constructor
    ) {
        super(totalLength, timestamp, hexDump);

        this.sourceIp = sourceIp;
        this.destinationIp = destinationIp;
        this.encapsulatedProtocol = encapsulatedProtocol;
        this.etherType = etherType;
        this.fragmented = fragmented;
        this.version = version;
        this.headerLength = headerLength;
        this.differentiatedServices = differentiatedServices;
        this.identification = identification;
        this.flags = flags;
        this.fragmentOffset = fragmentOffset;
        this.ttl = ttl;
        this.protocolNumber = protocolNumber;
        this.checksum = checksum;
        this.optionsAndPadding = optionsAndPadding;
        this.originalPacket = originalPacket; // <-- Guardamos la referencia física del paquete

        // Extraemos dinámicamente las MACs a partir del volcado de bytes original
        String[] macs = extractMacsFromHexDump(hexDump);
        this.destinationMac = macs[0];
        this.sourceMac = macs[1];
    }

    /**
     * Extrae de forma segura las direcciones MAC de los primeros 12 bytes del dump plano.
     */
    private String[] extractMacsFromHexDump(String rawHex) {
        String[] resultado = {"00:00:00:00:00:00", "00:00:00:00:00:00"};
        if (rawHex == null || rawHex.strip().isEmpty()) return resultado;

        try {
            String limpia = rawHex.replaceAll("[\\r\\n]+", " ").trim();
            String[] tokens = limpia.split("\\s+");

            if (tokens.length >= 12) {
                resultado[0] = String.format("%s:%s:%s:%s:%s:%s", tokens[0], tokens[1], tokens[2], tokens[3], tokens[4], tokens[5]).toUpperCase();
                resultado[1] = String.format("%s:%s:%s:%s:%s:%s", tokens[6], tokens[7], tokens[8], tokens[9], tokens[10], tokens[11]).toUpperCase();
            }
        } catch (Exception ignored) {}

        return resultado;
    }

    /* =========================
       GETTER DEL PAQUETE ORIGINAL (NUEVO)
    ========================= */
    public org.pcap4j.packet.Packet getOriginalPacket() {
        return originalPacket;
    }

    /* =========================
       GETTERS ADICIONALES (ETHERNET)
    ========================= */
    public String getSourceMac() { return sourceMac; }
    public String getDestinationMac() { return destinationMac; }

    /* =========================
       GENERAL GETTERS
    ========================= */
    public String getSourceIp() { return sourceIp; }
    public String getDestinationIp() { return destinationIp; }
    public String getEncapsulatedProtocol() { return encapsulatedProtocol; }
    public String getEtherType() { return etherType; }
    public boolean isFragmented() { return fragmented; }

    /* =========================
       IPv4 HEADER GETTERS
    ========================= */
    public int getVersion() { return version; }
    public int getHeaderLength() { return headerLength; }
    public int getDifferentiatedServices() { return differentiatedServices; }
    public int getIdentification() { return identification; }
    public int getFlags() { return flags; }
    public int getFragmentOffset() { return fragmentOffset; }
    public int getTtl() { return ttl; }
    public int getProtocolNumber() { return protocolNumber; }
    public String getChecksum() { return checksum; }
    public String getOptionsAndPadding() { return optionsAndPadding; }

    /* =========================================================================
       NUEVA IMPLEMENTACIÓN INTELIGENTE: EXTRAE TCP DESDE LOS BYTES DEL DUMP
       ========================================================================= */
    public com.javafx.sniffersnitch.models.transport.TcpSegmentModel getTcpSegment() {
        if (!"TCP".equalsIgnoreCase(this.encapsulatedProtocol)) return null;

        try {
            String rawHex = getHexDump();
            if (rawHex == null || rawHex.strip().isEmpty()) return null;

            String limpia = rawHex.replaceAll("[\\r\\n]+", " ").trim();
            String[] tokens = limpia.split("\\s+");

            if (tokens.length >= 50) {
                int srcPort = Integer.parseInt(tokens[34] + tokens[35], 16);
                int dstPort = Integer.parseInt(tokens[36] + tokens[37], 16);
                long seqNum = Long.parseLong(tokens[38] + tokens[39] + tokens[40] + tokens[41], 16);
                long ackNum = Long.parseLong(tokens[42] + tokens[43] + tokens[44] + tokens[45], 16);

                int rawFlagsCombined = Integer.parseInt(tokens[46] + tokens[47], 16);
                int flags = rawFlagsCombined & 0x3F;
                int windowSize = Integer.parseInt(tokens[48] + tokens[49], 16);

                return new com.javafx.sniffersnitch.models.transport.TcpSegmentModel(
                        srcPort, dstPort, seqNum, ackNum, flags, windowSize
                );
            }
        } catch (Exception e) {
            System.err.println("Error al parsear el segmento TCP completo: " + e.getMessage());
        }
        return null;
    }

    /* =========================================================================
       NUEVA IMPLEMENTACIÓN INTELIGENTE: EXTRAE UDP DESDE LOS BYTES DEL DUMP
       ========================================================================= */
    public com.javafx.sniffersnitch.models.transport.UdpSegmentModel getUdpSegment() {
        if (!"UDP".equalsIgnoreCase(this.encapsulatedProtocol)) return null;

        try {
            String rawHex = getHexDump();
            if (rawHex == null || rawHex.strip().isEmpty()) return null;

            String limpia = rawHex.replaceAll("[\\r\\n]+", " ").trim();
            String[] tokens = limpia.split("\\s+");

            if (tokens.length >= 42) {
                int srcPort = Integer.parseInt(tokens[34] + tokens[35], 16);
                int dstPort = Integer.parseInt(tokens[36] + tokens[37], 16);
                int udpLength = Integer.parseInt(tokens[38] + tokens[39], 16);
                int udpChecksum = Integer.parseInt(tokens[40] + tokens[41], 16);

                return new com.javafx.sniffersnitch.models.transport.UdpSegmentModel(
                        srcPort, dstPort, udpLength, udpChecksum
                );
            }
        } catch (Exception e) {
            System.err.println("Error al parsear el segmento UDP: " + e.getMessage());
        }
        return null;
    }

    /* =========================================================================
       NUEVA IMPLEMENTACIÓN INTELIGENTE: EXTRAE ICMP (PING) DESDE LOS BYTES
       ========================================================================= */
    public com.javafx.sniffersnitch.models.transport.IcmpSegmentModel getIcmpSegment() {
        if (!"ICMP".equalsIgnoreCase(this.encapsulatedProtocol)) return null;

        try {
            String rawHex = getHexDump();
            if (rawHex == null || rawHex.strip().isEmpty()) return null;

            String limpia = rawHex.replaceAll("[\\r\\n]+", " ").trim();
            String[] tokens = limpia.split("\\s+");

            if (tokens.length >= 42) {
                int type = Integer.parseInt(tokens[34], 16);
                int code = Integer.parseInt(tokens[35], 16);
                int checksum = Integer.parseInt(tokens[36] + tokens[37], 16);
                int identifier = Integer.parseInt(tokens[38] + tokens[39], 16);
                int seqNumber = Integer.parseInt(tokens[40] + tokens[41], 16);

                return new com.javafx.sniffersnitch.models.transport.IcmpSegmentModel(
                        type, code, checksum, identifier, seqNumber
                );
            }
        } catch (Exception e) {
            System.err.println("Error al parsear el segmento ICMP: " + e.getMessage());
        }
        return null;
    }
}