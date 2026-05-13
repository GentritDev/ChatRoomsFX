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
 * ConnectPanel — Paneli i hyrjes (login screen).
 * Shfaqet para lidhjes me serverin.
 */
public class ConnectPanel extends VBox {

    private final TextField hostField;
    private final TextField portField;
    private final TextField nickField;
    private final Button    connectBtn;
    private final Label     statusLabel;

    public ConnectPanel(AppController ctrl) {
        setAlignment(Pos.CENTER);
        setMaxWidth(420);
        setMaxHeight(390);
        setPadding(new Insets(36, 44, 36, 44));
        setSpacing(16);
        setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 16;" +
                        "-fx-effect: dropshadow(gaussian,rgba(0,0,0,0.18),20,0,0,6);"
        );

        // ── Titulli ────────────────────────────────────────────
        Label title = new Label("🔌  Lidhuni me Serverin");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        title.setTextFill(Color.web("#1A237E"));

        Label sub = new Label("Chat Rooms Application");
        sub.setFont(Font.font("Segoe UI", 12));
        sub.setTextFill(Color.web("#90A4AE"));

        // ── Grid ───────────────────────────────────────────────
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(8, 0, 8, 0));

        hostField = inputField("localhost");
        portField = inputField("5555");
        nickField = inputField("Gentrit");

        grid.add(boldLabel("Server:"),     0, 0); grid.add(hostField, 1, 0);
        grid.add(boldLabel("Port:"),       0, 1); grid.add(portField, 1, 1);
        grid.add(boldLabel("Pseudonimi:"), 0, 2); grid.add(nickField, 1, 2);
        GridPane.setHgrow(hostField, Priority.ALWAYS);
        GridPane.setHgrow(portField, Priority.ALWAYS);
        GridPane.setHgrow(nickField, Priority.ALWAYS);

        // ── Butoni ─────────────────────────────────────────────
        connectBtn = new Button("▶   Lidhu Tani");
        connectBtn.setMaxWidth(Double.MAX_VALUE);
        connectBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        connectBtn.setStyle(btnStyle("#1A237E"));
        connectBtn.setOnMouseEntered(e -> connectBtn.setStyle(btnStyle("#0D47A1")));
        connectBtn.setOnMouseExited(e  -> connectBtn.setStyle(btnStyle("#1A237E")));
        connectBtn.setOnAction(e -> tryConnect(ctrl));

        // Enter key
        nickField.setOnKeyPressed(e -> { if (e.getCode() == KeyCode.ENTER) tryConnect(ctrl); });
        portField.setOnKeyPressed(e -> { if (e.getCode() == KeyCode.ENTER) tryConnect(ctrl); });

        // ── Status ─────────────────────────────────────────────
        statusLabel = new Label("");
        statusLabel.setFont(Font.font("Segoe UI", 12));
        statusLabel.setTextFill(Color.GRAY);
        statusLabel.setWrapText(true);

        getChildren().addAll(title, sub, grid, connectBtn, statusLabel);
    }

    private void tryConnect(AppController ctrl) {
        String host = hostField.getText().trim();
        if (host.isEmpty()) host = "localhost";
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException ex) {
            setStatus("❌ Port duhet të jetë numër!", true);
            return;
        }
        ctrl.connect(host, port, nickField.getText().trim());
    }

    // ── API për AppController ───────────────────────────────
    public void setStatus(String msg, boolean error) {
        statusLabel.setText(msg);
        statusLabel.setTextFill(error ? Color.web("#C62828") : Color.GRAY);
    }

    public void setConnectDisabled(boolean dis) {
        connectBtn.setDisable(dis);
    }

    // ── Helpers ────────────────────────────────────────────
    private TextField inputField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-radius: 6; -fx-padding: 7 10;");
        return tf;
    }

    private Label boldLabel(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        return l;
    }

    private String btnStyle(String bg) {
        return "-fx-background-color:" + bg + "; -fx-text-fill:white; " +
                "-fx-background-radius:8; -fx-padding:11 0; -fx-cursor:hand;";
    }
}
