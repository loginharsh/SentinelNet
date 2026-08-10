package com.sentinelnet.firewall;

public class FirewallEnforcer {

    public static void blockIp(String ip) {

        try {

            String[] cmd = {
                "sudo",
                "iptables",
                "-A",
                "INPUT",
                "-s",
                ip,
                "-j",
                "DROP"
            };

            Process p = Runtime.getRuntime().exec(cmd);

            p.waitFor();

            System.out.println("[BLOCKED] " + ip);

        } catch (Exception e) {

            System.out.println("[ERROR] Failed to block " + ip);

            e.printStackTrace();
        }
    }

    public static void unblockIp(String ip) {

        try {

            String[] cmd = {
                "sudo",
                "iptables",
                "-D",
                "INPUT",
                "-s",
                ip,
                "-j",
                "DROP"
            };

            Process p = Runtime.getRuntime().exec(cmd);

            p.waitFor();

            System.out.println("[UNBLOCKED] " + ip);

        } catch (Exception e) {

            System.out.println("[ERROR] Failed to unblock " + ip);

            e.printStackTrace();
        }
    }
}
