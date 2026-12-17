package com.javafx.sniffersnitch.models.network;

public class IPv6PacketModel extends NetworkPacket {

    private final org.pcap4j.packet.Packet originalPacket; // <-- Agregado para el dumper PCAP

    /* =========================
       GENERAL
    ========================= */
    private final String sourceIp;
    private final String destinationIp;
    private final int hopLimit;
    private final String encapsulatedProtocol;

    /* =========================
       IPv6 HEADER
    ========================= */
    private final int version;
    private final int trafficClass;
    private final int flowLabel;
    private final int payloadLength;
    private final int nextHeader;

    private final String sourceMac;
    private final String destinationMac;

    public IPv6PacketModel(
            int length,
            String timestamp,
            String hexDump,
            String sourceMac,       // <-- Nueva
            String destinationMac,  // <-- Nueva
            String sourceIp,
            String destinationIp,
            int hopLimit,
            String encapsulatedProtocol,
            int version,
            int trafficClass,
            int flowLabel,
            int payloadLength,
            int nextHeader,
            org.pcap4j.packet.Packet originalPacket
    ) {
        super(length, timestamp, hexDump);
        this.sourceMac = sourceMac;         // <-- Asignación
        this.destinationMac = destinationMac;   // <-- Asignación
        this.sourceIp = sourceIp;
        this.destinationIp = destinationIp;
        this.hopLimit = hopLimit;
        this.encapsulatedProtocol = encapsulatedProtocol;
        this.version = version;
        this.trafficClass = trafficClass;
        this.flowLabel = flowLabel;
        this.payloadLength = payloadLength;
        this.nextHeader = nextHeader;
        this.originalPacket = originalPacket;
    }

    /* =========================
       GETTER DEL PAQUETE ORIGINAL (NUEVO)
    ========================= */
    public org.pcap4j.packet.Packet getOriginalPacket() {
        return originalPacket;
    }

    /* =========================
       GENERAL GETTERS
    ========================= */
    public String getSourceIp() { return sourceIp; }
    public String getDestinationIp() { return destinationIp; }
    public int getHopLimit() { return hopLimit; }
    public String getEncapsulatedProtocol() { return encapsulatedProtocol; }

    /* =========================
       IPv6 GETTERS
    ========================= */
    public int getVersion() { return version; }
    public int getTrafficClass() { return trafficClass; }
    public int getFlowLabel() { return flowLabel; }
    public int getPayloadLength() { return payloadLength; }
    public int getNextHeader() { return nextHeader; }
    public String getSourceMac() { return sourceMac; }
    public String getDestinationMac() { return destinationMac; }

    /* =========================================================================
       EXTRACTORES INTELIGENTES DESDE LOS BYTES DE LA CABECERA IPv6 (40 bytes fijos + 14 de Ethernet)
       ========================================================================= */
    public com.javafx.sniffersnitch.models.transport.TcpSegmentModel getTcpSegment() {
        if (!"TCP".equalsIgnoreCase(this.encapsulatedProtocol)) return null;
        try {
            String rawHex = getHexDump();
            if (rawHex == null || rawHex.strip().isEmpty()) return null;
            String limpia = rawHex.replaceAll("[\\r\\n]+", " ").trim();
            String[] tokens = limpia.split("\\s+");

            // En IPv6, los datos de transporte TCP empiezan en el byte índice 54 (14 Ethernet + 40 IPv6)
            if (tokens.length >= 70) {
                int srcPort = Integer.parseInt(tokens[54] + tokens[55], 16);
                int dstPort = Integer.parseInt(tokens[56] + tokens[57], 16);
                long seqNum = Long.parseLong(tokens[58] + tokens[59] + tokens[60] + tokens[61], 16);
                long ackNum = Long.parseLong(tokens[62] + tokens[63] + tokens[64] + tokens[65], 16);

                int rawFlagsCombined = Integer.parseInt(tokens[66] + tokens[67], 16);
                int flags = rawFlagsCombined & 0x3F;
                int windowSize = Integer.parseInt(tokens[68] + tokens[69], 16);

                return new com.javafx.sniffersnitch.models.transport.TcpSegmentModel(
                        srcPort, dstPort, seqNum, ackNum, flags, windowSize
                );
            }
        } catch (Exception e) {
            System.err.println("Error al parsear el segmento TCP en IPv6: " + e.getMessage());
        }
        return null;
    }

