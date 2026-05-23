package com.javafx.sniffersnitch.models.transport;

public class UdpSegmentModel
        extends TransportSegment {

    public UdpSegmentModel(
            Integer sourcePort,
            Integer destinationPort
    ) {

        super(sourcePort, destinationPort);
    }
}