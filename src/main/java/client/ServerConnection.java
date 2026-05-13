package client;

import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;

/**
 * ServerConnection — Menaxhon lidhjen TCP me serverin.
 * Lexon mesazhe në thread daemon dhe i kalon te handler-i.
 */
public class ServerConnection {

    private final Socket         socket;
    private final PrintWriter    out;
    private final BufferedReader in;
    private final Consumer<String> onMessage;
    private volatile boolean     connected = true;

    public ServerConnection(String host, int port, Consumer<String> onMessage)
            throws IOException {
        this.socket    = new Socket(host, port);
        this.out       = new PrintWriter(
                new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())), true);
        this.in        = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.onMessage = onMessage;
    }

    /** Fillon thread-in daemon që lexon mesazhe nga serveri. */
    public void startReading() {
        Thread t = new Thread(() -> {
            try {
                String line;
                while (connected && (line = in.readLine()) != null)
                    onMessage.accept(line);
            } catch (IOException e) {
                if (connected) onMessage.accept("ERROR:Lidhja u nderpr: " + e.getMessage());
            } finally {
                connected = false;
                onMessage.accept("DISCONNECTED:");
            }
        }, "ServerReader-Thread");
        t.setDaemon(true);
        t.start();
    }

    public synchronized void send(String msg) {
        if (out != null && connected) out.println(msg);
    }

    public void disconnect() {
        connected = false;
        try { if (!socket.isClosed()) socket.close(); }
        catch (IOException ignored) {}
    }

    public boolean isConnected() { return connected; }
}
