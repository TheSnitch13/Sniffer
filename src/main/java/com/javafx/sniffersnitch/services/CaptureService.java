package com.javafx.sniffersnitch.services;

import com.javafx.sniffersnitch.models.network.*;
import org.pcap4j.core.*;
import org.pcap4j.packet.*;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class CaptureService {

    private static final List<NetworkPacket> packets =
            new ArrayList<>();

    private static PcapHandle handle;

    private static Thread captureThread;



    public static void startCapture(String interfaceType) {

        packets.clear();

        captureThread = new Thread(() -> {

            try {

                List<PcapNetworkInterface> interfaces =
                        Pcaps.findAllDevs();

                PcapNetworkInterface selectedInterface = null;



                for (PcapNetworkInterface nif : interfaces) {

                    String description =
                            nif.getDescription();

                    if (description == null) {
                        continue;
                    }

                    switch (interfaceType) {

                        case "WiFi":

                            if (

                                    (
                                            description.contains("Intel")
                                                    ||
                                                    description.contains("Wireless")
                                                    ||
                                                    description.contains("Wi-Fi")
                                    )

                                            &&

                                            !description.contains("Virtual")

                                            &&

                                            !description.contains("Direct")

                            ) {

                                selectedInterface = nif;
                            }

                            break;



                        case "Ethernet":

                            if (
                                    description.contains("Realtek")
                                            || description.contains("Ethernet")
                            ) {

                                selectedInterface = nif;
                            }

                            break;



                        case "Loopback":

                            if (
                                    description.toLowerCase()
                                            .contains("loopback")
                            ) {

                                selectedInterface = nif;
                            }

                            break;
                    }
                }



                if (selectedInterface == null) {

                    System.out.println(
                            "No se encontró interfaz"
                    );

                    return;
                }



                System.out.println(
                        "Capturando en: "
                                + selectedInterface.getDescription()
                );



                handle = selectedInterface.openLive(
                        65536,
                        PcapNetworkInterface
                                .PromiscuousMode
                                .PROMISCUOUS,
                        50
                );



                PacketListener listener = packet -> {

                    try {

                        processPacket(packet);

                    } catch (Exception e) {

                        e.printStackTrace();
                    }
                };



                handle.loop(-1, listener);

            } catch (Exception e) {

                e.printStackTrace();
            }
        });

        captureThread.start();
    }



    private static void processPacket(Packet packet) {

        int length = packet.length();

        String timestamp =
                LocalTime.now().toString();

        String hexDump =
                bytesToHex(packet.getRawData());



        /* =========================
           IPv4
        ========================= */

        if (packet.contains(IpV4Packet.class)) {

            IpV4Packet ipv4 =
                    packet.get(IpV4Packet.class);

            IpV4Packet.IpV4Header header =
                    ipv4.getHeader();

            String sourceIp =
                    header.getSrcAddr()
                            .getHostAddress();

            String destinationIp =
                    header.getDstAddr()
                            .getHostAddress();



            String encapsulatedProtocol =
                    getProtocolName(packet);



            IPv4PacketModel ipv4Packet =
                    new IPv4PacketModel(

                            sourceIp,

                            destinationIp,

                            encapsulatedProtocol,

                            length,

                            "0x0800",

                            timestamp,

                            header.getMoreFragmentFlag(),

                            hexDump,

                            header.getVersion()
                                    .value(),

                            header.getIhl(),

                            header.getTos()
                                    .value(),

                            header.getIdentification(),

                            header.getReservedFlag()
                                    ? 1 : 0,

                            header.getFragmentOffset(),

                            header.getTtlAsInt(),

                            header.getProtocol()
                                    .value(),

                            String.format(
                                    "0x%04X",
                                    header.getHeaderChecksum()
                            ),

                            "N/A"
                    );



            packets.add(ipv4Packet);

            System.out.println(
                    "IPv4 -> "
                            + encapsulatedProtocol
            );

            return;
        }



        /* =========================
           IPv6
        ========================= */

        if (packet.contains(IpV6Packet.class)) {

            IpV6Packet ipv6 =
                    packet.get(IpV6Packet.class);

            String sourceIp =
                    ipv6.getHeader()
                            .getSrcAddr()
                            .getHostAddress();

            String destinationIp =
                    ipv6.getHeader()
                            .getDstAddr()
                            .getHostAddress();

            int hopLimit =
                    ipv6.getHeader()
                            .getHopLimitAsInt();

            IPv6PacketModel ipv6Packet =
                    new IPv6PacketModel(

                            length,

                            timestamp,

                            hexDump,

                            sourceIp,

                            destinationIp,

                            hopLimit,

                            getProtocolName(packet),

                            ipv6.getHeader()
                                    .getVersion()
                                    .value(),

                            ipv6.getHeader()
                                    .getTrafficClass()
                                    .value(),

                            ipv6.getHeader()
                                    .getFlowLabel()
                                    .value(),

                            ipv6.getHeader()
                                    .getPayloadLengthAsInt(),

                            ipv6.getHeader()
                                    .getNextHeader()
                                    .value()
                    );

            packets.add(ipv6Packet);

            System.out.println(
                    "IPv6 -> "
                            + getProtocolName(packet)
            );

            return;
        }



        /* =========================
           ARP
        ========================= */

        if (packet.contains(ArpPacket.class)) {

            ArpPacket arp =
                    packet.get(ArpPacket.class);

            String sourceIp =
                    arp.getHeader()
                            .getSrcProtocolAddr()
                            .getHostAddress();

            String destinationIp =
                    arp.getHeader()
                            .getDstProtocolAddr()
                            .getHostAddress();



            ArpPacketModel arpPacket =
                    new ArpPacketModel(
                            length,
                            timestamp,
                            hexDump,
                            sourceIp,
                            destinationIp
                    );



            packets.add(arpPacket);

            System.out.println("ARP");
        }
    }



    private static String getProtocolName(
            Packet packet
    ) {

        if (packet.contains(TcpPacket.class)) {
            return "TCP";
        }

        if (packet.contains(UdpPacket.class)) {
            return "UDP";
        }

        if (
                packet.contains(IcmpV4CommonPacket.class)
                        ||
                        packet.contains(IcmpV6CommonPacket.class)
        ) {

            return "ICMP";
        }

        return "UNKNOWN";
    }



    private static String bytesToHex(
            byte[] bytes
    ) {

        StringBuilder sb =
                new StringBuilder();

        for (byte b : bytes) {

            sb.append(
                    String.format(
                            "%02X ",
                            b
                    )
            );
        }

        return sb.toString();
    }



    public static void stopCapture() {

        try {

            if (
                    handle != null
                            &&
                            handle.isOpen()
            ) {

                handle.breakLoop();

                handle.close();
            }

            System.out.println(
                    "Captura detenida"
            );

            System.out.println(
                    "Paquetes capturados: "
                            + packets.size()
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }



    public static List<NetworkPacket> getPackets() {

        return packets;
    }
}