package pt.isec.pa.deepsea.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import pt.isec.pa.deepsea.model.DeepSeaManager;
import pt.isec.pa.deepsea.model.data.IGameConstants;
import pt.isec.pa.deepsea.model.state.DeepSeaState;

/**
 * Caixa lateral com a informação geral do jogo.
 *
 * <p>Mostra o estado atual da FSM, combustível do navio, número de drones,
 * minérios e artefactos recolhidos, e — quando há um drone ativo — o seu id,
 * combustível e integridade do casco, em barras de progresso. Segue o modelo
 * MVC@PA: regista um listener de Property Changes em {@link DeepSeaManager}
 * e redesenha-se em {@link #update()}.</p>
 */
public class InfoPanel extends VBox {
    private final DeepSeaManager manager;

    private Label lblState;
    private Label lblShipFuel;
    private ProgressBar fuelBar;
    private Label lblDrones;
    private Label lblMinerals;
    private Label lblArtifacts;

    private Label lblDroneTitle;
    private Label lblDroneId;
    private Label lblDroneFuel;
    private ProgressBar droneFuelBar;
    private Label lblDroneHull;
    private ProgressBar droneHullBar;

    /**
     * Constrói a caixa lateral e regista o listener do modelo.
     * @param manager facade do modelo de dados
     */
    public InfoPanel(DeepSeaManager manager){
        this.manager = manager;
        createViews();
        registerHandlers();
        update();
    }

    private void createViews(){
        setSpacing(8);
        setPadding(new Insets(15));
        setPrefWidth(220);
        setStyle("-fx-background-color: #0d1b2a;");

        //header

        Label header = createTitle("DEEP SEA MINING");
        header.setFont(Font.font("Monospace", FontWeight.BOLD, 13));

        lblState = createLabel("Estado: SURFACE");
        lblState.setTextFill(Color.CYAN);

        Label shipTitle = createTitle("-- NAVIO --");

        lblShipFuel = createLabel("Combustível: 1000");
        fuelBar = new ProgressBar(1.0);
        fuelBar.setPrefWidth(190);
        fuelBar.setStyle("-fx-accent: #22d3ee;");

        lblDrones = createLabel("Drones: 3/3");
        lblMinerals = createLabel("Minérios: 0");
        lblArtifacts = createLabel("Artefactos: 0/" + IGameConstants.NUM_ARTIFACTS);

        lblDroneTitle = createTitle("-- DRONE --");

        lblDroneId = createLabel("Drone: ---");
        lblDroneFuel = createLabel("Fuel: ---");
        droneFuelBar = new ProgressBar(0);
        droneFuelBar.setPrefWidth(190);
        droneFuelBar.setStyle("-fx-accent: #34d399;");

        lblDroneHull = createLabel("Casco: ---");
        droneHullBar = new ProgressBar(0);
        droneHullBar.setPrefWidth(190);
        droneHullBar.setStyle("-fx-accent: #f87171;");

        getChildren().addAll(
                header,
                new Separator(),
                lblState,
                new Separator(),
                shipTitle,
                lblShipFuel, fuelBar,
                lblDrones, lblMinerals, lblArtifacts,
                new Separator(),
                lblDroneTitle,
                lblDroneId,
                lblDroneFuel, droneFuelBar,
                lblDroneHull, droneHullBar
        );
    }

    private void registerHandlers(){
        manager.addPropertyChangeListener(DeepSeaManager.PROP_STATE, _ -> update());
    }

    private void update(){
        DeepSeaState state = manager.getState();
        lblState.setText("Estado: " + state);

        switch (state) {
            case SURFACE   -> lblState.setTextFill(Color.CYAN);
            case WORKSHOP  -> lblState.setTextFill(Color.YELLOW);
            case DESCENT   -> lblState.setTextFill(Color.ORANGE);
            case ASCENT    -> lblState.setTextFill(Color.ORANGE);
            case SEAFLOOR  -> lblState.setTextFill(Color.LIMEGREEN);
            case PUZZLE    -> lblState.setTextFill(Color.MAGENTA);
            case GAME_OVER -> lblState.setTextFill(Color.RED);
        }

        int shipFuel = manager.getShipFuel();
        lblShipFuel.setText("Combustível: " + shipFuel);
        fuelBar.setProgress((double) shipFuel / IGameConstants.SHIP_INITIAL_FUEL);

        lblDrones.setText("Drones: " + manager.getDroneCount() + "/" + IGameConstants.NUM_DRONES);

        int carried = manager.getCarriedMinerals();
        lblMinerals.setText("Minérios: " + manager.getShipMinerals()
                + (carried > 0 ? " (+" + carried + " drone)" : ""));
        lblArtifacts.setText("Artefactos: " + manager.getArtifactCount()
                + "/" + IGameConstants.NUM_ARTIFACTS);


        boolean hasDrone = (state == DeepSeaState.DESCENT ||
                state == DeepSeaState.ASCENT ||
                state == DeepSeaState.SEAFLOOR ||
                state == DeepSeaState.PUZZLE);

        if(hasDrone && manager.getDroneRow() >= 0){
            lblDroneId.setText("Drone: #" + manager.getActiveDroneId());

            int dFuel = manager.getDroneFuel();
            int dMaxFuel = manager.getDroneMaxFuel();
            lblDroneFuel.setText("Combustível: " + dFuel + "/" + dMaxFuel);
            droneFuelBar.setProgress(dMaxFuel > 0 ? (double) dFuel /dMaxFuel : 0);

            int dHull = manager.getDroneHull();
            int dMaxHull = manager.getDroneMaxHull();
            lblDroneHull.setText("Hull: " + dHull + "/" + dMaxHull);
            droneHullBar.setProgress(dMaxHull > 0 ? (double) dHull / dMaxHull : 0);

            if (dHull < dMaxHull * 0.25) {
                droneHullBar.setStyle("-fx-accent: #f87171;"); // vermelho
            } else if (dHull < dMaxHull * 0.5) {
                droneHullBar.setStyle("-fx-accent: #fbbf24;"); // amarelo
            } else {
                droneHullBar.setStyle("-fx-accent: #34d399;"); // verde
            }
        } else {
            lblDroneId.setText("Drone: ---");
            lblDroneFuel.setText("Fuel: ---");
            droneFuelBar.setProgress(0);
            lblDroneHull.setText("Casco: ---");
            droneHullBar.setProgress(0);
        }
    }

    private Label createLabel(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.rgb(200, 210, 225));
        l.setFont(Font.font("Monospace", 11));
        return l;
    }

    private Label createTitle(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.rgb(100, 160, 220));
        l.setFont(Font.font("Monospace", FontWeight.BOLD, 11));
        return l;
    }
}

