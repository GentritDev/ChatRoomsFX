package client.ui;

import client.AppController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * SidebarPanel — Sidebar me listën e dhomave dhe klientëve.
 * Komunikon me AppController për të dërguar komandat.
 */
public class SidebarPanel extends VBox {

    private final ListView<String> roomList;
    private final ListView<String> userList;
    private final TextField        newRoomField;

    public SidebarPanel(AppController ctrl) {
        setPrefWidth(215);
        setMinWidth(185);
        setStyle("-fx-background-color:#ECEFF1; " +
                "-fx-border-color:#CFD8DC; -fx-border-width:0 1 0 0;");

        // ══ DHOMAT ══════════════════════════════════════════
        VBox roomSection = new VBox(7);
        roomSection.setPadding(new Insets(14, 10, 10, 10));

        Label roomTitle = sectionHeader("🏠  DHOMAT");

        roomList = new ListView<>();
        roomList.setPrefHeight(165);
        roomList.setStyle("-fx-background-radius:6; -fx-font-size:12;");
        // Double-click → hyr
        roomList.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) ctrl.joinRoom(roomList.getSelectionModel().getSelectedItem());
        });

        // Krijiim dhome
        newRoomField = new TextField();
        newRoomField.setPromptText("Emri i dhomës...");
        newRoomField.setStyle("-fx-background-radius:6; -fx-padding:5 8;");
        newRoomField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) submitCreate(ctrl);
        });

        Button createBtn = iconBtn("+", "#43A047");
        createBtn.setOnAction(e -> submitCreate(ctrl));

        HBox createRow = new HBox(6, newRoomField, createBtn);
        HBox.setHgrow(newRoomField, Priority.ALWAYS);

        // Hyr / Rifresko / Dil
        Button joinBtn    = sideBtn("Hyr",  "#1565C0");
        Button refreshBtn = sideBtn("⟳",    "#78909C");
        Button leaveBtn   = sideBtn("Dil",  "#EF5350");
        joinBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(joinBtn, Priority.ALWAYS);

        joinBtn.setOnAction(e    -> ctrl.joinRoom(roomList.getSelectionModel().getSelectedItem()));
        refreshBtn.setOnAction(e -> ctrl.refreshRooms());
        leaveBtn.setOnAction(e   -> ctrl.leaveRoom());

        HBox btnRow = new HBox(5, joinBtn, refreshBtn, leaveBtn);
        roomSection.getChildren().addAll(roomTitle, roomList, createRow, btnRow);

        Separator sep = new Separator();
        sep.setPadding(new Insets(4, 0, 4, 0));

        // ══ KLIENTËT ════════════════════════════════════════
        VBox userSection = new VBox(7);
        userSection.setPadding(new Insets(8, 10, 10, 10));
        VBox.setVgrow(userSection, Priority.ALWAYS);

        HBox userHeader = new HBox(6);
        userHeader.setAlignment(Pos.CENTER_LEFT);
        Label userTitle = sectionHeader("👥  KLIENTËT");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Button rfBtn = new Button("⟳");
        rfBtn.setStyle("-fx-background-color:transparent; -fx-border-color:#90A4AE; " +
                "-fx-border-radius:4; -fx-padding:1 7; -fx-font-size:11; -fx-cursor:hand;");
        rfBtn.setOnAction(e -> ctrl.refreshUsers());
        userHeader.getChildren().addAll(userTitle, sp, rfBtn);

        userList = new ListView<>();
        userList.setStyle("-fx-background-radius:6; -fx-font-size:12;");
        VBox.setVgrow(userList, Priority.ALWAYS);

        userSection.getChildren().addAll(userHeader, userList);
        getChildren().addAll(roomSection, sep, userSection);
        VBox.setVgrow(this, Priority.ALWAYS);
    }

    // ── API për AppController ─────────────────────────────
    public void setRooms(String[] rooms) {
        roomList.getItems().clear();
        for (String r : rooms) if (!r.isBlank()) roomList.getItems().add(r.trim());
    }

    public void setUsers(String[] users) {
        userList.getItems().clear();
        for (String u : users) if (!u.isBlank()) userList.getItems().add(u.trim());
    }

    public void clearUsers() { userList.getItems().clear(); }
    public void clearAll()   { roomList.getItems().clear(); userList.getItems().clear(); }

    // ── Helpers ──────────────────────────────────────────
    private void submitCreate(AppController ctrl) {
        ctrl.createRoom(newRoomField.getText());
        newRoomField.clear();
    }

    private Label sectionHeader(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        l.setTextFill(Color.web("#546E7A"));
        return l;
    }

    private Button sideBtn(String text, String bg) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:" + bg + "; -fx-text-fill:white; " +
                "-fx-background-radius:6; -fx-padding:5 10; -fx-cursor:hand;");
        return b;
    }

    private Button iconBtn(String icon, String bg) {
        Button b = new Button(icon);
        b.setStyle("-fx-background-color:" + bg + "; -fx-text-fill:white; " +
                "-fx-background-radius:6; -fx-font-size:15; -fx-font-weight:bold; " +
                "-fx-padding:3 11; -fx-cursor:hand;");
        return b;
    }
}
