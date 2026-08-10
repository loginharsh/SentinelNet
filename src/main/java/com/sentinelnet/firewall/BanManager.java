package com.sentinelnet.firewall;

import java.util.HashSet;
import java.util.Set;

public class BanManager {

    private static final Set<String> banned = new HashSet<>();

    private static final long BAN_TIME = 5 * 60 * 1000; // 5 minutes

    public static void ban(String ip) {

        if (banned.contains(ip)) {
            return;
        }

        banned.add(ip);

        FirewallEnforcer.blockIp(ip);

        System.out.println("[BAN] " + ip + " for 5 minutes");

        new Thread(() -> {

            try {

                Thread.sleep(BAN_TIME);

                FirewallEnforcer.unblockIp(ip);

                banned.remove(ip);

                System.out.println("[BAN EXPIRED] " + ip);

            } catch (InterruptedException e) {

                e.printStackTrace();
            }

        }).start();
    }

    public static Set<String> getBlockedIps() {
        return banned;
    }
}
