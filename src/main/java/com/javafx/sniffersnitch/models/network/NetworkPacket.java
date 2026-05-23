package com.javafx.sniffersnitch.models.network;

public abstract class NetworkPacket {

    private final int length;

    private final String timestamp;

    private final String hexDump;

    public NetworkPacket(
            int length,
            String timestamp,
            String hexDump
    ) {

        this.length = length;
        this.timestamp = timestamp;
        this.hexDump = hexDump;
    }

    public int getLength() {
        return length;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getHexDump() {
        return hexDump;
    }
}