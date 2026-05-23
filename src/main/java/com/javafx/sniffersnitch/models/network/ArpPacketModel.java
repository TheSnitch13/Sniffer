package com.javafx.sniffersnitch.models.network;

public class ArpPacketModel
        extends NetworkPacket {

    private final String sourceIp;

    private final String destinationIp;

    public ArpPacketModel(
            int length,
            String timestamp,
            String hexDump,
            String sourceIp,
            String destinationIp
    ) {

        super(length, timestamp, hexDump);

        this.sourceIp = sourceIp;
        this.destinationIp = destinationIp;
    }

    public String getSourceIp() {
        return sourceIp;
    }

    public String getDestinationIp() {
        return destinationIp;
    }
}