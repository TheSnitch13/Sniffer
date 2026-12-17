package com.javafx.sniffersnitch.models.transport;

public class IcmpSegmentModel extends TransportSegment {

    private final int type;
    private final int code;
    private final int checksum;
    private final int identifier;
    private final int sequenceNumber;

    public IcmpSegmentModel(int type, int code, int checksum, int identifier, int sequenceNumber) {
        super(null, null); // ICMP no usa puertos de transporte
        this.type = type;
        this.code = code;
        this.checksum = checksum;
        this.identifier = identifier;
        this.sequenceNumber = sequenceNumber;
    }

    public int getType() { return type; }
    public int getCode() { return code; }
    public int getChecksum() { return checksum; }
    public int getIdentifier() { return identifier; }
    public int getSequenceNumber() { return sequenceNumber; }
}