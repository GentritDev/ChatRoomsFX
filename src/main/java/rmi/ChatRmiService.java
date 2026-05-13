package rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * ChatRmiService — Interfaca Remote e shërbimit RMI.
 *
 * Klientët RMI mund të:
 *   1) marrin listën e dhomave
 *   2) marrin klientët e një dhome
 *   3) dërgojnë mesazh në dhomë (pa u lidhur me Socket)
 *   4) marrin historikun e mesazheve
 *
 * Çdo metodë hedh RemoteException (kerkese e RMI).
 */
public interface ChatRmiService extends Remote {

    /** Ktheh listën e dhomave: "Gjeneral(3)", "Tech(1)" */
    List<String> getRooms() throws RemoteException;

    /** Ktheh emrat e klientëve të dhomës, ose listë bosh. */
    List<String> getUsersInRoom(String roomName) throws RemoteException;

    /**
     * Dërgon mesazh drejtpërdrejt nëpërmjet RMI (pa Socket).
     * @return "OK" ose mesazh gabimi
     */
    String sendMessage(String roomName, String nickname, String message)
            throws RemoteException;

    /** Ktheh historikun e fundit (max 50 msg) të dhomës. */
    List<String> getRoomHistory(String roomName) throws RemoteException;

    /** Ktheh info të serverit (uptime, nr. dhomave). */
    String getServerInfo() throws RemoteException;
}
