package pt.isec.pa.deepsea.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import pt.isec.pa.deepsea.model.DeepSeaManager;
import pt.isec.pa.deepsea.model.DroneInfo;
import pt.isec.pa.deepsea.model.data.IGameConstants;
import pt.isec.pa.deepsea.model.state.DeepSeaState;

/**
 * Painel da oficina (estado {@link DeepSeaState#WORKSHOP}).
 *
 * <p>Permite ao jogador, com o navio à superfície, selecionar um drone e
 * reabastecê-lo, repará-lo ou melhorar os seus máximos de combustível e casco.
 * Segue o modelo MVC@PA: regista um listener via Property Changes em
 * {@link DeepSeaManager} e redesenha-se em {@link #update()}.</p>
 *
 * <p>Atalhos de teclado: 1/2/3 (selecionar drone), ESC (sair da oficina).
 * As restantes ações fazem-se pelos botões.</p>
 */
public class WorkshopPane extends BorderPane {

    private final DeepSeaManager manager;

    private Label lblTitle;
    private Label lblShipFuel;
    private Label lblShipMinerals;
    private Label lblActiveDrone;
    private Label lblDroneFuel;
    private Label lblDroneHull;
    private ProgressBar barDroneFuel;
    private ProgressBar barDroneHull;
    private HBox droneButtonsBox;
    private Button btnRefuel20;
    private Button btnRefuel50;
    private Button btnRefuelMax;
    private Button btnRepair;
    private Button btnUpgradeFuel;
    private Button btnUpgradeHull;
    private Button btnExit;

    /**
     * Constrói o painel e regista listeners do modelo.
     * @param manager facade do modelo de dados
     */
    public WorkshopPane(DeepSeaManager manager) {
        this.manager = manager;
        createViews();
        registerHandlers();
        update();
    }

    private void createViews() {
        setStyle("-fx-background-color: linear-gradient(to bottom, #0a1f3a, #061226);");
        setPadding(new Insets(24));
        setFocusTraversable(true);

        lblTitle = new Label("OFICINA");
        lblTitle.setFont(Font.font("Monospace", FontWeight.BOLD, 28));
        lblTitle.setTextFill(Color.web("#22d3ee"));

        lblShipFuel = makeInfoLabel();
        lblShipMinerals = makeInfoLabel();

        HBox shipInfo = new HBox(20, lblShipFuel, lblShipMinerals);
        shipInfo.setAlignment(Pos.CENTER);

        VBox header = new VBox(8, lblTitle, shipInfo);
        header.setAlignment(Pos.CENTER);
        setTop(header);

        // --- Drone selection ---
        Label droneTitle = new Label("Selecionar Drone");
        droneTitle.setTextFill(Color.web("#a5b4fc"));
        droneTitle.setFont(Font.font("Monospace", FontWeight.BOLD, 14));

        droneButtonsBox = new HBox(12);
        droneButtonsBox.setAlignment(Pos.CENTER);

        lblActiveDrone = makeInfoLabel();
        lblActiveDrone.setFont(Font.font("Monospace", FontWeight.BOLD, 14));
        lblActiveDrone.setTextFill(Color.web("#fef08a"));

        lblDroneFuel = makeInfoLabel();
        barDroneFuel = new ProgressBar(0);
        barDroneFuel.setPrefWidth(360);
        barDroneFuel.setStyle("-fx-accent: #34d399;");

        lblDroneHull = makeInfoLabel();
        barDroneHull = new ProgressBar(0);
        barDroneHull.setPrefWidth(360);
        barDroneHull.setStyle("-fx-accent: #f87171;");

        // --- Action buttons ---
        btnRefuel20  = makeButton("Refuel +20");
        btnRefuel50  = makeButton("Refuel +50");
        btnRefuelMax = makeButton("Refuel Max");
        btnRepair    = makeButton("Repair — custo " + IGameConstants.DRONE_REPAIR_FUEL_COST + " fuel");
        btnUpgradeFuel = makeButton("Upgrade Max Fuel +" + IGameConstants.UPGRADE_FUEL_BONUS
                + " — " + IGameConstants.UPGRADE_FUEL_COST_MINERALS + " min.");
        btnUpgradeHull = makeButton("Upgrade Max Hull +" + IGameConstants.UPGRADE_HULL_BONUS
                + " — " + IGameConstants.UPGRADE_HULL_COST_MINERALS + " min.");
        btnExit = makeButton("Sair da Oficina (ESC)");
        btnExit.setStyle(btnExit.getStyle() + "; -fx-background-color: #7f1d1d;");

        HBox refuelRow = new HBox(10, btnRefuel20, btnRefuel50, btnRefuelMax);
        refuelRow.setAlignment(Pos.CENTER);
        HBox upgradeRow = new HBox(10, btnUpgradeFuel, btnUpgradeHull);
        upgradeRow.setAlignment(Pos.CENTER);

        VBox actions = new VBox(10,
                droneTitle,
                droneButtonsBox,
                new Separator(),
                lblActiveDrone,
                lblDroneFuel, barDroneFuel,
                lblDroneHull, barDroneHull,
                new Separator(),
                refuelRow,
                btnRepair,
                upgradeRow,
                new Separator(),
                btnExit
        );
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(20));
        actions.setMaxWidth(420);
        actions.setStyle(
                "-fx-background-color: rgba(20, 35, 60, 0.85); " +
                        "-fx-background-radius: 12; " +
                        "-fx-border-color: #22d3ee; " +
                        "-fx-border-radius: 12;"
        );

