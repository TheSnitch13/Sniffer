package com.javafx.sniffersnitch.models.transport;

public abstract class TransportSegment {

    private final Integer sourcePort;

    private final Integer destinationPort;

    public TransportSegment(
            Integer sourcePort,
            Integer destinationPort
    ) {

        this.sourcePort = sourcePort;
        this.destinationPort = destinationPort;
    }

    public Integer getSourcePort() {
        return sourcePort;
    }

    public Integer getDestinationPort() {
        return destinationPort;
    }
}