package com.javafx.sniffersnitch.models.network;

public class IPv6PacketModel
        extends NetworkPacket {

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



    public IPv6PacketModel(

            int length,

            String timestamp,

            String hexDump,

            String sourceIp,

            String destinationIp,

            int hopLimit,

            String encapsulatedProtocol,

            int version,

            int trafficClass,

            int flowLabel,

            int payloadLength,

            int nextHeader
    ) {

        super(
                length,
                timestamp,
                hexDump
        );

        this.sourceIp = sourceIp;

        this.destinationIp = destinationIp;

        this.hopLimit = hopLimit;

        this.encapsulatedProtocol =
                encapsulatedProtocol;

        this.version = version;

        this.trafficClass = trafficClass;

        this.flowLabel = flowLabel;

        this.payloadLength = payloadLength;

        this.nextHeader = nextHeader;
    }



    /* =========================
       GENERAL GETTERS
    ========================= */

    public String getSourceIp() {

        return sourceIp;
    }

    public String getDestinationIp() {

        return destinationIp;
    }

    public int getHopLimit() {

        return hopLimit;
    }

    public String getEncapsulatedProtocol() {

        return encapsulatedProtocol;
    }



    /* =========================
       IPv6 GETTERS
    ========================= */

    public int getVersion() {

        return version;
    }

    public int getTrafficClass() {

        return trafficClass;
    }

    public int getFlowLabel() {

        return flowLabel;
    }

    public int getPayloadLength() {

        return payloadLength;
    }

    public int getNextHeader() {

        return nextHeader;
    }
}