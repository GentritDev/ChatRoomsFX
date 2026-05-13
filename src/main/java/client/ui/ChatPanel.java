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
 * ChatPanel — Zona kryesore e chat-it.
 * Permban: header dhomës, scroll-in e mesazheve, input bar.
 * Perdor MessageBubble per çdo mesazh.
 */
public class ChatPanel extends VBox {

    private final Label      roomLabel;
    private final VBox       messagesBox;
    private final ScrollPane scrollPane;
    private final TextField  inputField;
    private final Button     sendBtn;

    public ChatPanel(AppController ctrl) {
        // ── Header dhomës ────────────────────────────────────
        HBox header = new HBox();
        header.setPadding(new Insets(9, 16, 9, 16));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color:#FAFAFA; " +
                "-fx-border-color:#E0E0E0; -fx-border-width:0 0 1 0;");

        roomLabel = new Label("📍  Asnjë dhomë e zgjedhur");
        roomLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        roomLabel.setTextFill(Color.web("#37474F"));
        header.getChildren().add(roomLabel);

        // ── Zona e mesazheve ─────────────────────────────────
        messagesBox = new VBox(4);
        messagesBox.setPadding(new Insets(12));

        scrollPane = new ScrollPane(messagesBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background:#F5F5F5; -fx-background-color:#F5F5F5;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        // ── Input bar ────────────────────────────────────────
        HBox inputBar = new HBox(8);
        inputBar.setPadding(new Insets(10, 14, 10, 14));
        inputBar.setAlignment(Pos.CENTER);
        inputBar.setStyle("-fx-background-color:white; " +
                "-fx-border-color:#E0E0E0; -fx-border-width:1 0 0 0;");

        inputField = new TextField();
        inputField.setPromptText("Shkruaj mesazhin ose /komandën...");
        inputField.setDisable(true);
        inputField.setStyle("-fx-background-radius:22; -fx-padding:9 16; " +
                "-fx-border-color:#BDBDBD; -fx-border-radius:22; -fx-font-size:13;");
        inputField.setOnKeyPressed(e -> { if (e.getCode() == KeyCode.ENTER) submit(ctrl); });
        HBox.setHgrow(inputField, Priority.ALWAYS);

        sendBtn = new Button("Dërgo  ➤");
        sendBtn.setDisable(true);
        sendBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        sendBtn.setStyle("-fx-background-color:#1A237E; -fx-text-fill:white; " +
                "-fx-background-radius:22; -fx-padding:9 20; -fx-cursor:hand;");
        sendBtn.setOnMouseEntered(e -> sendBtn.setStyle(sendBtnStyle("#1565C0")));
        sendBtn.setOnMouseExited(e  -> sendBtn.setStyle(sendBtnStyle("#1A237E")));
        sendBtn.setOnAction(e -> submit(ctrl));

        inputBar.getChildren().addAll(inputField, sendBtn);
        getChildren().addAll(header, scrollPane, inputBar);
    }

    // ── API për AppController ─────────────────────────────

    public void addBubble(String sender, String text, boolean isMe) {
        messagesBox.getChildren().add(new MessageBubble(sender, text, isMe));
        scrollDown();
    }

    public void addSystem(String text) {
        messagesBox.getChildren().add(new MessageBubble(text, false));
        scrollDown();
    }

    public void addError(String text) {
        messagesBox.getChildren().add(new MessageBubble(text, true));
        scrollDown();
    }

    public void setRoomLabel(String text) {
        roomLabel.setText(text);
    }

    public void setInputEnabled(boolean enabled) {
        inputField.setDisable(!enabled);
        sendBtn.setDisable(!enabled);
    }

    public void clear() {
        messagesBox.getChildren().clear();
        setRoomLabel("📍  Asnjë dhomë e zgjedhur");
        setInputEnabled(false);
    }

    // ── Helpers ──────────────────────────────────────────
    private void submit(AppController ctrl) {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;
        ctrl.sendMessage(text);
        inputField.clear();
    }

    private void scrollDown() {
        scrollPane.layout();
        scrollPane.setVvalue(1.0);
    }

    private String sendBtnStyle(String bg) {
        return "-fx-background-color:" + bg + "; -fx-text-fill:white; " +
                "-fx-background-radius:22; -fx-padding:9 20; -fx-cursor:hand; " +
                "-fx-font-size:13; -fx-font-weight:bold;";
    }
}
