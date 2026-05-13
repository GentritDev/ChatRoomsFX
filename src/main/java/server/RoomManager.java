package server;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RoomManager — Menaxhon të gjitha dhomat me ConcurrentHashMap.
 * Shpërndarë midis ServerSocket thread-it dhe RMI thread-eve.
 */
public class RoomManager {

    private final ConcurrentHashMap<String, ChatRoom> rooms = new ConcurrentHashMap<>();

    /** Krijon dhomë të re; ktheh null nëse ekziston tashmë. */
    public synchronized ChatRoom createRoom(String name) {
        String key = name.toLowerCase();
        if (rooms.containsKey(key)) return null;
        ChatRoom room = new ChatRoom(name);
        rooms.put(key, room);
        return room;
    }

    public ChatRoom getRoom(String name) {
        return rooms.get(name.toLowerCase());
    }

    public boolean exists(String name) {
        return rooms.containsKey(name.toLowerCase());
    }

    /** Ktheh listë "Emri(count)" për shfaqje. */
    public List<String> getRoomSummaries() {
        List<String> list = new ArrayList<>();
        for (ChatRoom r : rooms.values())
            list.add(r.getName() + "(" + r.getUserCount() + ")");
        return list;
    }

    public int count() { return rooms.size(); }
}