        StackPane center = new StackPane(actions);
        center.setAlignment(Pos.CENTER);
        setCenter(center);
    }

    private void registerHandlers() {
        manager.addPropertyChangeListener(DeepSeaManager.PROP_STATE, _ -> update());

        btnRefuel20.setOnAction(e -> { manager.refuelDrone(20); requestFocus(); });
        btnRefuel50.setOnAction(e -> { manager.refuelDrone(50); requestFocus(); });
        btnRefuelMax.setOnAction(e -> { manager.refuelDrone(refuelToMax()); requestFocus(); });
        btnRepair.setOnAction(e -> { manager.repairDrone(); requestFocus(); });
        btnUpgradeFuel.setOnAction(e -> {
            manager.upgradeFuel(IGameConstants.UPGRADE_FUEL_COST_MINERALS);
            requestFocus();
        });
        btnUpgradeHull.setOnAction(e -> {
            manager.upgradeHull(IGameConstants.UPGRADE_HULL_COST_MINERALS);
            requestFocus();
        });
        btnExit.setOnAction(e -> manager.exitWorkshop());

        setOnKeyPressed(this::handleKey);
        setOnMouseClicked(e -> requestFocus());
    }

    private void handleKey(KeyEvent e) {
        if (manager.getState() != DeepSeaState.WORKSHOP) return;
        switch (e.getCode()) {
            case DIGIT1, NUMPAD1 -> manager.selectDrone(1);
            case DIGIT2, NUMPAD2 -> manager.selectDrone(2);
            case DIGIT3, NUMPAD3 -> manager.selectDrone(3);
            case ESCAPE          -> manager.exitWorkshop();
        }
    }

    private int refuelToMax() {
        int gap = manager.getDroneMaxFuel() - manager.getDroneFuel();
        return Math.max(0, Math.min(gap, manager.getShipFuel()));
    }

    /** Redesenha o painel com o estado atual do modelo. */
    private void update() {
        boolean visible = (manager.getState() == DeepSeaState.WORKSHOP);
        setVisible(visible);
        if (!visible) return;

        lblShipFuel.setText("Navio — Combustível: " + manager.getShipFuel());
        lblShipMinerals.setText("Minérios: " + manager.getShipMinerals());

        // Drone selector buttons (rebuild — drone count is small)
        droneButtonsBox.getChildren().clear();
        int activeId = manager.getActiveDroneId();
        for (DroneInfo d : manager.getShipDrones()) {
            Button b = makeButton("#" + d.id()
                    + (d.destroyed() ? " ✗" : "")
                    + "  F:" + d.fuel() + "/" + d.maxFuel()
                    + "  H:" + d.hullIntegrity() + "/" + d.maxHull());
            b.setDisable(d.destroyed());
            if (d.id() == activeId) {
                b.setStyle(b.getStyle() + "; -fx-background-color: #0e7490; -fx-border-color: #fef08a;");
            }
            b.setOnAction(e -> { manager.selectDrone(d.id()); requestFocus(); });
            droneButtonsBox.getChildren().add(b);
        }

        boolean hasActive = (activeId > 0);
        if (hasActive) {
            int dFuel = manager.getDroneFuel();
            int dMaxFuel = manager.getDroneMaxFuel();
            int dHull = manager.getDroneHull();
            int dMaxHull = manager.getDroneMaxHull();

            lblActiveDrone.setText("Drone Ativo: #" + activeId);
            lblDroneFuel.setText("Combustível: " + dFuel + "/" + dMaxFuel);
            barDroneFuel.setProgress(dMaxFuel > 0 ? (double) dFuel / dMaxFuel : 0);
            lblDroneHull.setText("Casco: " + dHull + "/" + dMaxHull);
            barDroneHull.setProgress(dMaxHull > 0 ? (double) dHull / dMaxHull : 0);
        } else {
            lblActiveDrone.setText("Selecione um drone");
            lblDroneFuel.setText("Combustível: ---");
            barDroneFuel.setProgress(0);
            lblDroneHull.setText("Casco: ---");
            barDroneHull.setProgress(0);
        }

        btnRefuel20.setDisable(!hasActive || manager.getShipFuel() < 20);
        btnRefuel50.setDisable(!hasActive || manager.getShipFuel() < 50);
        btnRefuelMax.setDisable(!hasActive || refuelToMax() <= 0);
        btnRepair.setDisable(!hasActive
                || manager.getShipFuel() < IGameConstants.DRONE_REPAIR_FUEL_COST
                || manager.getDroneHull() >= manager.getDroneMaxHull());
        btnUpgradeFuel.setDisable(!hasActive
                || manager.getShipMinerals() < IGameConstants.UPGRADE_FUEL_COST_MINERALS);
        btnUpgradeHull.setDisable(!hasActive
                || manager.getShipMinerals() < IGameConstants.UPGRADE_HULL_COST_MINERALS);
    }

    private Label makeInfoLabel() {
        Label l = new Label();
        l.setTextFill(Color.web("#e5e7eb"));
        l.setFont(Font.font("Monospace", 13));
        return l;
    }

    private Button makeButton(String text) {
        Button b = new Button(text);
        b.setFont(Font.font("Monospace", 12));
        b.setStyle(
                "-fx-background-color: #1e3a8a; " +
                        "-fx-text-fill: white; " +
                        "-fx-background-radius: 6; " +
                        "-fx-padding: 6 12 6 12;"
        );
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }
}
