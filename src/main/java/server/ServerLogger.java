package server;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ServerLogger — Singleton për logimin e aktiviteteve.
 * Shkruan njëkohësisht në konsolë dhe në "server.log".
 */
public class ServerLogger {

    private static ServerLogger instance;
    private PrintWriter fileWriter;
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private ServerLogger() {
        try {
            fileWriter = new PrintWriter(new BufferedWriter(
                    new FileWriter("server.log", true)));
            log("=== Server Session Started ===");
        } catch (IOException e) {
            System.err.println("[Logger] Nuk hapet log file: " + e.getMessage());
        }
    }

    public static synchronized ServerLogger getInstance() {
        if (instance == null) instance = new ServerLogger();
        return instance;
    }

    public synchronized void log(String message) {
        String entry = "[" + sdf.format(new Date()) + "] " + message;
        System.out.println(entry);
        if (fileWriter != null) {
            fileWriter.println(entry);
            fileWriter.flush();
        }
    }

    public synchronized void close() {
        log("=== Server Session Ended ===");
        if (fileWriter != null) fileWriter.close();
    }
}
