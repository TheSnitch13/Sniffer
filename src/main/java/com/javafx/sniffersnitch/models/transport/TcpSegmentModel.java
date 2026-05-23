package com.javafx.sniffersnitch.models.transport;

public class TcpSegmentModel
        extends TransportSegment {

    private final long sequenceNumber;
    private final long acknowledgmentNumber;
    private final int flags;
    private final int windowSize;

    public TcpSegmentModel(
            Integer sourcePort,
            Integer destinationPort,
            long sequenceNumber,
            long acknowledgmentNumber,
            int flags,       // <--- Nuevo
            int windowSize   // <--- Nuevo
    ) {
        super(sourcePort, destinationPort);
        this.sequenceNumber = sequenceNumber;
        this.acknowledgmentNumber = acknowledgmentNumber;
        this.flags = flags;
        this.windowSize = windowSize;
    }

    public long getSequenceNumber() {
        return sequenceNumber;
    }

    public long getAcknowledgmentNumber() {
        return acknowledgmentNumber;
    }
    public int getFlags() { return flags; }           // <--- Nuevo
    public int getWindowSize() { return windowSize; }
}
