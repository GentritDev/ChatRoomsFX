# 💬 ChatApp — Sistemi i Dhomave të Chat-it
**Programim i distribum | Universiteti i Prishtinës**

---

##  Konfigurimi i Shpejtë në IntelliJ IDEA

### 1. Hapat e parë
```
File → Open → zgjedh dosjen ChatApp/
```

### 2. Shto JavaFX SDK
```
File → Project Structure → Libraries → "+" → Java
→ zgjedh /rruga/deri/javafx-sdk-21/lib
```

### 3. Konfiguro Run Configurations

**Për Serverin:**
```
Run → Edit Configurations → "+" → Application
Name:       ChatServer
Main class: server.ChatServer
Module:     ChatApp
```

**Për Klientin:**
```
Run → Edit Configurations → "+" → Application
Name:        ChatClient
Main class:  client.ChatClientApp
VM options:  --module-path "C:\javafx-sdk\lib" --add-modules javafx.controls,javafx.fxml
```

### 4. Ekzekutimi
1. Nis **ChatServer** (prisni mesazhin: "ChatServer nisur në port 5555")
2. Nis **ChatClient** — mund të hapësh disa instanca klienti
3. Lidhu me `localhost:5555` dhe nick-un tënd
4. Hyr në dhomë me butonin "Hyr" ose double-click

---

##  Testimi i Shpejtë me Telnet
```bash
telnet localhost 5555
/nick Testi
/join Gjeneral
/send Përshëndetje të gjithëve!
/list
/users
/create DhomaIme
/leave
/quit
```

---

##  Struktura e Projektit
```
ChatApp/
├── src/main/java/
│   ├── server/
│   │   ├── ChatServer.java       ← Main server (port 5555)
│   │   ├── ClientHandler.java    ← Thread per klient
│   │   ├── ChatRoom.java         ← Modeli i dhomës
│   │   ├── RoomManager.java      ← Menaxheri i dhomave
│   │   └── ServerLogger.java     ← Singleton logger
│   └── client/
│       ├── ChatClientApp.java    ← JavaFX entry point
│       ├── ChatClientController  ← Controller JavaFX
│       ├── ChatClient.fxml       ← UI layout
│       └── ServerConnection.java ← Lidhja TCP
├── .run/
│   ├── ChatServer.run.xml
│   └── ChatClient.run.xml
└── pom.xml
```

---

##  Protokolli i Komunikimit

| Komandë (Client→Server) | Përshkrim                  |
|-------------------------|----------------------------|
| `/nick <emri>`          | Ndrysho pseudonimin        |
| `/create <dhoma>`       | Krijo dhomë të re          |
| `/join <dhoma>`         | Hyr në dhomë ekzistuese    |
| `/leave`                | Dil nga dhoma aktuale      |
| `/list`                 | Listë e dhomave            |
| `/users`                | Klientët e dhomës aktuale  |
| `/send <mesazh>`        | Dërgoi mesazh dhomës       |
| `/quit`                 | Shkëput lidhjen            |

| Përgjigje (Server→Client) | Kuptimi                    |
|---------------------------|----------------------------|
| `MSG:dhoma:nick:tekst`    | Mesazh chati               |
| `INFO:tekst`              | Mesazh informativ          |
| `ERROR:tekst`             | Mesazh gabimi              |
| `ROOMLIST:d1,d2,...`      | Lista e dhomave            |
| `USERLIST:u1,u2,...`      | Lista e klientëve          |
| `JOINED:dhoma`            | Konfirmim bashkimi         |
| `CREATED:dhoma`           | Dhoma u krijua             |
| `LEFT:`                   | U largua nga dhoma         |
