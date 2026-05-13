package server;

import rmi.ChatRmiServer;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * ChatServer — Serveri kryesor.
 * Nis:
 *   1) Socket server ne port 5555 (komunikim kryesor)
 *   2) RMI server ne port 1099  (sherbime te shtuara)
 *
 * Run Configuration IntelliJ:
 *   Main class: server.ChatServer
 *   (nuk ka nevoje per VM options — serveri nuk perdor JavaFX)
 */
public class ChatServer {

    public static final int    SOCKET_PORT = 5555;
    public static final int    MAX_CLIENTS = 100;

    private final ServerSocket    serverSocket;
    private final RoomManager     roomManager;
    private final ServerLogger    logger;
    private final ExecutorService pool;
    private volatile boolean      running = true;

    public ChatServer() throws IOException {
        serverSocket = new ServerSocket(SOCKET_PORT);
        roomManager  = new RoomManager();
        logger       = ServerLogger.getInstance();
        pool         = Executors.newFixedThreadPool(MAX_CLIENTS);
    }

    public void start() {
        logger.log("=== ChatServer nisur ne port " + SOCKET_PORT + " ===");

        // Dhomat default
        roomManager.createRoom("Gjeneral");
        roomManager.createRoom("Teknologji");
        roomManager.createRoom("Random");
        logger.log("Dhomat default: Gjeneral, Teknologji, Random");

        // Nis RMI server ne thread te vecante
        new Thread(() -> ChatRmiServer.start(roomManager, logger),
                "RMI-Server-Thread").start();

        printBanner();

        while (running) {
            try {
                Socket client = serverSocket.accept();
                logger.log("Lidhje nga: " + client.getInetAddress() + ":" + client.getPort());
                pool.execute(new ClientHandler(client, roomManager, logger));
            } catch (IOException e) {
                if (running) logger.log("Gabim accept: " + e.getMessage());
            }
        }
    }

    public void stop() {
        running = false;
        pool.shutdown();
        try {
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) pool.shutdownNow();
            serverSocket.close();
        } catch (IOException | InterruptedException e) {
            pool.shutdownNow();
        }
        logger.close();
    }

    private void printBanner() {
        System.out.println("""
                
                ╔══════════════════════════════════════════╗
                ║       💬  ChatApp Server v1.0            ║
                ║  Socket: port 5555  |  Max: 100 klientë  ║
                ║  RMI:    port 1099  |  3 dhoma default   ║
                ╚══════════════════════════════════════════╝
                  Duke pritur lidhje...
                """);
    }

    public static void main(String[] args) {
        try {
            ChatServer srv = new ChatServer();
            Runtime.getRuntime().addShutdownHook(new Thread(srv::stop));
            srv.start();
        } catch (IOException e) {
            System.err.println("Serveri nuk nisi: " + e.getMessage());
            System.exit(1);
        }
    }
}
