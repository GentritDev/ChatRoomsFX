package client;

import client.ui.ChatPanel;
import client.ui.ConnectPanel;
import client.ui.SidebarPanel;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * ChatClientApp — Pika hyrëse e aplikacionit JavaFX.
 * Vetëm ndërton skenën dhe i lidhë panelet me AppController.
 * NDJEK MODELIN: Entry Point → Controller → UI Panels
 *
 * Run Configuration IntelliJ:
 *   Main class : client.ChatClientApp
 *   VM options : --module-path "C:\rruga\javafx-sdk-25\lib"
 *                --add-modules javafx.controls
 *
 * SHENIM: pa javafx.fxml ne --add-modules!
 */
public class ChatClientApp extends Application {

    @Override
    public void start(Stage stage) {
        // ── Root StackPane ──────────────────────────────────
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color:#F0F4F8;");

        // ── Controller ──────────────────────────────────────
        AppController ctrl = new AppController(root);

        // ── 1. Paneli i lidhjes ─────────────────────────────
        ConnectPanel connectPanel = new ConnectPanel(ctrl);
        ctrl.setConnectPanel(connectPanel);

        // ── 2. Layout kryesor (pas lidhjes) ─────────────────
        VBox mainLayout = buildMainLayout(ctrl, stage);

        // ── Shto te root (connectPanel sipër) ───────────────
        root.getChildren().addAll(connectPanel, mainLayout);

        // Shfaq vetëm connect panel fillimisht
        mainLayout.setVisible(false);
        mainLayout.setManaged(false);

        // ── Scene ───────────────────────────────────────────
        Scene scene = new Scene(root, 940, 640);
        stage.setTitle("💬 ChatApp — Chat Rooms v1.0");
        stage.setScene(scene);
        stage.setMinWidth(720);
        stage.setMinHeight(520);
        stage.setOnCloseRequest(e -> ctrl.shutdown());
        stage.show();
    }

    private VBox buildMainLayout(AppController ctrl, Stage stage) {
        VBox layout = new VBox();

        // ── Top Bar ─────────────────────────────────────────
        HBox topBar = new HBox(12);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(11, 18, 11, 18));
        topBar.setStyle("-fx-background-color:#1A237E;");

        Label appLbl = new Label("💬  ChatApp");
        appLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        appLbl.setTextFill(Color.WHITE);

        Label rmiLbl = new Label("⚡ RMI aktiv: port 1099");
        rmiLbl.setFont(Font.font("Segoe UI", 11));
        rmiLbl.setTextFill(Color.web("#9FA8DA"));

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button discBtn = new Button("Shkëput");
        discBtn.setStyle("-fx-background-color:#EF5350; -fx-text-fill:white; " +
                "-fx-background-radius:6; -fx-padding:5 14; -fx-cursor:hand;");
        discBtn.setOnAction(e -> ctrl.disconnect());

        topBar.getChildren().addAll(appLbl, rmiLbl, sp, discBtn);

        // ── Content (sidebar + chat) ─────────────────────────
        SidebarPanel sidebarPanel = new SidebarPanel(ctrl);
        ChatPanel    chatPanel    = new ChatPanel(ctrl);
        HBox.setHgrow(chatPanel, Priority.ALWAYS);

        ctrl.setSidebarPanel(sidebarPanel);
        ctrl.setChatPanel(chatPanel);

        HBox content = new HBox(sidebarPanel, chatPanel);
        content.setFillHeight(true);
        VBox.setVgrow(content, Priority.ALWAYS);

        layout.getChildren().addAll(topBar, content);
        return layout;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
