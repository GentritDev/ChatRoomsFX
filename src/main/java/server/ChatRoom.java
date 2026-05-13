package server;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * ChatRoom — Modeli i dhomës së chat-it.
 * CopyOnWriteArrayList siguron akses thread-safe pa synchronized manual.
 */
public class ChatRoom {

    private final String name;
    private final CopyOnWriteArrayList<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private final List<String> history = new ArrayList<>();
    private static final int MAX_HISTORY = 50;

    public ChatRoom(String name) {
        this.name = name;
    }

    public void addClient(ClientHandler c)    { clients.add(c); }
    public void removeClient(ClientHandler c) { clients.remove(c); }

    /**
     * Transmeton mesazhin te të gjithë klientët e dhomës.
     * @param message  mesazhi i formatuar (p.sh. "MSG:dhoma:nick:tekst")
     * @param exclude  null = dërgoje edhe dërguesit; ose klienti për ta skaluar
     */
    public void broadcast(String message, ClientHandler exclude) {
        for (ClientHandler c : clients) {
            if (c != exclude) c.send(message);
        }
        saveHistory(message);
    }

    /** Dërgon historikun e fundit te klienti i ri (veçori shtesë). */
    public void sendHistoryTo(ClientHandler c) {
        synchronized (history) {
            if (history.isEmpty()) return;
            c.send("INFO:--- Historiku i dhomës (" + history.size() + " mesazhe) ---");
            for (String msg : history) c.send(msg);
            c.send("INFO:--- Fund i historikut ---");
        }
    }

    private void saveHistory(String msg) {
        if (!msg.startsWith("MSG:")) return;
        synchronized (history) {
            if (history.size() >= MAX_HISTORY) history.remove(0);
            history.add(msg);
        }
    }

    public List<String> getUserNames() {
        List<String> names = new ArrayList<>();
        for (ClientHandler c : clients) names.add(c.getNickname());
        return names;
    }

    // Getters
    public String getName()    { return name; }
    public int getUserCount()  { return clients.size(); }

    /** Ktheh kopje të historikut (për RMI). */
    public synchronized List<String> getHistoryCopy() {
        return new ArrayList<>(history);
    }
}
