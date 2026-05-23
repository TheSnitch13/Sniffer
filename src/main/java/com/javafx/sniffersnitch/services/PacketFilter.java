package com.javafx.sniffersnitch.services;

import com.javafx.sniffersnitch.models.network.ArpPacketModel;
import com.javafx.sniffersnitch.models.network.IPv4PacketModel;
import com.javafx.sniffersnitch.models.network.IPv6PacketModel;

import java.util.ArrayList;
import java.util.List;

public class PacketFilter {

    public static List<IPv4PacketModel> getIPv4Packets() {

        List<IPv4PacketModel> filteredPackets =
                new ArrayList<>();

        for (Object packet : CaptureService.getPackets()) {

            if (packet instanceof IPv4PacketModel) {

                filteredPackets.add(
                        (IPv4PacketModel) packet
                );
            }
        }

        return filteredPackets;
    }

    public static List<IPv6PacketModel> getIPv6Packets() {

        List<IPv6PacketModel> filteredPackets =
                new ArrayList<>();

        for (Object packet : CaptureService.getPackets()) {

            if (packet instanceof IPv6PacketModel) {

                filteredPackets.add(
                        (IPv6PacketModel) packet
                );
            }
        }

        return filteredPackets;
    }

    public static List<ArpPacketModel> getArpPackets() {

        List<ArpPacketModel> filteredPackets =
                new ArrayList<>();

        for (Object packet : CaptureService.getPackets()) {

            if (packet instanceof ArpPacketModel) {

                filteredPackets.add(
                        (ArpPacketModel) packet
                );
            }
        }

        return filteredPackets;
    }
}