package com.javafx.sniffersnitch.services;

import com.javafx.sniffersnitch.models.network.*;
import org.pcap4j.core.*;
import org.pcap4j.packet.*;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class CaptureService {

    private static final List<NetworkPacket> packets = new ArrayList<>();
    private static PcapHandle handle;
    private static Thread captureThread;

    public static void startCapture(String interfaceType) {
        packets.clear();
        captureThread = new Thread(() -> {
            try {
                List<PcapNetworkInterface> interfaces = Pcaps.findAllDevs();
                PcapNetworkInterface selectedInterface = null;

                for (PcapNetworkInterface nif : interfaces) {
                    String description = nif.getDescription();
                    if (description == null) {
                        continue;
                    }

                    switch (interfaceType) {
                        case "WiFi":
                            if ((description.contains("Intel")
                                    || description.contains("Wireless")
                                    || description.contains("Wi-Fi"))
                                    && !description.contains("Virtual")
                                    && !description.contains("Direct")) {
                                selectedInterface = nif;
                            }
                            break;

                        case "Ethernet":
                            if (description.contains("Realtek")
                                    || description.contains("Ethernet")) {
                                selectedInterface = nif;
                            }
                            break;

                        case "Loopback":
                            if (description.toLowerCase().contains("loopback")) {
                                selectedInterface = nif;
                            }
                            break;
                    }
                }

                if (selectedInterface == null) {
                    System.out.println("No se encontró interfaz");
                    return;
                }

                System.out.println("Capturando en: " + selectedInterface.getDescription());

                handle = selectedInterface.openLive(
                        65536,
                        PcapNetworkInterface.PromiscuousMode.PROMISCUOUS,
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

    public static void processPacket(Packet packet) {
        int length = packet.length();
        String timestamp = LocalTime.now().toString();
        String hexDump = bytesToHex(packet.getRawData());

        /* =========================
           IPv4
        ========================= */
        if (packet.contains(IpV4Packet.class)) {
            IpV4Packet ipv4 = packet.get(IpV4Packet.class);
            IpV4Packet.IpV4Header header = ipv4.getHeader();

            String sourceIp = header.getSrcAddr().getHostAddress();
            String destinationIp = header.getDstAddr().getHostAddress();
            String encapsulatedProtocol = getProtocolName(packet);

            // CORRECCIÓN EXITOSA: Enviamos 'packet' en la última posición
            IPv4PacketModel ipv4Packet = new IPv4PacketModel(
                    sourceIp,
                    destinationIp,
                    encapsulatedProtocol,
                    length,
                    "0x0800",
                    timestamp,
                    header.getMoreFragmentFlag(),
                    hexDump,
                    header.getVersion().value(),
                    header.getIhl(),
                    header.getTos().value(),
                    header.getIdentification(),
                    header.getReservedFlag() ? 1 : 0,
                    header.getFragmentOffset(),
                    header.getTtlAsInt(),
                    header.getProtocol().value(),
                    String.format("0x%04X", header.getHeaderChecksum()),
                    "N/A",
                    packet // <-- Pasamos el objeto Packet original aquí
            );

            packets.add(ipv4Packet);
            System.out.println("IPv4 -> " + encapsulatedProtocol);
            return;
        }

        /* =========================
       IPv6
    ========================= */
        if (packet.contains(IpV6Packet.class)) {
            IpV6Packet ipv6 = packet.get(IpV6Packet.class);
            String sourceIp = ipv6.getHeader().getSrcAddr().getHostAddress();
            String destinationIp = ipv6.getHeader().getDstAddr().getHostAddress();
            int hopLimit = ipv6.getHeader().getHopLimitAsInt();

            // EXTRAER MACs DESDE LA CAPA ETHERNET (Capa 2)
            String srcMac = "N/A";
            String dstMac = "N/A";
            if (packet.contains(org.pcap4j.packet.EthernetPacket.class)) {
                org.pcap4j.packet.EthernetPacket ethernet = packet.get(org.pcap4j.packet.EthernetPacket.class);
                srcMac = ethernet.getHeader().getSrcAddr().toString();
                dstMac = ethernet.getHeader().getDstAddr().toString();
            }

            IPv6PacketModel ipv6Packet = new IPv6PacketModel(
                    length,
                    timestamp,
                    hexDump,
                    srcMac,          // <-- Pasamos la MAC Origen real
                    dstMac,          // <-- Pasamos la MAC Destino real
                    sourceIp,
                    destinationIp,
                    hopLimit,
                    getProtocolName(packet),
                    ipv6.getHeader().getVersion().value(),
                    ipv6.getHeader().getTrafficClass().value(),
                    ipv6.getHeader().getFlowLabel().value(),
                    ipv6.getHeader().getPayloadLengthAsInt(),
                    ipv6.getHeader().getNextHeader().value(),
                    packet
            );

            packets.add(ipv6Packet);
            return;
        }

        /* =========================
           ARP (CORRECCIÓN DE TIPOS Y PARÁMETROS)
        ========================= */
        if (packet.contains(ArpPacket.class)) {
            ArpPacket arp = packet.get(ArpPacket.class);
            ArpPacket.ArpHeader header = arp.getHeader();

            String sourceIp = header.getSrcProtocolAddr().getHostAddress();
            String destinationIp = header.getDstProtocolAddr().getHostAddress();

            // Extraer las direcciones MAC reales de la trama Ethernet (Capa 2)
            String srcMac = "N/A";
            String dstMac = "N/A";
            if (packet.contains(org.pcap4j.packet.EthernetPacket.class)) {
                org.pcap4j.packet.EthernetPacket ethernet = packet.get(org.pcap4j.packet.EthernetPacket.class);
                srcMac = ethernet.getHeader().getSrcAddr().toString();
                dstMac = ethernet.getHeader().getDstAddr().toString();
            }

            // Mapeo riguroso de parámetros según la firma requerida
            ArpPacketModel arpPacket = new ArpPacketModel(
                    length,                                               // 1. int
                    timestamp,                                            // 2. String
                    hexDump,                                              // 3. String
                    srcMac,                                               // 4. String (MAC Origen Capa 2)
                    dstMac,                                               // 5. String (MAC Destino Capa 2)
                    sourceIp,                                             // 6. String (IP Origen Lógica)
                    destinationIp,                                        // 7. String (IP Destino Lógica)
                    Short.toUnsignedInt(header.getHardwareType().value()), // 8. int (Hardware Type)
                    Short.toUnsignedInt(header.getProtocolType().value()), // 9. int (Protocol Type)
                    header.getHardwareAddrLengthAsInt(),                  // 10. int (Hardware Length)
                    header.getProtocolAddrLengthAsInt(),                  // 11. int (Protocol Length)
                    Short.toUnsignedInt(header.getOperation().value()),    // 12. int (Operation)
                    header.getSrcHardwareAddr().toString(),               // 13. String (Sender MAC)
                    sourceIp,                                             // 14. String (Sender IP)
                    header.getDstHardwareAddr().toString(),               // 15. String (Target MAC)
                    destinationIp,                                        // 16. String (Target IP)
                    packet                                                // 17. Packet (Original)
            );

            packets.add(arpPacket);
            return;
        }
    }

    private static String getProtocolName(org.pcap4j.packet.Packet packet) {
        if (packet.contains(org.pcap4j.packet.TcpPacket.class)) return "TCP";
        if (packet.contains(org.pcap4j.packet.UdpPacket.class)) return "UDP";
        if (packet.contains(org.pcap4j.packet.IcmpV4CommonPacket.class) ||
                packet.contains(org.pcap4j.packet.IcmpV6CommonPacket.class)) {
            return "ICMP";
        }

        if (packet.contains(org.pcap4j.packet.IpV4Packet.class)) {
            org.pcap4j.packet.IpV4Packet ipv4Packet = packet.get(org.pcap4j.packet.IpV4Packet.class);
            if (ipv4Packet != null && ipv4Packet.getHeader() != null) {
                org.pcap4j.packet.namednumber.IpNumber protocolNumber = ipv4Packet.getHeader().getProtocol();

                if (protocolNumber != null) {
                    int protoCode = Byte.toUnsignedInt(protocolNumber.value());
                    String name = protocolNumber.name();

                    if (protoCode == 2) return "IGMP";
                    if (protoCode == 47) return "GRE";
                    if (protoCode == 50) return "IPsec (ESP)";
                    if (protoCode == 51) return "IPsec (AH)";
                    if (protoCode == 89) return "OSPF";

                    if (name.matches("\\d+")) {
                        return "UNKNOWN (" + name + ")";
                    }
                    return name.toUpperCase();
                }
            }
        }
        return "UNKNOWN";
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString();
    }

    public static void stopCapture() {
        try {
            if (handle != null && handle.isOpen()) {
                handle.breakLoop();
                handle.close();
            }
            System.out.println("Captura detenida");
            System.out.println("Paquetes capturados: " + packets.size());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<NetworkPacket> getPackets() {
        return packets;
    }


}