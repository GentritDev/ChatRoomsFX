package rmi;

import server.ChatRoom;
import server.RoomManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

/**
 * ChatRmiServiceImpl — Implementimi i interfacës Remote.
 * Trashëgon UnicastRemoteObject për eksportim automatik.
 * Akseson RoomManager (të njëjtin me Socket serverin).
 */
public class ChatRmiServiceImpl extends UnicastRemoteObject
        implements ChatRmiService {

    private final RoomManager rooms;
    private final long        startTime = System.currentTimeMillis();

    public ChatRmiServiceImpl(RoomManager rooms) throws RemoteException {
        super(); // eksporton objektin automatikisht
        this.rooms = rooms;
    }

    @Override
    public List<String> getRooms() throws RemoteException {
        return rooms.getRoomSummaries();
    }

    @Override
    public List<String> getUsersInRoom(String roomName) throws RemoteException {
        ChatRoom room = rooms.getRoom(roomName);
        if (room == null) return new ArrayList<>();
        return room.getUserNames();
    }

    @Override
    public String sendMessage(String roomName, String nickname, String message)
            throws RemoteException {
        ChatRoom room = rooms.getRoom(roomName);
        if (room == null)
            return "ERROR: Dhoma '" + roomName + "' nuk ekziston.";
        if (nickname == null || nickname.isBlank())
            return "ERROR: Nickname i pavlefshëm.";
        if (message == null || message.isBlank())
            return "ERROR: Mesazhi nuk mund të jetë bosh.";

        String formatted = "MSG:" + room.getName() + ":[RMI]" + nickname + ":" + message;
        room.broadcast(formatted, null);
        return "OK: Mesazhi u dërgua te " + room.getUserCount() + " klientë.";
    }

    @Override
    public List<String> getRoomHistory(String roomName) throws RemoteException {
        ChatRoom room = rooms.getRoom(roomName);
        if (room == null) return new ArrayList<>();
        return room.getHistoryCopy();
    }

    @Override
    public String getServerInfo() throws RemoteException {
        long upSec = (System.currentTimeMillis() - startTime) / 1000;
        return String.format(
                "ChatServer | Dhoma: %d | Uptime: %02d:%02d:%02d",
                rooms.count(), upSec/3600, (upSec%3600)/60, upSec%60
        );
    }
}
