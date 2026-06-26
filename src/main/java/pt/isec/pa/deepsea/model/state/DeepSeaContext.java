package pt.isec.pa.deepsea.model.state;

import pt.isec.pa.deepsea.model.data.Artifact;
import pt.isec.pa.deepsea.model.data.DescentGrid;
import pt.isec.pa.deepsea.model.data.Direction;
import pt.isec.pa.deepsea.model.data.Drone;
import pt.isec.pa.deepsea.model.data.GameData;
import pt.isec.pa.deepsea.model.data.IGridElement;
import pt.isec.pa.deepsea.model.data.MarineAnimal;
import pt.isec.pa.deepsea.model.data.Mineral;
import pt.isec.pa.deepsea.model.data.Monster;
import pt.isec.pa.deepsea.model.data.Rock;
import pt.isec.pa.deepsea.model.data.SoundEvent;
import pt.isec.pa.deepsea.model.data.Stream;
import pt.isec.pa.deepsea.model.DroneInfo;
import java.io.Serial;
import java.io.Serializable;

public class DeepSeaContext implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private GameData data;
    private IDeepSeaState currentState;
    private SoundEvent pendingSound = null; // som pendente para a UI tocar

    public DeepSeaContext() {
        this.data = new GameData();
        this.currentState = DeepSeaState.SURFACE.createState(this, data);
    }

    // Action delegation
    public boolean navigate(Direction dir)      { return currentState.navigate(dir); }
    public boolean openWorkshop()               { return currentState.openWorkshop(); }
    public boolean launchDrone(int droneId)     { return currentState.launchDrone(droneId); }
    public boolean selectDrone(int droneId)     { return currentState.selectDrone(droneId); }
    public boolean refuelDrone(int amount)      { return currentState.refuelDrone(amount); }
    public boolean repairDrone()                { return currentState.repairDrone(); }
    public boolean upgradeFuel(int mineralCost) { return currentState.upgradeFuel(mineralCost); }
    public boolean upgradeHull(int mineralCost) { return currentState.upgradeHull(mineralCost); }
    public boolean exitWorkshop()               { return currentState.exitWorkshop(); }
    public boolean moveDrone(Direction dir)     { return currentState.moveDrone(dir); }
    public boolean startAscent()                { return currentState.startAscent(); }
    public boolean collectMineral()             { return currentState.collectMineral(); }
    public boolean collectArtifact()            { return currentState.collectArtifact(); }
    public boolean slidePuzzle(Direction dir)   { return currentState.slidePuzzle(dir); }

    // Getters
    public int getShipRow()        { return data.getShip().getRow(); }
    public int getShipCol()        { return data.getShip().getCol(); }
    public int getDroneRow()       { return data.getActiveDrone() != null ? data.getActiveDrone().getRow() : -1; }
    public int getDroneCol()       { return data.getActiveDrone() != null ? data.getActiveDrone().getCol() : -1; }
    public int getDroneCount()     { return data.getShip().getDrones().size(); }
    public int getArtifactCount()  { return data.getShip().getCollectedArtifacts().size(); }
    public int getCarriedMinerals(){ return data.getActiveDrone() != null ? data.getActiveDrone().getCarriedMinerals() : 0; }
    public int getPuzzleMovesLeft(){ return data.getPuzzle().getMovesLeft(); }
    public int[][] getPuzzleBoard(){ return data.getPuzzle().getBoard(); }
    public int getPuzzleEmptyRow() { return data.getPuzzle().getEmptyRow(); }
    public int getPuzzleEmptyCol() { return data.getPuzzle().getEmptyCol(); }
    public int getSeaFloorRows()   { return data.getSeaFloorGrid().getRows(); }
    public int getSeaFloorCols()   { return data.getSeaFloorGrid().getCols(); }
    public boolean isSeaFloorVisited(int r, int c) { return data.getSeaFloorGrid().isVisited(r, c); }
    public int getShipFuel()       { return data.getShip().getFuel(); }
    public int getDroneFuel()      { return data.getActiveDrone() != null ? data.getActiveDrone().getFuel() : 0; }
    public int getDroneIntegrity() { return data.getActiveDrone() != null ? data.getActiveDrone().getHullIntegrity() : 0; }
    public int getShipMinerals()   { return data.getShip().getMinerals(); }
    public int getActiveDroneId()  { return data.getActiveDrone() != null ? data.getActiveDrone().getId() : -1; }
    public int getDroneMaxFuel()   { return data.getActiveDrone() != null ? data.getActiveDrone().getMaxFuel() : 0; }
    public int getDroneMaxHull()   { return data.getActiveDrone() != null ? data.getActiveDrone().getMaxHull() : 0; }

    public boolean hasArtifactBelow(int r, int c) {
        return data.getSurfaceGrid().hasArtifactBelow(r, c);
    }

    public String getSeaFloorElementType(int r, int c) {
        IGridElement el = data.getSeaFloorGrid().getElementAt(r, c);
        if (el instanceof Mineral)  return "MINERAL";
        if (el instanceof Artifact) return "ARTIFACT";
        if (el instanceof Monster)  return "MONSTER";
        return null;
    }

    public String getDescentElementType(int r, int c) {
        int sr = data.getShip().getRow();
        int sc = data.getShip().getCol();
        DescentGrid dg = data.getSurfaceGrid().getDescentGrid(sr, sc);
        if (dg == null) return null;
        IGridElement el = dg.getElementat(r, c);
        if (el instanceof Rock)         return "ROCK";
        if (el instanceof MarineAnimal) return "ANIMAL";
        if (el instanceof Stream)       return "STREAM";
        return null;
    }

    public java.util.List<DroneInfo> getShipDrones() {
        java.util.List<Drone> drones = new java.util.ArrayList<>(data.getShip().getDrones());
        drones.sort(java.util.Comparator.comparingInt(Drone::getId));
        return DroneInfo.convertList(drones);
    }

    // State transition
    void changeState(DeepSeaState newState) {
        this.currentState = newState.createState(this, data);
    }

    public DeepSeaState getState() {
        return currentState.getState();
    }

    // ============================================================
    // SOM — fila de eventos sonoros para a UI consumir
    // ============================================================

    /**
     * Regista um evento sonoro pendente (chamado pelos estados via playSound).
     */
    void queueSound(SoundEvent event) {
        this.pendingSound = event;
    }

    /**
     * Consome e retorna o evento sonoro pendente.
     * Retorna null se não há som pendente.
     */
    public SoundEvent consumeSoundEvent() {
        SoundEvent s = pendingSound;
        pendingSound = null;
        return s;
    }
}