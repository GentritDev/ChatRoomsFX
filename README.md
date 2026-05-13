
# 💬 ChatApp — Chat Rooms me Socket + RMI + JavaFX

##  Struktura e Plotë

```
ChatApp/
├── src/main/java/
│   │
│   ├── server/                         ← SERVERI SOCKET
│   │   ├── ChatServer.java             Main: nis Socket(5555) + RMI(1099)
│   │   ├── ClientHandler.java          Thread i pavarur per çdo klient
│   │   ├── ChatRoom.java               Modeli i dhomës, broadcast, historiku
│   │   ├── RoomManager.java            ConcurrentHashMap<name, ChatRoom>
│   │   └── ServerLogger.java           Singleton → server.log
│   │
│   ├── rmi/                            ← SHTESA RMI
│   │   ├── ChatRmiService.java         Remote Interface (getRooms, sendMessage...)
│   │   ├── ChatRmiServiceImpl.java     Implementimi (extends UnicastRemoteObject)
│   │   ├── ChatRmiServer.java          Nis Registry:1099, regjistron "ChatService"
│   │   └── RmiDemoClient.java          Klient demo RMI (menu interaktive)
│   │
│   └── client/                         ← KLIENTI JavaFX (pa FXML!)
│       ├── ChatClientApp.java          Entry point: ndërton Stage, lidhë panelet
│       ├── AppController.java          I gjithë logjika + state i aplikacionit
│       ├── ServerConnection.java       Socket I/O në thread daemon
│       └── ui/
│           ├── ConnectPanel.java       Login screen (VBox)
│           ├── SidebarPanel.java       Dhomat + Klientët (VBox)
│           ├── ChatPanel.java          Zona e mesazheve + input (VBox)
│           └── MessageBubble.java      Komponent mesazhi (HBox)
│
├── pom.xml                             Maven (javafx-controls, pa javafx-fxml)
└── README.md
```

---

##  Konfigurimi IntelliJ (hap pas hapi)

### Hapi 1 — Hap projektin
```
File → Open → zgjedh dosjen ChatApp/
Prit maven sync automatik
```

### Hapi 2 — Shto JavaFX library
```
File → Project Structure (Ctrl+Alt+Shift+S)
→ Libraries → [+] → Java
→ navigo te: C:\...\javafx-sdk-25.0.2\lib
→ OK → Apply
```

### Hapi 3 — Run Config: ChatServer
```
Run → Edit Configurations → [+] → Application
  Name:       ChatServer
  Main class: server.ChatServer
  Module:     ChatApp
  VM options: (BOSH — serveri nuk perdor JavaFX!)
→ Apply
```

### Hapi 4 — Run Config: ChatClient
```
Run → Edit Configurations → [+] → Application
  Name:        ChatClient
  Main class:  client.ChatClientApp
  Module:      ChatApp
  VM options:  --module-path "C:\Users\ADMIN\Downloads\openjfx-25.0.2_windows-x64_bin-sdk\javafx-sdk-25.0.2\lib" --add-modules javafx.controls
  ⚠ SHENIM: pa ",javafx.fxml" ne fund!
→ Apply
```

### Hapi 5 — Run Config: RmiDemoClient (opsional)
```
Run → Edit Configurations → [+] → Application
  Name:       RmiDemoClient
  Main class: rmi.RmiDemoClient
  Module:     ChatApp
  VM options: (BOSH)
→ Apply
```

---

##  Ekzekutimi

```
1. ▶ Run ChatServer
   Output: "ChatServer nisur ne port 5555"
           "RMI Server nisur ne port 1099"

2. ▶ Run ChatClient  (hap sa instanca të duash)
   → Shfaqet dritarja grafike
   → Shkruaj nick + localhost:5555 → Lidhu

3. (Opsional) ▶ Run RmiDemoClient
   → Menu interaktive për testim RMI
```

---

##  Protokolli Socket

| Client → Server | Shembull |
|---|---|
| `/nick Gentrit` | Ndrysho pseudonimin |
| `/create Politika` | Krijo dhomë të re |
| `/join Gjeneral` | Hyr në dhomë |
| `/send Tungjatjeta!` | Dërgo mesazh |
| `/list` | Lista dhomave |
| `/users` | Klientët e dhomës |
| `/leave` | Dil nga dhoma |
| `/quit` | Shkëput |

---

##  Shërbimet RMI

| Metoda | Çfarë bën |
|---|---|
| `getRooms()` | Lista e dhomave me nr. klientësh |
| `getUsersInRoom(room)` | Klientët e dhomës |
| `sendMessage(room, nick, msg)` | Dërgon mesazh pa socket |
| `getRoomHistory(room)` | Historiku (max 50 msg) |
| `getServerInfo()` | Uptime + statistika |

---

##  Testim me Telnet
```cmd
telnet localhost 5555
/nick Testi
/join Gjeneral
Tungjatjeta te gjitheve!
/list
/users
/create DhomaIme
/leave
/quit
```
