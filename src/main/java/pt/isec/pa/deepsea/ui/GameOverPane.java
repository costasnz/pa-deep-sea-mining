package pt.isec.pa.deepsea.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import pt.isec.pa.deepsea.model.DeepSeaManager;
import pt.isec.pa.deepsea.model.data.IGameConstants;
import pt.isec.pa.deepsea.model.state.DeepSeaState;

/**
 * Painel de fim de jogo (estado {@link DeepSeaState#GAME_OVER}).
 */
public class GameOverPane extends BorderPane {

    private final DeepSeaManager manager;

    private Label lblOutcome;
    private Label lblArtifacts;
    private Button btnNewGame;

    public GameOverPane(DeepSeaManager manager) {
        this.manager = manager;
        createViews();
        registerHandlers();
        update();
    }

    private void createViews() {
        setStyle("-fx-background-color: linear-gradient(to bottom, #1f0712, #050505);");
        setPadding(new Insets(24));
        setFocusTraversable(true);

        Label lblTitle = new Label("GAME OVER");
        lblTitle.setFont(Font.font("Monospace", FontWeight.BOLD, 44));
        lblTitle.setTextFill(Color.web("#f87171"));

        lblOutcome = new Label();
        lblOutcome.setFont(Font.font("Monospace", FontWeight.BOLD, 18));

        lblArtifacts = new Label();
        lblArtifacts.setFont(Font.font("Monospace", 14));
        lblArtifacts.setTextFill(Color.web("#e5e7eb"));

        btnNewGame = new Button("Novo Jogo");
        btnNewGame.setFont(Font.font("Monospace", FontWeight.BOLD, 14));
        btnNewGame.setStyle(
                "-fx-background-color: #16a34a; " +
                        "-fx-text-fill: white; " +
                        "-fx-background-radius: 6; " +
                        "-fx-padding: 10 24 10 24;"
        );

        VBox box = new VBox(14, lblTitle, lblOutcome, lblArtifacts, btnNewGame);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(40));
        box.setMaxWidth(520);
        box.setStyle(
                "-fx-background-color: rgba(30, 10, 15, 0.85); " +
                        "-fx-background-radius: 14; " +
                        "-fx-border-color: #f87171; " +
                        "-fx-border-radius: 14;"
        );

        StackPane wrap = new StackPane(box);
        wrap.setAlignment(Pos.CENTER);
        setCenter(wrap);
    }

    private void registerHandlers() {
        manager.addPropertyChangeListener(DeepSeaManager.PROP_STATE, _ -> update());
        btnNewGame.setOnAction(e -> manager.newGame());
        setOnKeyPressed(this::handleKey);
        setOnMouseClicked(e -> requestFocus());
    }

    private void handleKey(KeyEvent e) {
        if (manager.getState() != DeepSeaState.GAME_OVER) return;
        switch (e.getCode()) {
            case ENTER, SPACE, N -> manager.newGame();
        }
    }

    private void update() {
        boolean visible = (manager.getState() == DeepSeaState.GAME_OVER);
        setVisible(visible);
        if (!visible) return;

        int artifacts = manager.getArtifactCount();
        int target = IGameConstants.NUM_ARTIFACTS;
        boolean victory = artifacts >= target;

        lblOutcome.setText(victory ? "VITÓRIA" : "DERROTA");
        lblOutcome.setTextFill(victory ? Color.web("#34d399") : Color.web("#fef08a"));

        lblArtifacts.setText("Artefactos recuperados: " + artifacts + " / " + target);
    }
}
