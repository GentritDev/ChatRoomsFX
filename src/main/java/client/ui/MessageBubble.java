package client.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * MessageBubble — Komponent i riciklushëm për mesazhet e chat-it.
 * Tre llojet:
 *   - CHAT_ME    : bubble jeshile, aligned djaht
 *   - CHAT_OTHER : bubble e bardhë, aligned majtas
 *   - SYSTEM     : label gri e centruar
 *   - ERROR      : label e kuqe e centruar
 */
public class MessageBubble extends HBox {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    // ── Konstruktor CHAT ────────────────────────────────────
    public MessageBubble(String sender, String text, boolean isMe) {
        setPadding(new Insets(2, 10, 2, 10));
        setAlignment(isMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        VBox bubble = new VBox(3);
        bubble.setMaxWidth(440);
        bubble.setPadding(new Insets(8, 14, 8, 14));

        Label nameL = new Label(sender);
        nameL.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        nameL.setTextFill(isMe ? Color.web("#1565C0") : Color.web("#2E7D32"));

        Label msgL = new Label(text);
        msgL.setWrapText(true);
        msgL.setFont(Font.font("Segoe UI", 13));
        msgL.setTextFill(Color.web("#212121"));

        Label timeL = new Label(LocalTime.now().format(TIME_FMT));
        timeL.setFont(Font.font("Segoe UI", 10));
        timeL.setTextFill(Color.GRAY);

        bubble.getChildren().addAll(nameL, msgL, timeL);
        bubble.setStyle(isMe
                ? "-fx-background-color:#C8E6C9; -fx-background-radius:14 2 14 14;"
                : "-fx-background-color:#FFFFFF; -fx-background-radius:2 14 14 14;" +
                "-fx-border-color:#E0E0E0; -fx-border-radius:2 14 14 14;"
        );
        getChildren().add(bubble);
    }

    // ── Konstruktor SYSTEM / ERROR ──────────────────────────
    public MessageBubble(String text, boolean isError) {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(5, 10, 5, 10));

        Label l = new Label(isError ? "⚠  " + text : text);
        l.setFont(Font.font("Segoe UI", 11));
        l.setWrapText(true);
        l.setPadding(new Insets(4, 12, 4, 12));

        if (isError) {
            l.setTextFill(Color.web("#B71C1C"));
            l.setStyle("-fx-background-color:#FFEBEE; -fx-background-radius:12;");
        } else {
            l.setTextFill(Color.web("#546E7A"));
            l.setStyle("-fx-background-color:#ECEFF1; -fx-background-radius:12;");
        }
        getChildren().add(l);
    }
}
