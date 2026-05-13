package rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.Scanner;

/**
 * RmiDemoClient — Klient RMI për testimin e shërbimeve RMI.
 * Ekzekuto PASI të ketë nisur ChatServer.
 *
 * Run Configuration IntelliJ:
 *   Main class: rmi.RmiDemoClient
 *   (pa VM options — nuk perdor JavaFX)
 *
 * Tregon si funksionon RMI:
 *   - Lookup në RMI Registry
 *   - Thirrje metodash Remote (si thirrje normale Java)
 *   - Komunikim pa socket manual
 */
public class RmiDemoClient {

    public static void main(String[] args) throws Exception {

        System.out.println("=== RMI Demo Client ===");
        System.out.println("Duke u lidhur me RMI Registry localhost:1099...\n");

        // Gjej Registry
        Registry registry = LocateRegistry.getRegistry("localhost", 1099);

        // Merr referencën e shërbimit Remote
        ChatRmiService service = (ChatRmiService) registry.lookup("ChatService");

        System.out.println("✅ U lidh me shërbimin RMI!\n");

        Scanner sc = new Scanner(System.in);
        boolean run = true;

        while (run) {
            System.out.println("""
                    ── Menu RMI ──────────────────
                    1) Info serveri
                    2) Lista e dhomave
                    3) Klientët e dhomës
                    4) Dërgo mesazh (RMI)
                    5) Historiku i dhomës
                    0) Dil
                    ──────────────────────────────
                    Zgjedh:""");

            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> {
                    String info = service.getServerInfo();
                    System.out.println("ℹ Server: " + info + "\n");
                }
                case "2" -> {
                    List<String> rooms = service.getRooms();
                    System.out.println("📋 Dhomat (" + rooms.size() + "):");
                    rooms.forEach(r -> System.out.println("   • " + r));
                    System.out.println();
                }
                case "3" -> {
                    System.out.print("Emri i dhomës: ");
                    String room = sc.nextLine().trim();
                    List<String> users = service.getUsersInRoom(room);
                    if (users.isEmpty()) System.out.println("Asnjë klient ose dhoma nuk ekziston.\n");
                    else {
                        System.out.println("👥 Klientët në '" + room + "':");
                        users.forEach(u -> System.out.println("   • " + u));
                        System.out.println();
                    }
                }
                case "4" -> {
                    System.out.print("Dhoma: ");
                    String room = sc.nextLine().trim();
                    System.out.print("Nick-u juaj: ");
                    String nick = sc.nextLine().trim();
                    System.out.print("Mesazhi: ");
                    String msg = sc.nextLine().trim();
                    String result = service.sendMessage(room, nick, msg);
                    System.out.println("→ " + result + "\n");
                }
                case "5" -> {
                    System.out.print("Emri i dhomës: ");
                    String room = sc.nextLine().trim();
                    List<String> history = service.getRoomHistory(room);
                    if (history.isEmpty()) System.out.println("Nuk ka histori.\n");
                    else {
                        System.out.println("📜 Historiku i '" + room + "' (" + history.size() + " msg):");
                        history.forEach(m -> {
                            // Format: MSG:dhoma:nick:tekst
                            String[] p = m.split(":", 4);
                            if (p.length == 4) System.out.println("   [" + p[2] + "]: " + p[3]);
                        });
                        System.out.println();
                    }
                }
                case "0" -> run = false;
                default -> System.out.println("Zgjedhje e pavlefshme.\n");
            }
        }

        System.out.println("Mirupafshim!");
    }
}
