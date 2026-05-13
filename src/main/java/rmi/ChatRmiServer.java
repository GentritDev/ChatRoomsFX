package rmi;

import server.RoomManager;
import server.ServerLogger;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * ChatRmiServer — Nis RMI Registry dhe regjistron shërbimin.
 * Thirret nga ChatServer.main() në thread të veçantë.
 *
 * Port RMI: 1099 (default Java RMI)
 * Emri i shërbimit: "ChatService"
 *
 * Testimi me RMI client:
 *   Registry reg = LocateRegistry.getRegistry("localhost", 1099);
 *   ChatRmiService svc = (ChatRmiService) reg.lookup("ChatService");
 *   System.out.println(svc.getServerInfo());
 *   System.out.println(svc.getRooms());
 */
public class ChatRmiServer {

    public static final int    RMI_PORT    = 1099;
    public static final String SERVICE_NAME = "ChatService";

    public static void start(RoomManager rooms, ServerLogger logger) {
        try {
            // Krijo dhe eksporto implementimin
            ChatRmiServiceImpl impl = new ChatRmiServiceImpl(rooms);

            // Nis Registry në portën 1099
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);

            // Regjistro shërbimin me emrin "ChatService"
            registry.rebind(SERVICE_NAME, impl);

            logger.log("=== RMI Server nisur ne port " + RMI_PORT
                    + " | Sherbimi: " + SERVICE_NAME + " ===");

        } catch (Exception e) {
            logger.log("RMI nuk nisi: " + e.getMessage());
        }
    }
}
