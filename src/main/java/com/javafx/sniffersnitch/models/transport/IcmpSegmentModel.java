package com.javafx.sniffersnitch.models.transport;

public class IcmpSegmentModel
        extends TransportSegment {

    private final int type;

    private final int code;

    public IcmpSegmentModel(
            int type,
            int code
    ) {

        super(null, null);

        this.type = type;
        this.code = code;
    }

    public int getType() {
        return type;
    }

    public int getCode() {
        return code;
    }
}