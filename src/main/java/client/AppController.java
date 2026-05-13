package client;

import client.ui.ChatPanel;
import client.ui.ConnectPanel;
import client.ui.SidebarPanel;
import javafx.application.Platform;
import javafx.scene.layout.StackPane;

import java.io.IOException;

/**
 * AppController — Kontrollon tërë logjikën e aplikacionit.
 * Mbajt referencat e UI paneleve dhe të lidhjes me serverin.
 * UI panelet janë pasive — ky klasë i animon ato.
 */
public class AppController {

    // ── Referenca te paketat UI ────────────────────────────────
    private final StackPane   root;
    private ConnectPanel      connectPanel;
    private SidebarPanel      sidebarPanel;
    private ChatPanel         chatPanel;

    // ── State ─────────────────────────────────────────────────
    private ServerConnection  connection;
    private String            nickname    = "User";
    private String            currentRoom = null;

    public AppController(StackPane root) {
        this.root = root;
    }

    // ─────────────────────────────────────────────────────────
    //  LIDHJA
    // ─────────────────────────────────────────────────────────

    /** Thirret nga ConnectPanel kur klikohet "Lidhu". */
    public void connect(String host, int port, String nick) {
        this.nickname = nick.isBlank() ? "User" : nick;
        connectPanel.setStatus("Duke u lidhur...", false);
        connectPanel.setConnectDisabled(true);

        new Thread(() -> {
            try {
                connection = new ServerConnection(host, port, this::onServerMessage);
                connection.startReading();
                connection.send("/nick " + nickname);
                Platform.runLater(() -> {
                    showMain();
                    chatPanel.addSystem("✅ U lidh si " + nickname);
                });
            } catch (IOException e) {
                Platform.runLater(() -> {
                    connectPanel.setStatus("❌ " + e.getMessage(), true);
                    connectPanel.setConnectDisabled(false);
                });
            }
        }, "Connect-Thread").start();
    }

    /** Thirret nga butoni "Shkëput". */
    public void disconnect() {
        if (connection != null) {
            connection.send("/quit");
            connection.disconnect();
        }
        showConnect();
        clearAll();
    }

    // ─────────────────────────────────────────────────────────
    //  KOMANDAT — thirren nga UI panelet
    // ─────────────────────────────────────────────────────────

    public void createRoom(String name) {
        if (name.isBlank() || connection == null) return;
        connection.send("/create " + name.trim());
    }

    public void joinRoom(String roomSummary) {
        if (roomSummary == null || connection == null) return;
        String name = roomSummary.replaceAll("\\(\\d+\\)$", "").trim();
        connection.send("/join " + name);
    }

    public void leaveRoom() {
        if (connection != null) connection.send("/leave");
    }

    public void refreshRooms() {
        if (connection != null) connection.send("/list");
    }

    public void refreshUsers() {
        if (connection != null) connection.send("/users");
    }

    public void sendMessage(String text) {
        if (connection == null || !connection.isConnected()) return;
        if (text.isBlank()) return;
        if (currentRoom == null) {
            chatPanel.addSystem("⚠  Hyni ne dhome se pari (/join ose double-click).");
            return;
        }
        connection.send(text.startsWith("/") ? text : "/send " + text);
    }

    // ─────────────────────────────────────────────────────────
    //  TRAJTIMI I MESAZHEVE NGA SERVERI
    // ─────────────────────────────────────────────────────────

    private void onServerMessage(String raw) {
        Platform.runLater(() -> process(raw));
    }

    private void process(String raw) {
        if (raw == null || raw.isEmpty()) return;

        if (raw.startsWith("MSG:")) {
            String[] p = raw.split(":", 4);
            if (p.length == 4)
                chatPanel.addBubble(p[2], p[3], p[2].equals(nickname));

        } else if (raw.startsWith("INFO:")) {
            chatPanel.addSystem(raw.substring(5));

        } else if (raw.startsWith("ERROR:")) {
            chatPanel.addError(raw.substring(6));

        } else if (raw.startsWith("ROOMLIST:")) {
            String list = raw.substring(9);
            sidebarPanel.setRooms(list.isEmpty() ? new String[0] : list.split(","));

        } else if (raw.startsWith("USERLIST:")) {
            String list = raw.substring(9);
            sidebarPanel.setUsers(list.isEmpty() ? new String[0] : list.split(","));

        } else if (raw.startsWith("JOINED:")) {
            currentRoom = raw.substring(7);
            chatPanel.setRoomLabel("📍  Dhoma: " + currentRoom);
            chatPanel.setInputEnabled(true);
            connection.send("/users");

        } else if (raw.startsWith("CREATED:")) {
            chatPanel.addSystem("✅ Dhoma u krijua: " + raw.substring(8));
            connection.send("/list");

        } else if (raw.startsWith("LEFT:")) {
            currentRoom = null;
            chatPanel.setRoomLabel("📍  Asnje dhome e zgjedhur");
            chatPanel.setInputEnabled(false);
            sidebarPanel.clearUsers();

        } else if (raw.startsWith("DISCONNECTED:")) {
            chatPanel.addSystem("🔴 Lidhja u nderpre.");
            showConnect();
            clearAll();
        }
    }

    // ─────────────────────────────────────────────────────────
    //  NAVIGIMI I PANELEVE
    // ─────────────────────────────────────────────────────────

    public void setConnectPanel(ConnectPanel p)   { this.connectPanel = p; }
    public void setSidebarPanel(SidebarPanel p)   { this.sidebarPanel = p; }
    public void setChatPanel(ChatPanel p)         { this.chatPanel    = p; }

    private void showMain() {
        root.getChildren().forEach(n -> { n.setVisible(false); n.setManaged(false); });
        // mainPanel është index 1 (shtuar pas connectPanel)
        if (root.getChildren().size() > 1) {
            root.getChildren().get(1).setVisible(true);
            root.getChildren().get(1).setManaged(true);
        }
    }

    private void showConnect() {
        root.getChildren().forEach(n -> { n.setVisible(false); n.setManaged(false); });
        if (!root.getChildren().isEmpty()) {
            root.getChildren().get(0).setVisible(true);
            root.getChildren().get(0).setManaged(true);
        }
        connectPanel.setConnectDisabled(false);
        connectPanel.setStatus("", false);
    }

    private void clearAll() {
        currentRoom = null;
        if (chatPanel  != null) chatPanel.clear();
        if (sidebarPanel != null) sidebarPanel.clearAll();
    }

    public void shutdown() {
        if (connection != null && connection.isConnected()) {
            connection.send("/quit");
            connection.disconnect();
        }
    }
}
