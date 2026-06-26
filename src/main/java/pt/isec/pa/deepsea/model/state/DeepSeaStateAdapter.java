package pt.isec.pa.deepsea.model.state;

import pt.isec.pa.deepsea.model.data.Direction;
import pt.isec.pa.deepsea.model.data.GameData;

import java.io.Serializable;

public abstract class DeepSeaStateAdapter implements IDeepSeaState, Serializable {
    protected DeepSeaContext context;
    protected GameData data;

    protected DeepSeaStateAdapter(DeepSeaContext context, GameData data) {
        this.context = context;
        this.data = data;
    }

    // Default implementations
    @Override public boolean navigate(Direction dir)      { return false; }
    @Override public boolean openWorkshop()               { return false; }
    @Override public boolean launchDrone(int droneId)     { return false; }
    @Override public boolean selectDrone(int droneId)     { return false; }
    @Override public boolean refuelDrone(int amount)      { return false; }
    @Override public boolean repairDrone()                { return false; }
    @Override public boolean upgradeFuel(int mineralCost) { return false; }
    @Override public boolean upgradeHull(int mineralCost) { return false; }
    @Override public boolean exitWorkshop()               { return false; }
    @Override public boolean moveDrone(Direction dir)     { return false; }
    @Override public boolean startAscent()                { return false; }
    @Override public boolean collectMineral()             { return false; }
    @Override public boolean collectArtifact()            { return false; }
    @Override public boolean slidePuzzle(Direction dir)   { return false; }

    protected void changeState(DeepSeaState newState) {
        context.changeState(newState);
    }


protected void playSound(pt.isec.pa.deepsea.model.data.SoundEvent event) {
    context.queueSound(event);
}

}