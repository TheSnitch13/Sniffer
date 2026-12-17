package com.javafx.sniffersnitch.models.network;

import org.pcap4j.packet.Packet;

public class ArpPacketModel extends NetworkPacket {

    private final String sourceIp;
    private final String destinationIp;

    // Parámetros físicos (Capa 2 Ethernet) para el panel inferior izquierdo
    private final String sourceMac;
    private final String destinationMac;

    // Parámetros internos de la cabecera binaria de ARP
    private final int hardwareType;
    private final int protocolType;
    private final int hardwareLength;
    private final int protocolLength;
    private final int operation; // 1 = Request, 2 = Reply
    private final String senderHardwareAddress;
    private final String senderProtocolAddress;
    private final String targetHardwareAddress;
    private final String targetProtocolAddress;

    // Paquete original de Pcap4J para permitir la exportación a .pcap
    private final Packet originalPacket;

    public ArpPacketModel(
            int length,
            String timestamp,
            String hexDump,
            String sourceMac,
            String destinationMac,
            String sourceIp,
            String destinationIp,
            int hardwareType,
            int protocolType,
            int hardwareLength,
            int protocolLength,
            int operation,
            String senderHardwareAddress,
            String senderProtocolAddress,
            String targetHardwareAddress,
            String targetProtocolAddress,
            Packet originalPacket
    ) {
        super(length, timestamp, hexDump);
        this.sourceMac = sourceMac;
        this.destinationMac = destinationMac;
        this.sourceIp = sourceIp;
        this.destinationIp = destinationIp;
        this.hardwareType = hardwareType;
        this.protocolType = protocolType;
        this.hardwareLength = hardwareLength;
        this.protocolLength = protocolLength;
        this.operation = operation;
        this.senderHardwareAddress = senderHardwareAddress;
        this.senderProtocolAddress = senderProtocolAddress;
        this.targetHardwareAddress = targetHardwareAddress;
        this.targetProtocolAddress = targetProtocolAddress;
        this.originalPacket = originalPacket;
    }

    // Getters lógicos e industriales
    public String getSourceIp() { return sourceIp; }
    public String getDestinationIp() { return destinationIp; }
    public String getSourceMac() { return sourceMac; }
    public String getDestinationMac() { return destinationMac; }
    public int getHardwareType() { return hardwareType; }
    public int getProtocolType() { return protocolType; }
    public int getHardwareLength() { return hardwareLength; }
    public int getProtocolLength() { return protocolLength; }
    public int getOperation() { return operation; }
    public String getSenderHardwareAddress() { return senderHardwareAddress; }
    public String getSenderProtocolAddress() { return senderProtocolAddress; }
    public String getTargetHardwareAddress() { return targetHardwareAddress; }
    public String getTargetProtocolAddress() { return targetProtocolAddress; }
    public Packet getOriginalPacket() { return originalPacket; }

    /**
     * Resumen inteligente estilo Wireshark para la columna "Info" de la Tabla.
     */
    public String getInformacionResumen() {
        if (operation == 1) {
            return "Who has " + destinationIp + "? Tell " + sourceIp;
        } else if (operation == 2) {
            return sourceIp + " is at " + senderHardwareAddress;
        }
        return "ARP Packet (Opcode: " + operation + ")";
    }
}