    public com.javafx.sniffersnitch.models.transport.UdpSegmentModel getUdpSegment() {
        if (!"UDP".equalsIgnoreCase(this.encapsulatedProtocol)) return null;
        try {
            String rawHex = getHexDump();
            if (rawHex == null || rawHex.strip().isEmpty()) return null;
            String limpia = rawHex.replaceAll("[\\r\\n]+", " ").trim();
            String[] tokens = limpia.split("\\s+");

            // En IPv6, los datos UDP empiezan en el byte índice 54 (14 Ethernet + 40 IPv6)
            if (tokens.length >= 62) {
                int srcPort = Integer.parseInt(tokens[54] + tokens[55], 16);
                int dstPort = Integer.parseInt(tokens[56] + tokens[57], 16);
                int udpLength = Integer.parseInt(tokens[58] + tokens[59], 16);
                int udpChecksum = Integer.parseInt(tokens[60] + tokens[61], 16);

                return new com.javafx.sniffersnitch.models.transport.UdpSegmentModel(
                        srcPort, dstPort, udpLength, udpChecksum
                );
            }
        } catch (Exception e) {
            System.err.println("Error al parsear el segmento UDP en IPv6: " + e.getMessage());
        }
        return null;
    }

    public com.javafx.sniffersnitch.models.transport.IcmpSegmentModel getIcmpSegment() {
        if (!"ICMP".equalsIgnoreCase(this.encapsulatedProtocol)) return null;
        try {
            String rawHex = getHexDump();
            if (rawHex == null || rawHex.strip().isEmpty()) return null;
            String limpia = rawHex.replaceAll("[\\r\\n]+", " ").trim();
            String[] tokens = limpia.split("\\s+");

            // ICMPv6 empieza en el byte índice 54
            if (tokens.length >= 62) {
                int type = Integer.parseInt(tokens[54], 16);
                int code = Integer.parseInt(tokens[55], 16);
                int checksum = Integer.parseInt(tokens[56] + tokens[57], 16);
                int identifier = Integer.parseInt(tokens[58] + tokens[59], 16);
                int seqNumber = Integer.parseInt(tokens[60] + tokens[61], 16);

                return new com.javafx.sniffersnitch.models.transport.IcmpSegmentModel(
                        type, code, checksum, identifier, seqNumber
                );
            }
        } catch (Exception e) {
            System.err.println("Error al parsear el segmento ICMP en IPv6: " + e.getMessage());
        }
        return null;
    }

    public String getInformacionResumen() {
        if ("TCP".equalsIgnoreCase(this.getEncapsulatedProtocol())) {
            var tcp = getTcpSegment();
            if (tcp != null) return "TCP: Port " + tcp.getSourcePort() + " -> " + tcp.getDestinationPort() + " Seq=" + tcp.getSequenceNumber();
        }
        if ("UDP".equalsIgnoreCase(this.getEncapsulatedProtocol())) {
            var udp = getUdpSegment();
            if (udp != null) return "UDP: Port " + udp.getSourcePort() + " -> " + udp.getDestinationPort() + " Len=" + udp.getLength();
        }
        if ("ICMP".equalsIgnoreCase(this.getEncapsulatedProtocol())) {
            var icmp = getIcmpSegment();
            if (icmp != null) return "ICMPv6: Type=" + icmp.getType() + " Code=" + icmp.getCode();
        }
        return "IPv6 Payload: " + getPayloadLength() + " bytes";
    }
}