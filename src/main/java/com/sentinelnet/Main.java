package com.sentinelnet;

import com.sentinelnet.firewall.BanManager;
import com.sentinelnet.logging.EventLogger;
import com.sentinelnet.detection.SynFloodDetector;

import org.pcap4j.core.*;
import org.pcap4j.packet.*;

import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {

        // SYN Flood Detector
        SynFloodDetector synFloodDetector = new SynFloodDetector();

        // Get network interfaces
        List<PcapNetworkInterface> devices = Pcaps.findAllDevs();

        if (devices == null || devices.isEmpty()) {
            System.out.println("No interface found");
            return;
        }

        System.out.println("Available Interfaces:");

        for (int i = 0; i < devices.size(); i++) {
            System.out.println(
                    "[" + i + "] " + devices.get(i).getName()
            );
        }

        Scanner sc = new Scanner(System.in);

        System.out.print("Choose interface: ");

        int index = Integer.parseInt(sc.nextLine());

        PcapNetworkInterface nif = devices.get(index);

        PcapHandle handle = nif.openLive(
                65536,
                PcapNetworkInterface.PromiscuousMode.PROMISCUOUS,
                10
        );

        System.out.println();
        System.out.println("==============================");
        System.out.println(" SentinelNet TCP Monitor ");
        System.out.println("==============================");
        System.out.println("Interface : " + nif.getName());
        System.out.println("Running...");
        System.out.println();

        PacketListener listener = packet -> {

            IpV4Packet ipv4 = packet.get(IpV4Packet.class);
            IpV6Packet ipv6 = packet.get(IpV6Packet.class);
            TcpPacket tcp = packet.get(TcpPacket.class);

            // Ignore non-TCP packets
            if (tcp == null) {
                return;
            }

            String srcIP;
            String dstIP;

            if (ipv4 != null) {

                srcIP = ipv4.getHeader()
                        .getSrcAddr()
                        .getHostAddress();

                dstIP = ipv4.getHeader()
                        .getDstAddr()
                        .getHostAddress();

            } else if (ipv6 != null) {

                srcIP = ipv6.getHeader()
                        .getSrcAddr()
                        .getHostAddress();

                dstIP = ipv6.getHeader()
                        .getDstAddr()
                        .getHostAddress();

            } else {
                return;
            }

            int srcPort = tcp.getHeader()
                    .getSrcPort()
                    .valueAsInt();

            int dstPort = tcp.getHeader()
                    .getDstPort()
                    .valueAsInt();

            boolean syn = tcp.getHeader().getSyn();
            boolean ack = tcp.getHeader().getAck();

            System.out.println("------------------------------");
            System.out.println("TCP PACKET");
            System.out.println(
                    srcIP + ":" + srcPort
                            + "  -->  "
                            + dstIP + ":" + dstPort
            );
            System.out.println("SYN=" + syn + " ACK=" + ack);

            /*
             * SYN Flood Detection
             * SYN = true
             * ACK = false
             * Means a new TCP connection attempt
             */

            if (syn && !ack) {

                boolean flood = synFloodDetector.detect(srcIP);

                if (flood) {

                    System.out.println();
                    System.out.println("==============================");
                    System.out.println("🚨 POSSIBLE SYN FLOOD");
                    System.out.println("==============================");
                    System.out.println("Source IP : " + srcIP);
                    System.out.println("Action    : BLOCKED for 5 minutes");
                    System.out.println("==============================");

                    // Block attacker IP
                    BanManager.ban(srcIP);

                    // Log event to SQLite
                    EventLogger.log(
                            srcIP,
                            "BLOCKED",
                            "SYN flood"
                    );

                } else {

                    System.out.println("SYN PACKET DETECTED");
                }
            }
        };

        handle.loop(-1, listener);

        handle.close();
    }
}
