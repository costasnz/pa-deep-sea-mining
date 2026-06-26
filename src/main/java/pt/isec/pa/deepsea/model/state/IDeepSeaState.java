package pt.isec.pa.deepsea.model.state;

import pt.isec.pa.deepsea.model.data.Direction;

public interface IDeepSeaState {
    // Surface
    boolean navigate(Direction dir);
    boolean openWorkshop();
    boolean launchDrone(int droneId);

    // Workshop
    boolean selectDrone(int droneId);
    boolean refuelDrone(int amount);
    boolean repairDrone();
    boolean upgradeFuel(int mineralCost);
    boolean upgradeHull(int mineralCost);
    boolean exitWorkshop();

    // Descent / Ascent
    boolean moveDrone(Direction dir);
    boolean startAscent();

    // Sea floor
    boolean collectMineral();
    boolean collectArtifact();

    // Puzzle
    boolean slidePuzzle(Direction dir);

    // Common
    DeepSeaState getState();
}