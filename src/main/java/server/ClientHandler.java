package server;

import java.io.*;
import java.net.Socket;

/**
 * ClientHandler — Ekzekutohet si thread i pavarur për çdo klient TCP.
 *
 * Protokolli Client → Server:
 *   /nick <emri>      — pseudonimi
 *   /create <dhoma>   — krijo + hyr
 *   /join <dhoma>     — hyr në dhomë
 *   /leave            — dil nga dhoma
 *   /list             — lista dhomave
 *   /users            — klientët e dhomës
 *   /send <msg>       — dërgo mesazh (ose shkruaj direkt)
 *   /quit             — shkëput
 *
 * Protokolli Server → Client:
 *   MSG:dhoma:nick:tekst  | INFO:tekst | ERROR:tekst
 *   ROOMLIST:d1,d2        | USERLIST:u1,u2
 *   JOINED:dhoma          | CREATED:dhoma | LEFT:
 */
public class ClientHandler implements Runnable {

    private final Socket       socket;
    private final RoomManager  rooms;
    private final ServerLogger logger;

    private PrintWriter  out;
    private BufferedReader in;

    private String   nickname;
    private ChatRoom currentRoom;
    private volatile boolean running = true;

    public ClientHandler(Socket socket, RoomManager rooms, ServerLogger logger) {
        this.socket   = socket;
        this.rooms    = rooms;
        this.logger   = logger;
        this.nickname = "User#" + socket.getPort();
    }

    // ─────────────────────────────────────────────────────────
    @Override
    public void run() {
        try {
            out = new PrintWriter(new BufferedWriter(
                    new OutputStreamWriter(socket.getOutputStream())), true);
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            send("INFO:Mire se vini! Pseudonimi: " + nickname);
            send("INFO:Komandat: /nick /create /join /list /users /leave /quit");
            sendRoomList();

            String line;
            while (running && (line = in.readLine()) != null) {
                handleInput(line.trim());
            }
        } catch (IOException e) {
            if (running) logger.log("Lidhja humbi per " + nickname);
        } finally {
            cleanup();
        }
    }

    // ─────────────────────────────────────────────────────────
    private void handleInput(String input) {
        if (input.isEmpty()) return;

        if      (input.startsWith("/nick "))   cmdNick(input.substring(6).trim());
        else if (input.startsWith("/create ")) cmdCreate(input.substring(8).trim());
        else if (input.startsWith("/join "))   cmdJoin(input.substring(6).trim());
        else if (input.equals("/leave"))       cmdLeave();
        else if (input.equals("/list"))        sendRoomList();
        else if (input.equals("/users"))       sendUserList();
        else if (input.equals("/quit"))        running = false;
        else if (input.startsWith("/send "))   cmdSend(input.substring(6));
        else if (!input.startsWith("/"))       cmdSend(input);
        else send("ERROR:Komande e panjohur: " + input);
    }

    // ─────────────────────────────────────────────────────────
    private void cmdNick(String newNick) {
        if (newNick.isEmpty() || newNick.contains(":") || newNick.contains(",")) {
            send("ERROR:Nick i pavlefshem."); return;
        }
        String old = nickname;
        nickname = newNick;
        send("INFO:Nick ndryshoi ne: " + nickname);
        if (currentRoom != null)
            currentRoom.broadcast("INFO:" + old + " tani eshte " + nickname, this);
        logger.log(old + " -> nick: " + nickname);
    }

    private void cmdCreate(String name) {
        if (name.isEmpty()) { send("ERROR:Emri i dhomes nuk mund te jete bosh."); return; }
        ChatRoom room = rooms.createRoom(name);
        if (room == null) { send("ERROR:Dhoma '" + name + "' ekziston. Perdor /join."); return; }
        send("CREATED:" + name);
        logger.log(nickname + " krijoi dhomen: " + name);
        cmdJoin(name);
    }

    private void cmdJoin(String name) {
        ChatRoom room = rooms.getRoom(name);
        if (room == null) { send("ERROR:Dhoma '" + name + "' nuk ekziston."); return; }

        if (currentRoom != null) {
            currentRoom.removeClient(this);
            currentRoom.broadcast("INFO:" + nickname + " u largua.", this);
        }
        currentRoom = room;
        currentRoom.addClient(this);
        send("JOINED:" + room.getName());
        room.sendHistoryTo(this);                            // <-- veçori: historiku
        currentRoom.broadcast("INFO:" + nickname + " u bashkua.", this);
        logger.log(nickname + " -> dhoma: " + name);
    }

    private void cmdLeave() {
        if (currentRoom == null) { send("ERROR:Nuk jeni ne asnje dhome."); return; }
        currentRoom.removeClient(this);
        currentRoom.broadcast("INFO:" + nickname + " doli.", this);
        logger.log(nickname + " doli nga: " + currentRoom.getName());
        currentRoom = null;
        send("LEFT:");
    }

    private void cmdSend(String msg) {
        if (currentRoom == null) { send("ERROR:Hyni ne dhome se pari."); return; }
        if (msg.trim().isEmpty()) return;
        String formatted = "MSG:" + currentRoom.getName() + ":" + nickname + ":" + msg;
        currentRoom.broadcast(formatted, null);
        logger.log("[" + currentRoom.getName() + "] " + nickname + ": " + msg);
    }

    // ─────────────────────────────────────────────────────────
    private void sendRoomList() {
        send("ROOMLIST:" + String.join(",", rooms.getRoomSummaries()));
    }

    private void sendUserList() {
        if (currentRoom == null) { send("ERROR:Duhet te jeni ne dhome."); return; }
        send("USERLIST:" + String.join(",", currentRoom.getUserNames()));
    }

    public synchronized void send(String msg) {
        if (out != null && !socket.isClosed()) out.println(msg);
    }

    private void cleanup() {
        running = false;
        try {
            if (currentRoom != null) {
                currentRoom.removeClient(this);
                currentRoom.broadcast("INFO:" + nickname + " u shkepol.", this);
            }
            logger.log(nickname + " shkepol.");
            if (!socket.isClosed()) socket.close();
        } catch (IOException ignored) {}
    }

    public String   getNickname()    { return nickname; }
    public ChatRoom getCurrentRoom() { return currentRoom; }
}
