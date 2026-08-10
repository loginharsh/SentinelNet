package com.sentinelnet.logging;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;

public class EventLogger {

    private static final String DB = "jdbc:sqlite:sentinelnet.db";

    static {

        try (Connection c = DriverManager.getConnection(DB);
             Statement s = c.createStatement()) {

            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS events (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "time TEXT," +
                "ip TEXT," +
                "action TEXT," +
                "reason TEXT)"
            );

            System.out.println("[DB READY]");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    public static void log(String ip, String action, String reason) {

        try (Connection c = DriverManager.getConnection(DB);
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO events(time, ip, action, reason) VALUES(?,?,?,?)")) {

            ps.setString(1, LocalDateTime.now().toString());
            ps.setString(2, ip);
            ps.setString(3, action);
            ps.setString(4, reason);

            ps.executeUpdate();

            System.out.println("[LOGGED] " + action + " - " + ip);

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}
