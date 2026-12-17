package com.javafx.sniffersnitch.models.transport;

public class UdpSegmentModel extends TransportSegment {

    private final int length;
    private final int checksum;

    public UdpSegmentModel(
            Integer sourcePort,
            Integer destinationPort,
            int length,
            int checksum
    ) {
        super(sourcePort, destinationPort);
        this.length = length;
        this.checksum = checksum;
    }

    public int getLength() {
        return length;
    }

    public int getChecksum() {
        return checksum;
    }
}