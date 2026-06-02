package application;

import java.io.IOException;

import game.engine.Board;
import game.engine.Constants;
import game.engine.Game;
import game.engine.Role;
import game.engine.cards.Card;
import game.engine.cells.CardCell;
import game.engine.cells.Cell;
import game.engine.cells.ContaminationSock;
import game.engine.cells.ConveyorBelt;
import game.engine.cells.DoorCell;
import game.engine.cells.MonsterCell;
import game.engine.exceptions.InvalidMoveException;
import game.engine.exceptions.OutOfEnergyException;
import game.engine.monsters.Dasher;
import game.engine.monsters.Dynamo;
import game.engine.monsters.Monster;
import game.engine.monsters.MultiTasker;
import game.engine.monsters.Schemer;

import javafx.animation.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;

public class Main extends Application {

    // ═══════════════════════════════════════════════════════
    //  THEME
    // ═══════════════════════════════════════════════════════
    static final String C_BG        = "#080812";
    static final String C_PANEL     = "#12122a";
    static final String C_CARD_BG   = "#1a1a38";
    static final String C_BORDER    = "#2d2d5f";
    static final String C_SCARER    = "#8b5cf6";
    static final String C_SCARER_LT = "#c4b5fd";
    static final String C_LAUGHER   = "#f59e0b";
    static final String C_LAUGHER_LT= "#fcd34d";
    static final String C_GREEN     = "#10b981";
    static final String C_RED       = "#ef4444";
    static final String C_BLUE      = "#3b82f6";
    static final String C_TEXT      = "#f8fafc";
    static final String C_MUTED     = "#94a3b8";

    // ═══════════════════════════════════════════════════════
    //  STATE
    // ═══════════════════════════════════════════════════════
    Stage primaryStage;
    Game game;
    Role chosenRole;

    Label turnBadge, currentNameLabel, diceResultLabel;
    VBox player1Panel, player2Panel;
    StackPane[] cellPanes = new StackPane[100];
    Label[]     cellLabels = new Label[100];   // for text overlay on cells
    Circle playerMarker, opponentMarker;
    VBox logInner;
    Button rollBtn, powerupBtn;
    boolean powerupUsedThisTurn = false;
    int turnCounter = 1;

    // ═══════════════════════════════════════════════════════
    //  LAUNCH
    // ═══════════════════════════════════════════════════════
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("DoorDasH: Scare vs Laugh Touchdown");
        stage.setOnCloseRequest(e -> Platform.exit());
        showStartScreen();
        stage.show();
      
    }

    public static void main(String[] args) { launch(args); }

    // ═══════════════════════════════════════════════════════
    //  SCREEN 1 — START
    // ═══════════════════════════════════════════════════════
    void showStartScreen() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: " + C_BG + ";");

        for (int i = 0; i < 8; i++) {
            Circle blob = new Circle(80 + Math.random() * 100,
                    Color.web(i % 2 == 0 ? C_SCARER : C_LAUGHER, 0.07));
            blob.setTranslateX((Math.random() - 0.5) * 1000);
            blob.setTranslateY((Math.random() - 0.5) * 800);
            root.getChildren().add(blob);
            TranslateTransition tt = new TranslateTransition(Duration.seconds(10 + Math.random() * 10), blob);
            tt.setByX((Math.random() - 0.5) * 200); tt.setByY((Math.random() - 0.5) * 200);
            tt.setAutoReverse(true); tt.setCycleCount(Animation.INDEFINITE); tt.play();
        }

        VBox center = new VBox(35);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(80));

        Label title = new Label("DOOR DasH");
        title.setStyle("-fx-font-size: 100px; -fx-font-weight: 900; -fx-text-fill: white; -fx-letter-spacing: 5px;");
        title.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.web(C_SCARER), 30, 0.5, 0, 0));
        pulse(title);

        Label sub = new Label("SCARE vs LAUGH TOUCHDOWN");
        sub.setStyle("-fx-font-size: 16px; -fx-text-fill: " + C_MUTED + "; -fx-letter-spacing: 4px; -fx-font-weight: 700;");

        VBox buttons = new VBox(15);
        buttons.setAlignment(Pos.CENTER);
        Button playBtn  = bigBtn("▶  INITIALIZE GAME", C_SCARER);
        Button rulesBtn = outlineBtn("📖  PROTOCOL HANDBOOK", C_TEXT);
        playBtn.setOnAction(e  -> showRoleSelectScreen());
        rulesBtn.setOnAction(e -> showRulesPopup());
        buttons.getChildren().addAll(playBtn, rulesBtn);

        Label credit = new Label("GIU · CSEN 401 · Spring 2026 · Milestone 3");
        credit.setStyle("-fx-font-size: 11px; -fx-text-fill: #444466;");

        center.getChildren().addAll(title, sub, buttons, credit);
        root.getChildren().add(center);
        primaryStage.setScene(new Scene(root, 1000, 720));
    }

    // ═══════════════════════════════════════════════════════
    //  SCREEN 2 — ROLE SELECT
    // ═══════════════════════════════════════════════════════
    void showRoleSelectScreen() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: " + C_BG + ";");

        VBox center = new VBox(50);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(60));

        Label header = heading("CHOOSE YOUR FACTION", 40);
        header.setEffect(new Reflection());

        VBox scarerCard  = roleCard("SCARER",
                "Harvest energy through fear.\nScarer doors charge your canister.\nDominate the board with raw power.",
                C_SCARER, C_SCARER_LT);
        VBox laugherCard = roleCard("LAUGHER",
                "Generate power through joy.\nLaugher doors fill your canister.\nOutsmart opponents with precision.",
                C_LAUGHER, C_LAUGHER_LT);

        HBox cards = new HBox(40, scarerCard, laugherCard);
        cards.setAlignment(Pos.CENTER);

        scarerCard.setOnMouseClicked(e  -> { chosenRole = Role.SCARER;  startGame(); });
        laugherCard.setOnMouseClicked(e -> { chosenRole = Role.LAUGHER; startGame(); });

        Button backBtn = ghostBtn("← ABORT SELECTION");
        backBtn.setOnAction(e -> showStartScreen());

        Label hint = new Label("Monsters are randomly assigned from monsters.csv");
        hint.setStyle("-fx-font-size: 12px; -fx-text-fill: " + C_MUTED + ";");

        center.getChildren().addAll(header, cards, hint, backBtn);
        root.getChildren().add(center);
        primaryStage.setScene(new Scene(root, 1000, 720));
    }

    VBox roleCard(String role, String desc, String accent, String accentLt) {
        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(40));
        card.setPrefWidth(320);
        card.setStyle("-fx-background-color: " + C_PANEL + "; -fx-border-color: " + accent + ";" +
                "-fx-border-width: 3px; -fx-border-radius: 20px; -fx-background-radius: 20px; -fx-cursor: hand;");

        String emoji = role.equals("SCARER") ? "👻" : "😂";
        Label em = new Label(emoji);
        em.setStyle("-fx-font-size: 52px;");

        Label rName = new Label(role);
        rName.setStyle("-fx-font-size: 28px; -fx-font-weight: 900; -fx-text-fill: white; -fx-letter-spacing: 2px;");

        Label d = new Label(desc);
        d.setStyle("-fx-font-size: 13px; -fx-text-fill: " + C_MUTED + "; -fx-text-alignment: center;");
        d.setWrapText(true); d.setTextAlignment(TextAlignment.CENTER);

        Button selectBtn = bigBtn("SELECT " + role, accent);
        selectBtn.setMouseTransparent(true);

        card.getChildren().addAll(em, rName, d, selectBtn);
        card.setOnMouseEntered(e -> {
            card.setScaleX(1.05); card.setScaleY(1.05);
            card.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.web(accent), 30, 0.4, 0, 0));
        });
        card.setOnMouseExited(e -> {
            card.setScaleX(1.0); card.setScaleY(1.0);
            card.setEffect(null);
        });
        return card;
    }

    // ═══════════════════════════════════════════════════════
    //  GAME INIT
    // ═══════════════════════════════════════════════════════
    void startGame() {
        try {
            game = new Game(chosenRole);
        } catch (IOException ex) {
            showErrorPopup("Failed to load game data!\n" + ex.getMessage());
            return;
        }
        powerupUsedThisTurn = false;
        turnCounter = 1;
        showGameScreen();
    }

    // ═══════════════════════════════════════════════════════
    //  SCREEN 3 — GAME
    // ═══════════════════════════════════════════════════════
    void showGameScreen() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + C_BG + ";");
        root.setTop(buildTopBar());

        player1Panel = new VBox(8);
        player1Panel.setPadding(new Insets(14));
        player1Panel.setPrefWidth(222);
        player1Panel.setStyle("-fx-background-color: " + C_PANEL + ";");

        player2Panel = new VBox(8);
        player2Panel.setPadding(new Insets(14));
        player2Panel.setPrefWidth(222);
        player2Panel.setStyle("-fx-background-color: " + C_PANEL + ";");

        ScrollPane lScroll = thinScroll(player1Panel); lScroll.setPrefWidth(224);
        ScrollPane rScroll = thinScroll(player2Panel); rScroll.setPrefWidth(224);

        VBox centerCol = new VBox(8);
        centerCol.setPadding(new Insets(8, 6, 8, 6));
        centerCol.setAlignment(Pos.TOP_CENTER);

        ScrollPane boardScroll = new ScrollPane(buildBoard());
        boardScroll.setFitToWidth(false);
        boardScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        boardScroll.setPrefHeight(490);
        boardScroll.setPrefWidth(520);

        centerCol.getChildren().addAll(boardScroll, buildControlBar(), buildLogBox());

        root.setLeft(lScroll);
        root.setRight(rScroll);
        root.setCenter(centerCol);

        primaryStage.setScene(new Scene(root, 1280, 840));
        refreshAll();
    }

    // ── TOP BAR ──────────────────────────────────────────────
    HBox buildTopBar() {
        HBox bar = new HBox(20);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(12, 30, 12, 30));
        bar.setStyle("-fx-background-color: " + C_PANEL + "; -fx-border-color: " + C_BORDER + "; -fx-border-width: 0 0 2 0;");
        bar.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 0, 5));

        Label logo = new Label("👻 DOOR DasH 😂");
        logo.setStyle("-fx-font-size: 20px; -fx-font-weight: 900; -fx-text-fill: white;");

        Region sp1 = new Region(); HBox.setHgrow(sp1, Priority.ALWAYS);

        VBox turnInfo = new VBox(2);
        turnInfo.setAlignment(Pos.CENTER);
        turnBadge = new Label("ROUND 1");
        turnBadge.setStyle("-fx-background-color: " + C_BORDER + "; -fx-text-fill: " + C_MUTED +
                "; -fx-font-size: 11px; -fx-font-weight: 800; -fx-padding: 3 10; -fx-background-radius: 10px;");
        currentNameLabel = new Label("PLAYER TURN");
        currentNameLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: 900; -fx-text-fill: " + C_SCARER_LT + ";");
        turnInfo.getChildren().addAll(turnBadge, currentNameLabel);

        Region sp2 = new Region(); HBox.setHgrow(sp2, Priority.ALWAYS);

        // ── DICE RESULT DISPLAY (checklist: dice result shown) ──
        VBox diceBox = new VBox(2);
        diceBox.setAlignment(Pos.CENTER);
        Label diceTitle = new Label("LAST ROLL");
        diceTitle.setStyle("-fx-font-size: 10px; -fx-font-weight: 800; -fx-text-fill: " + C_MUTED + ";");
        diceResultLabel = new Label("🎲  —");
        diceResultLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: 900; -fx-text-fill: " + C_LAUGHER_LT + ";");
        diceBox.getChildren().addAll(diceTitle, diceResultLabel);

        bar.getChildren().addAll(logo, sp1, turnInfo, sp2, diceBox);
        return bar;
    }

    // ── BOARD ─────────────────────────────────────────────────
    GridPane buildBoard() {
        GridPane grid = new GridPane();
        grid.setHgap(3); grid.setVgap(3);
        grid.setPadding(new Insets(10));

        playerMarker = new Circle(8, Color.web(C_SCARER_LT));
        playerMarker.setEffect(new Glow(0.9));
        playerMarker.setStroke(Color.WHITE); playerMarker.setStrokeWidth(1.5);

        opponentMarker = new Circle(8, Color.web(C_LAUGHER_LT));
        opponentMarker.setEffect(new Glow(0.9));
        opponentMarker.setStroke(Color.WHITE); opponentMarker.setStrokeWidth(1.5);

        for (int idx = 0; idx < 100; idx++) {
            int row = 9 - (idx / 10);
            int col = ((idx / 10) % 2 == 0) ? (idx % 10) : (9 - idx % 10);

            StackPane pane = new StackPane();
            pane.setMinSize(50, 50);
            pane.setMaxSize(50, 50);
            cellPanes[idx] = pane;
            grid.add(pane, col, row);
        }
        return grid;
    }

    void refreshBoard() {
        Monster player   = game.getPlayer();
        Monster opponent = game.getOpponent();

        for (int i = 0; i < 100; i++) {
            boolean hasP = player.getPosition()   == i;
            boolean hasO = opponent.getPosition() == i;
            game.engine.cells.Cell c = getCellAt(i);
            StackPane pane = cellPanes[i];
            pane.getChildren().clear();

            // ── CELL BACKGROUND ──
            String bg = cellBg(c, i);
            pane.setStyle("-fx-background-color: " + bg + ";" +
                    "-fx-background-radius: 7px; -fx-border-radius: 7px;" +
                    "-fx-border-color: " + ((hasP || hasO) ? "#ffffff" : C_BORDER) + ";" +
                    "-fx-border-width: " + ((hasP || hasO) ? "2px" : "1px") + ";");

            // ── CELL CONTENT ──
            VBox content = new VBox(-1);
            content.setAlignment(Pos.CENTER);

            // Index number (always shown — checklist requirement)
            Label idLbl = new Label(String.valueOf(i));
            idLbl.setStyle("-fx-font-size: 8px; -fx-text-fill: " + C_MUTED + "; -fx-opacity: 0.7;");
            content.getChildren().add(idLbl);

            // Cell type icon + extra info
            if (c instanceof DoorCell d) {
                // ── DOOR: icon + energy value (checklist: "Doors energy value must be visible") ──
                String doorIcon = d.isActivated() ? "🔓" : (d.getRole() == Role.SCARER ? "👻" : "😂");
                Label iconLbl = new Label(doorIcon);
                iconLbl.setStyle("-fx-font-size: 14px;");
                Label energyLbl = new Label((d.getRole() == Role.SCARER ? "+" : "+") + d.getEnergy());
                energyLbl.setStyle("-fx-font-size: 8px; -fx-font-weight: 700; -fx-text-fill: " +
                        (d.getRole() == Role.SCARER ? C_SCARER_LT : C_LAUGHER_LT) + ";");
                content.getChildren().addAll(iconLbl, energyLbl);

            } else if (c instanceof CardCell) {
                Label l = new Label("🃏"); l.setStyle("-fx-font-size: 16px;");
                content.getChildren().add(l);

            } else if (c instanceof ConveyorBelt cb) {
                Label l = new Label("➡"); l.setStyle("-fx-font-size: 14px; -fx-text-fill: " + C_BLUE + ";");
                Label v = new Label("+" + cb.getEffect()); v.setStyle("-fx-font-size: 8px; -fx-text-fill: " + C_BLUE + "; -fx-font-weight: 700;");
                content.getChildren().addAll(l, v);

            } else if (c instanceof ContaminationSock) {
                Label l = new Label("🧦"); l.setStyle("-fx-font-size: 14px;");
                Label v = new Label("-" + Constants.SLIP_PENALTY); v.setStyle("-fx-font-size: 7px; -fx-text-fill: " + C_RED + "; -fx-font-weight: 700;");
                content.getChildren().addAll(l, v);

            } else if (c instanceof MonsterCell mc) {
                // ── MONSTER CELL: show stationed monster's name (checklist requirement) ──
                Label l = new Label("👾"); l.setStyle("-fx-font-size: 13px;");
                String shortName = mc.getCellMonster().getName().split(" ")[0];
                Label n = new Label(shortName); n.setStyle("-fx-font-size: 7px; -fx-text-fill: " + C_MUTED + "; -fx-font-weight: 700;");
                n.setWrapText(false);
                content.getChildren().addAll(l, n);

            } else if (i == 0) {
                Label l = new Label("🚩"); l.setStyle("-fx-font-size: 16px;");
                content.getChildren().add(l);
            } else if (i == 99) {
                Label l = new Label("🏆"); l.setStyle("-fx-font-size: 16px;");
                content.getChildren().add(l);
            }

            pane.getChildren().add(content);

            // ── MONSTER MARKERS ──
            if (hasP && hasO) {
                HBox markers = new HBox(2);
                markers.setAlignment(Pos.BOTTOM_CENTER);
                // clone markers visually for co-occupation
                Circle pm = new Circle(7, Color.web(C_SCARER_LT));
                Circle om = new Circle(7, Color.web(C_LAUGHER_LT));
                markers.getChildren().addAll(pm, om);
                pane.getChildren().add(markers);
            } else if (hasP) {
                pane.getChildren().add(playerMarker);
            } else if (hasO) {
                pane.getChildren().add(opponentMarker);
            }

            pane.setEffect((hasP || hasO) ?
                    new DropShadow(BlurType.GAUSSIAN, Color.WHITE, 10, 0.5, 0, 0) : null);
        }
    }

    String cellBg(game.engine.cells.Cell c, int idx) {
        if (c instanceof DoorCell d)
            return d.isActivated()
                    ? (d.getRole() == Role.SCARER ? "#2d1046" : "#3d2000")
                    : (d.getRole() == Role.SCARER ? "#5b21b6" : "#b45309");
        if (c instanceof CardCell)          return "#14532d";
        if (c instanceof ConveyorBelt)      return "#1e3a5f";
        if (c instanceof ContaminationSock) return "#450a0a";
        if (c instanceof MonsterCell)       return "#1e293b";
        if (idx == 0)                        return "#1a2a1a";
        if (idx == 99)                       return "#2a1a2a";
        return "#16162e";
    }

    // ── CONTROL BAR ──────────────────────────────────────────
    HBox buildControlBar() {
        HBox bar = new HBox(20);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(15));
        bar.setStyle("-fx-background-color: " + C_PANEL + "; -fx-background-radius: 15px;" +
                "-fx-border-color: " + C_BORDER + "; -fx-border-radius: 15px;");

        powerupBtn = bigBtn("💫  ACTIVATE ABILITY  (costs " + Constants.POWERUP_COST + ")", C_LAUGHER);
        powerupBtn.setStyle(powerupBtn.getStyle() + " -fx-font-size: 13px; -fx-padding: 10 20;");
        powerupBtn.setOnAction(e -> handlePowerup());

        rollBtn = bigBtn("🎲  EXECUTE TURN", C_SCARER);
        rollBtn.setStyle(rollBtn.getStyle() + " -fx-font-size: 13px; -fx-padding: 10 25;");
        rollBtn.setOnAction(e -> handleRoll());

        Button infoBtn = outlineBtn("📖  PROTOCOL", C_MUTED);
        infoBtn.setStyle(infoBtn.getStyle() + " -fx-font-size: 13px; -fx-padding: 9 20;");
        infoBtn.setOnAction(e -> showRulesPopup());

        bar.getChildren().addAll(powerupBtn, rollBtn, infoBtn);
        return bar;
    }

    // ── LOG BOX ───────────────────────────────────────────────
    VBox buildLogBox() {
        VBox outer = new VBox(4);
        outer.setPadding(new Insets(8, 10, 8, 10));
        outer.setStyle("-fx-background-color: " + C_CARD_BG + "; -fx-background-radius: 8px;");
        outer.setPrefHeight(130);

        Label title = new Label("📜  EVENT LOG");
        title.setStyle("-fx-font-size: 10px; -fx-font-weight: 700; -fx-text-fill: " + C_MUTED + "; -fx-letter-spacing: 1px;");

        logInner = new VBox(2);
        logInner.setStyle("-fx-background-color: transparent;");

        ScrollPane sp = new ScrollPane(logInner);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        sp.setPrefHeight(100);
        VBox.setVgrow(sp, Priority.ALWAYS);

        outer.getChildren().addAll(title, sp);
        return outer;
    }

    void log(String msg, String color) {
        Label l = new Label("> " + msg);
        l.setStyle("-fx-font-size: 11px; -fx-text-fill: " + color + "; -fx-font-family: 'Monospace';");
        l.setWrapText(true);
        logInner.getChildren().add(0, l);
        if (logInner.getChildren().size() > 50)
            logInner.getChildren().remove(50);
        FadeTransition ft = new FadeTransition(Duration.millis(300), l);
        ft.setFromValue(0); ft.setToValue(1); ft.play();
    }

    // ═══════════════════════════════════════════════════════
    //  GAME ACTIONS
    // ═══════════════════════════════════════════════════════
    void handlePowerup() {
        Monster current  = game.getCurrent();
        Monster opponent = (current == game.getPlayer()) ? game.getOpponent() : game.getPlayer();
        boolean oppFrozenBefore = opponent.isFrozen();

        try {
            game.usePowerup();
        } catch (OutOfEnergyException ex) {
            showErrorPopup("⚡ NOT ENOUGH ENERGY!\n\nRequired: " +
                    Constants.POWERUP_COST + "\nYou have: " + current.getEnergy() +
                    "\n\nEarn more energy by landing on door cells.");
            return;
        }

        powerupUsedThisTurn = true;
        log("💫  " + current.getName() + " activated ability! (−" + Constants.POWERUP_COST + " energy)", C_LAUGHER_LT);

        if (current instanceof Dasher d)
            log("    ⚡ MOMENTUM RUSH — ×3 speed for " + d.getMomentumTurns() + " turns", C_GREEN);
        else if (current instanceof Dynamo && !oppFrozenBefore && opponent.isFrozen())
            log("    💪 SCREECH FREEZE — " + opponent.getName() + " frozen next turn!", "#60a5fa");
        else if (current instanceof MultiTasker mt)
            log("    🌀 FOCUS MODE — normal speed for " + mt.getNormalSpeedTurns() + " turns", C_GREEN);
        else if (current instanceof Schemer)
            log("    🧠 CHAIN ATTACK — stole from opponent + all stationed monsters", C_GREEN);

        powerupBtn.setDisable(true);
        refreshAll();
    }

    void handleRoll() {
        Monster current  = game.getCurrent();
        Monster opponent = (current == game.getPlayer()) ? game.getOpponent() : game.getPlayer();

        int preEP   = game.getPlayer().getEnergy();
        int preEO   = game.getOpponent().getEnergy();
        int prePosP = game.getPlayer().getPosition();
        int prePosO = game.getOpponent().getPosition();
        boolean wasFrozen   = current.isFrozen();
        int cardsBefore     = Board.getCards().size();
        boolean pShieldBefore = game.getPlayer().isShielded();
        boolean oShieldBefore = game.getOpponent().isShielded();

        try {
            game.playTurn();
        } catch (InvalidMoveException ex) {
            showErrorPopup("🚫 INVALID MOVE!\n\n" + ex.getMessage() +
                    "\n\nYou cannot land on the same cell as your opponent.");
            return;
        }

        if (wasFrozen) {
            log("❄️  " + current.getName() + " is FROZEN — turn skipped!", "#60a5fa");
            showFreezePopup(current.getName());
            turnCounter++;
            powerupUsedThisTurn = false;
            refreshAll();
            return;
        }

        int newPosP = game.getPlayer().getPosition();
        int newPosO = game.getOpponent().getPosition();
        int oldPos  = current == game.getPlayer() ? prePosP : prePosO;
        int newPos  = current == game.getPlayer() ? newPosP : newPosO;

        // ── INFER DICE ROLL from position change and monster type ──
        int rawMove = newPos - oldPos;
        int diceRoll = inferDiceRoll(current, rawMove);
        // Update dice display
        diceResultLabel.setText("🎲  " + diceRoll);
        ScaleTransition st = new ScaleTransition(Duration.millis(300), diceResultLabel);
        st.setFromX(0.6); st.setFromY(0.6); st.setToX(1); st.setToY(1); st.play();

        log("━━ Turn " + turnCounter + " ━━  " + current.getName(), C_MUTED);
        log("🎲  Rolled " + diceRoll + "  →  Cell " + oldPos + " → " + newPos, C_TEXT);

        // Energy changes with shield detection
        int dp  = game.getPlayer().getEnergy()   - preEP;
        int dop = game.getOpponent().getEnergy() - preEO;

        // ── SHIELD BLOCK INDICATOR (checklist requirement) ──
        if (!game.getPlayer().isShielded() && pShieldBefore && dp == 0)
            log("🛡  " + game.getPlayer().getName() + "'s SHIELD BLOCKED an energy loss!", C_GREEN);
        if (!game.getOpponent().isShielded() && oShieldBefore && dop == 0)
            log("🛡  " + game.getOpponent().getName() + "'s SHIELD BLOCKED an energy loss!", C_GREEN);

        if (dp  != 0) log("⚡  " + game.getPlayer().getName()   + ": " + (dp  > 0 ? "+" : "") + dp  + " energy → " + game.getPlayer().getEnergy(),   dp  >= 0 ? C_GREEN : C_RED);
        if (dop != 0) log("⚡  " + game.getOpponent().getName() + ": " + (dop > 0 ? "+" : "") + dop + " energy → " + game.getOpponent().getEnergy(), dop >= 0 ? C_GREEN : C_RED);

        // Opponent moved by card?
        int oppOldPos = current == game.getPlayer() ? prePosO : prePosP;
        int oppNewPos = current == game.getPlayer() ? newPosO : newPosP;
        if (oppNewPos != oppOldPos)
            log("🔀  " + opponent.getName() + " moved: cell " + oppOldPos + " → " + oppNewPos, C_LAUGHER_LT);

        // Card drawn?
        if (Board.getCards().size() < cardsBefore) {
            log("🃏  CARD CELL triggered!", C_LAUGHER_LT);
            // We snapshot which card it was by checking what happened
            showCardEffectLog(dp, dop, oppOldPos, oppNewPos, prePosP, newPosP, prePosO, newPosO,
                    game.getPlayer().isConfused() || game.getOpponent().isConfused(),
                    game.getPlayer().isShielded() || game.getOpponent().isShielded());
        }

        // Confusion
        if (game.getPlayer().isConfused() || game.getOpponent().isConfused())
            log("🌀  CONFUSION active — roles swapped!", "#ec4899");

        // Cell landing description
        String desc = describeLanding(getCellAt(newPos), newPos);
        if (!desc.isEmpty()) log("   ↳ " + desc, C_MUTED);

        turnCounter++;
        powerupUsedThisTurn = false;

        Monster winner = game.getWinner();
        if (winner != null) {
            refreshAll();
            showWinScreen(winner);
            return;
        }

        refreshAll();
    }

    // Infer the raw dice roll from position delta and monster type
    int inferDiceRoll(Monster m, int positionDelta) {
        if (positionDelta <= 0) return 1; // frozen/blocked — show 1 as placeholder
        if (m instanceof Dasher d) {
            int divisor = (d.getMomentumTurns() > 0) ? 3 : 2; // post-move momentum already decremented
            // Try both 2x and 3x
            return Math.max(1, positionDelta / 2);
        } else if (m instanceof MultiTasker) {
            return positionDelta * 2; // was halved
        }
        return Math.max(1, Math.min(6, positionDelta));
    }

    // Show card effect in log based on what changed
    void showCardEffectLog(int dp, int dop, int oppOldPos, int oppNewPos,
                           int prePosP, int newPosP, int prePosO, int newPosO,
                           boolean confusionActive, boolean shieldActive) {
        if (prePosP != newPosP && prePosO != newPosO && dp == 0 && dop == 0)
            log("    Card: SWAPPER — positions exchanged!", C_LAUGHER_LT);
        else if (newPosP == 0 || newPosO == 0)
            log("    Card: START OVER — sent back to cell 0!", C_RED);
        else if (confusionActive)
            log("    Card: CONFUSION — both monsters swapped roles!", "#ec4899");
        else if (shieldActive)
            log("    Card: SHIELD — shield granted!", C_GREEN);
        else if (dp > 0 && dop < 0)
            log("    Card: ENERGY STEAL — " + dp + " energy transferred!", C_GREEN);
        else
            log("    Card effect applied!", C_MUTED);
    }

    // ═══════════════════════════════════════════════════════
    //  REFRESH
    // ═══════════════════════════════════════════════════════
    void refreshAll() {
        Monster player   = game.getPlayer();
        Monster opponent = game.getOpponent();
        Monster current  = game.getCurrent();

        turnBadge.setText("Turn " + turnCounter);
        currentNameLabel.setText(current.getName() + "'s TURN");
        currentNameLabel.setStyle("-fx-font-size: 17px; -fx-font-weight: 900; -fx-text-fill: " +
                (current.getRole() == Role.SCARER ? C_SCARER_LT : C_LAUGHER_LT) + ";");

        fillMonsterPanel(player1Panel, player,   current == player,   true);
        fillMonsterPanel(player2Panel, opponent, current == opponent, false);
        refreshBoard();

        powerupBtn.setDisable(powerupUsedThisTurn);
    }

    void fillMonsterPanel(VBox panel, Monster m, boolean isActive, boolean isLeft) {
        panel.getChildren().clear();
        String accent   = m.getRole() == Role.SCARER ? C_SCARER    : C_LAUGHER;
        String accentLt = m.getRole() == Role.SCARER ? C_SCARER_LT : C_LAUGHER_LT;
        String borderSide = isLeft ? "-fx-border-width: 0 4 0 0;" : "-fx-border-width: 0 0 0 4;";

        panel.setStyle("-fx-background-color: " + C_PANEL + "; -fx-border-color: " +
                (isActive ? accent : C_BORDER) + "; " + borderSide);
        panel.setEffect(isActive ?
                new DropShadow(BlurType.THREE_PASS_BOX, Color.web(accent), 20, 0, 0, 0) : null);

        // ── PLAYER TAG ──
        Label ptl = new Label((isActive ? "●  " : "○  ") + (isLeft ? "PLAYER" : "OPPONENT"));
        ptl.setStyle("-fx-font-size: 11px; -fx-font-weight: 800; -fx-text-fill: " +
                (isActive ? accentLt : C_MUTED) + "; -fx-letter-spacing: 2px;");

        // ── NAME ──
        Label nameL = new Label(m.getName().toUpperCase());
        nameL.setStyle("-fx-font-size: 18px; -fx-font-weight: 900; -fx-text-fill: " + C_TEXT + ";");
        nameL.setWrapText(true);

        // ── TYPE CHIP ──
        String typeName = m.getClass().getSimpleName().toUpperCase();
        String typeEmoji = switch(typeName) {
            case "DASHER" -> "⚡"; case "DYNAMO" -> "💪"; case "MULTITASKER" -> "🌀"; case "SCHEMER" -> "🧠"; default -> "❓";
        };
        Label typeL = chip(typeEmoji + " " + typeName, C_BLUE);

        // ── ROLES (checklist: original role + current role for confusion) ──
        HBox rolesRow = new HBox(5);
        Label origRoleChip = chip("BORN: " + m.getOriginalRole(),
                m.getOriginalRole() == Role.SCARER ? C_SCARER : C_LAUGHER);
        Label currRoleChip = chip("NOW: " + m.getRole(),
                m.getRole() == Role.SCARER ? C_SCARER : C_LAUGHER);
        rolesRow.getChildren().addAll(origRoleChip, currRoleChip);

        // Confusion indicator
        if (m.isConfused()) {
            Label confL = new Label("🌀 CONFUSED");
            confL.setStyle("-fx-font-size: 10px; -fx-text-fill: #ec4899; -fx-font-weight: 800; " +
                    "-fx-background-color: #ec489922; -fx-padding: 2 6; -fx-background-radius: 8px;");
            rolesRow.getChildren().add(confL);
        }

        VBox header = new VBox(4, ptl, nameL, typeL, rolesRow);
        header.setPadding(new Insets(0, 0, 8, 0));
        panel.getChildren().addAll(header, separator());

        // ── ENERGY ──
        panel.getChildren().add(sectionLabel("⚡ ENERGY"));
        StackPane energyStack = new StackPane();
        double pct = Math.max(0, Math.min(1.0, m.getEnergy() / 3000.0));
        ProgressBar bar = new ProgressBar(pct);
        bar.setMaxWidth(Double.MAX_VALUE); bar.setPrefHeight(24);
        String barColor = pct > 0.6 ? C_GREEN : pct > 0.3 ? C_LAUGHER : C_RED;
        bar.setStyle("-fx-accent: " + barColor + "; -fx-control-inner-background: #0f172a; -fx-background-radius: 6px;");
        Label energyVal = new Label(m.getEnergy() + " HP");
        energyVal.setStyle("-fx-font-size: 12px; -fx-font-weight: 900; -fx-text-fill: white;");
        energyStack.getChildren().addAll(bar, energyVal);
        panel.getChildren().add(energyStack);

        panel.getChildren().add(separator());

        // ── STATS ──
        panel.getChildren().add(sectionLabel("STATS"));
        GridPane stats = new GridPane();
        stats.setHgap(12); stats.setVgap(6);
        stats.add(infoLabel("POSITION"), 0, 0);
        stats.add(statValue("Cell " + m.getPosition(), C_TEXT), 1, 0);
        stats.add(infoLabel("ROLE"), 0, 1);
        stats.add(statValue(m.getRole().toString(), accentLt), 1, 1);
        panel.getChildren().addAll(stats, separator());

        // ── STATUS EFFECTS (checklist: durations shown with ×N) ──
        panel.getChildren().add(sectionLabel("ACTIVE EFFECTS"));
        FlowPane statusBox = new FlowPane(5, 5);
        boolean any = false;
        if (m.isShielded())
        { statusBox.getChildren().add(statusChip("🛡 SHIELD", C_GREEN)); any = true; }
        if (m.isFrozen())
        { statusBox.getChildren().add(statusChip("❄ FROZEN", "#60a5fa")); any = true; }
        if (m.isConfused())
        { statusBox.getChildren().add(statusChip("🌀 CONFUSED ×" + m.getConfusionTurns(), "#ec4899")); any = true; }
        if (m instanceof Dasher d && d.getMomentumTurns() > 0)
        { statusBox.getChildren().add(statusChip("⚡ MOMENTUM ×" + d.getMomentumTurns(), C_LAUGHER)); any = true; }
        if (m instanceof MultiTasker mt && mt.getNormalSpeedTurns() > 0)
        { statusBox.getChildren().add(statusChip("🎯 FOCUS ×" + mt.getNormalSpeedTurns(), C_GREEN)); any = true; }
        if (!any) {
            Label none = new Label("NO ACTIVE EFFECTS");
            none.setStyle("-fx-font-size: 10px; -fx-text-fill: " + C_MUTED + "; -fx-font-weight: 600;");
            statusBox.getChildren().add(none);
        }
        panel.getChildren().add(statusBox);

        // ── DESCRIPTION ──
        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS);
        Label descL = new Label(m.getDescription());
        descL.setStyle("-fx-font-size: 10px; -fx-text-fill: " + C_MUTED + "; -fx-font-style: italic;");
        descL.setWrapText(true);
        panel.getChildren().addAll(spacer, separator(), descL);
    }

    Label infoLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 10px; -fx-font-weight: 800; -fx-text-fill: " + C_MUTED + ";");
        return l;
    }

    Label statValue(String text, String color) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 12px; -fx-font-weight: 700; -fx-text-fill: " + color + ";");
        return l;
    }

    // ═══════════════════════════════════════════════════════
    //  WIN SCREEN
    // ═══════════════════════════════════════════════════════
    void showWinScreen(Monster winner) {
        Monster other   = (winner == game.getPlayer()) ? game.getOpponent() : game.getPlayer();
        String accent   = winner.getRole() == Role.SCARER ? C_SCARER    : C_LAUGHER;
        String accentLt = winner.getRole() == Role.SCARER ? C_SCARER_LT : C_LAUGHER_LT;

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: " + C_BG + ";");

        VBox center = new VBox(26);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(60, 100, 60, 100));

        Label go = heading("GAME OVER", 50);
        String wEmoji = winner.getRole() == Role.SCARER ? "👻" : "😂";

        // ── WINNER ANNOUNCEMENT (checklist: name + role) ──
        Label wLabel = new Label(wEmoji + "  " + winner.getName() + " WINS!  " + wEmoji);
        wLabel.setStyle("-fx-font-size: 34px; -fx-font-weight: 900; -fx-text-fill: " + accentLt + ";" +
                "-fx-effect: dropshadow(gaussian, " + accent + ", 22, 0.7, 0, 0);");
        pulse(wLabel);

        // ── WINNER ROLE INFO ──
        Label roleAnn = new Label(
                "Original Role: " + winner.getOriginalRole() +
                        "   |   Final Role: " + winner.getRole() +
                        (winner.isConfused() ? "  (confused)" : ""));
        roleAnn.setStyle("-fx-font-size: 13px; -fx-text-fill: " + C_MUTED + ";");

        // ── FINAL ENERGIES (checklist requirement) ──
        HBox stats = new HBox(30);
        stats.setAlignment(Pos.CENTER);
        stats.getChildren().addAll(
                statCard("🏆 " + winner.getName(), winner.getEnergy() + " HP", C_GREEN),
                statCard("💀 " + other.getName(),  other.getEnergy()  + " HP", C_RED)
        );

        HBox btns = new HBox(16);
        btns.setAlignment(Pos.CENTER);
        Button again = bigBtn("🔄  PLAY AGAIN", C_SCARER);
        Button quit  = outlineBtn("✖  QUIT", C_RED);
        again.setOnAction(e -> { turnCounter = 1; showStartScreen(); });
        quit.setOnAction(e  -> Platform.exit());
        btns.getChildren().addAll(again, quit);

        center.getChildren().addAll(go, wLabel, roleAnn, separator(), stats, separator(), btns);
        root.getChildren().add(center);
        spawnConfetti(root, accentLt);
        primaryStage.setScene(new Scene(root, 960, 680));
    }

    VBox statCard(String title, String value, String color) {
        VBox v = new VBox(6);
        v.setAlignment(Pos.CENTER);
        v.setPadding(new Insets(18, 30, 18, 30));
        v.setStyle("-fx-background-color: " + C_CARD_BG + "; -fx-background-radius: 14px;" +
                "-fx-border-color: " + color + "; -fx-border-width: 2px; -fx-border-radius: 14px;");
        Label t   = new Label(title); t.setStyle("-fx-font-size: 15px; -fx-font-weight: 700; -fx-text-fill: " + C_TEXT + ";");
        Label val = new Label(value); val.setStyle("-fx-font-size: 26px; -fx-font-weight: 900; -fx-text-fill: " + color + ";");
        v.getChildren().addAll(t, val);
        return v;
    }

    // ═══════════════════════════════════════════════════════
    //  POPUPS
    // ═══════════════════════════════════════════════════════
    void showErrorPopup(String msg) {
        Stage pop = popup("⚠️  Action Not Allowed");
        VBox box = popupBox();
        Label icon = new Label("⚠️"); icon.setStyle("-fx-font-size: 44px;");
        Label text = new Label(msg);
        text.setStyle("-fx-font-size: 13px; -fx-text-fill: " + C_RED + "; -fx-wrap-text: true; -fx-text-alignment: center;");
        text.setWrapText(true); text.setTextAlignment(TextAlignment.CENTER); text.setMaxWidth(340);
        Button ok = bigBtn("OK", C_RED);
        ok.setOnAction(e -> pop.close());
        box.getChildren().addAll(icon, text, ok);
        pop.setScene(new Scene(box, 420, 300));
        pop.showAndWait();
    }

    void showFreezePopup(String name) {
        Stage pop = popup("❄️ FROZEN!");
        VBox box = popupBox();
        Label icon = new Label("❄️"); icon.setStyle("-fx-font-size: 52px;");
        Label msg = new Label(name + " is FROZEN!\nThis turn has been skipped.\nThey will move normally next turn.");
        msg.setStyle("-fx-font-size: 16px; -fx-font-weight: 700; -fx-text-fill: #60a5fa; -fx-text-alignment: center;");
        msg.setTextAlignment(TextAlignment.CENTER);
        Button ok = bigBtn("OK", "#3b82f6");
        ok.setOnAction(e -> pop.close());
        box.getChildren().addAll(icon, msg, ok);
        pop.setScene(new Scene(box, 360, 300));
        pop.showAndWait();
    }

    void showRulesPopup() {
        Stage pop = popup("📖 Game Instructions");
        VBox outer = new VBox(12);
        outer.setPadding(new Insets(24, 32, 24, 32));
        outer.setStyle("-fx-background-color: " + C_BG + ";");
        outer.getChildren().add(heading("HOW TO PLAY", 22));

        String[][] rules = {
                {"🎯 Goal",          "Reach cell 99 with ≥ " + Constants.WINNING_ENERGY + " energy, OR drain opponent to 0."},
                {"🎲 Rolling",       "Click EXECUTE TURN. Monster moves by dice roll (modified by type)."},
                {"💫 Powerup",       "Activate before rolling. Costs " + Constants.POWERUP_COST + " energy. Once per turn."},
                {"👻 Scarer Doors",  "Matching role: gain energy for you + stationed teammates. Activates once."},
                {"😂 Laugher Doors", "Same logic for Laughers. Each door activates once."},
                {"🃏 Card Cells",    "Draw: Swap positions, Energy Steal, Shield, Start Over, or Confusion."},
                {"➡️ Conveyor Belt", "Automatically pushes you forward by the displayed value."},
                {"🧦 Contamination", "Moves then applies −" + Constants.SLIP_PENALTY + " energy penalty. Shield blocks it."},
                {"👾 Monster Cell",  "Ally: triggers your powerup free. Enemy: if you have more energy, swap energies."},
                {"🛡 Shield",        "Blocks the next negative energy effect, then breaks."},
                {"🌀 Confusion",     "Both monsters swap roles for N turns (shown in status effects)."},
                {"⚡ Dasher",        "Moves ×2 dice normally. Powerup: ×3 dice for 3 turns."},
                {"💪 Dynamo",        "All energy changes doubled. Powerup: freeze opponent for 1 turn."},
                {"🌀 MultiTasker",   "Moves ×½ dice normally. Powerup: normal speed 2 turns. Each energy +200."},
                {"🧠 Schemer",       "Gains +" + Constants.SCHEMER_STEAL + " on every energy event. Powerup: chain-steal all stationed."},
        };

        for (String[] r : rules) {
            HBox row = new HBox(10);
            Label key = new Label(r[0]);
            key.setStyle("-fx-font-weight: 700; -fx-text-fill: " + C_LAUGHER_LT + "; -fx-min-width: 155px;");
            Label val = new Label(r[1]);
            val.setStyle("-fx-text-fill: " + C_MUTED + "; -fx-wrap-text: true;");
            val.setWrapText(true);
            row.getChildren().addAll(key, val);
            outer.getChildren().add(row);
        }

        Button ok = bigBtn("GOT IT!", C_SCARER);
        ok.setOnAction(e -> pop.close());
        outer.getChildren().addAll(separator(), ok);

        ScrollPane sp = new ScrollPane(outer);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: " + C_BG + "; -fx-background: " + C_BG + ";");
        pop.setScene(new Scene(sp, 640, 560));
        pop.showAndWait();
    }

    // ═══════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════
    game.engine.cells.Cell getCellAt(int idx) {
        Cell[][] cells = game.getBoard().getBoardCells();
        int cols = Constants.BOARD_COLS;
        int row  = idx / cols;
        int col  = idx % cols;
        if (row % 2 == 1) col = cols - 1 - col;
        return cells[row][col];
    }

    String describeLanding(game.engine.cells.Cell c, int pos) {
        if (c instanceof DoorCell d)
            return "Door (" + d.getRole() + ", " + d.getEnergy() + " energy) — " +
                    (d.isActivated() ? "already activated 🔓" : "effect triggered!");
        if (c instanceof CardCell)          return "Card Cell — card drawn and applied!";
        if (c instanceof ConveyorBelt cb)   return "Conveyor Belt → pushed +" + cb.getEffect() + " cells.";
        if (c instanceof ContaminationSock) return "Contamination Sock — −" + Constants.SLIP_PENALTY + " energy!";
        if (c instanceof MonsterCell mc)    return "Monster Cell [" + mc.getCellMonster().getName() + "] — effect triggered!";
        if (pos == 99)                       return "🏆 FINAL CELL REACHED!";
        return "";
    }

    // ── UI FACTORIES ─────────────────────────────────────────
    Stage popup(String title) {
        Stage s = new Stage();
        s.initModality(Modality.APPLICATION_MODAL);
        s.initOwner(primaryStage);
        s.setTitle(title);
        return s;
    }

    VBox popupBox() {
        VBox b = new VBox(18);
        b.setAlignment(Pos.CENTER);
        b.setPadding(new Insets(32, 48, 32, 48));
        b.setStyle("-fx-background-color: " + C_PANEL + ";");
        return b;
    }

    Label heading(String text, int size) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: " + size + "px; -fx-font-weight: 900; -fx-text-fill: " + C_TEXT + ";");
        return l;
    }

    Label muted(String text, int size) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: " + size + "px; -fx-text-fill: " + C_MUTED + ";");
        return l;
    }

    Label sectionLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 10px; -fx-font-weight: 700; -fx-text-fill: " + C_MUTED + "; -fx-letter-spacing: 1px;");
        return l;
    }

    Label infoRow(String key, String val) {
        Label l = new Label(key + ": " + val);
        l.setStyle("-fx-font-size: 11.5px; -fx-text-fill: " + C_MUTED + ";");
        l.setWrapText(true);
        return l;
    }

    Label chip(String text, String color) {
        Label l = new Label(text);
        l.setStyle("-fx-background-color: " + color + "22; -fx-text-fill: " + color + ";" +
                "-fx-font-size: 10px; -fx-font-weight: 700; -fx-padding: 2 7;" +
                "-fx-background-radius: 10px; -fx-border-color: " + color + "66;" +
                "-fx-border-width: 1px; -fx-border-radius: 10px;");
        return l;
    }

    Label statusChip(String text, String color) {
        Label l = new Label(text);
        l.setStyle("-fx-background-color: " + color + "1a; -fx-text-fill: " + color + ";" +
                "-fx-font-size: 10px; -fx-padding: 3 7;" +
                "-fx-background-radius: 7px; -fx-border-color: " + color + "55;" +
                "-fx-border-width: 1px; -fx-border-radius: 7px; -fx-font-weight: 700;");
        return l;
    }

    Button bigBtn(String text, String bg) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + C_TEXT + ";" +
                "-fx-font-size: 15px; -fx-font-weight: 700; -fx-padding: 13px 32px;" +
                "-fx-background-radius: 11px; -fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 8, 0, 0, 3);");
        b.setOnMouseEntered(e -> b.setOpacity(0.82));
        b.setOnMouseExited(e  -> b.setOpacity(1.0));
        return b;
    }

    Button outlineBtn(String text, String color) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: transparent; -fx-text-fill: " + color + ";" +
                "-fx-font-size: 15px; -fx-font-weight: 700; -fx-padding: 12px 30px;" +
                "-fx-background-radius: 11px; -fx-border-color: " + color + ";" +
                "-fx-border-width: 2px; -fx-border-radius: 11px; -fx-cursor: hand;");
        b.setOnMouseEntered(e -> b.setOpacity(0.75));
        b.setOnMouseExited(e  -> b.setOpacity(1.0));
        return b;
    }

    Button ghostBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: transparent; -fx-text-fill: " + C_MUTED + "; -fx-font-size: 13px; -fx-cursor: hand;");
        return b;
    }

    Separator separator() {
        Separator s = new Separator();
        s.setStyle("-fx-background-color: " + C_BORDER + ";");
        return s;
    }

    ScrollPane thinScroll(Node content) {
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return sp;
    }

    void pulse(Node n) {
        ScaleTransition st = new ScaleTransition(Duration.seconds(1.3), n);
        st.setFromX(1.0); st.setToX(1.05);
        st.setFromY(1.0); st.setToY(1.05);
        st.setAutoReverse(true); st.setCycleCount(Animation.INDEFINITE);
        st.play();
    }

    void spawnConfetti(Pane root, String color) {
        for (int i = 0; i < 28; i++) {
            Circle c = new Circle(4 + Math.random() * 6, Color.web(color));
            c.setLayoutX(Math.random() * 960);
            c.setLayoutY(-12);
            root.getChildren().add(0, c);
            TranslateTransition tt = new TranslateTransition(Duration.seconds(2.2 + Math.random() * 1.8), c);
            tt.setByY(720); tt.setByX((Math.random() - 0.5) * 200);
            tt.setDelay(Duration.millis(i * 80)); tt.play();
            FadeTransition ft = new FadeTransition(Duration.seconds(1.8), c);
            ft.setFromValue(1); ft.setToValue(0);
            ft.setDelay(Duration.millis(i * 80 + 1600)); ft.play();
        }
    }
}