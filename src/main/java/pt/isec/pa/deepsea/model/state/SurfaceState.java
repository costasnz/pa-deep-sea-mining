package pt.isec.pa.deepsea.model.state;

import pt.isec.pa.deepsea.model.DeepSeaLog;
import pt.isec.pa.deepsea.model.data.*;

import java.io.Serializable;

public class SurfaceState extends DeepSeaStateAdapter implements Serializable {
    public SurfaceState(DeepSeaContext context, GameData data){
        super(context, data);
    }

    @Override
    public boolean openWorkshop() {
        changeState(DeepSeaState.WORKSHOP);
        return true;
    }

    @Override
    public boolean navigate(Direction dir){
        Ship ship = data.getShip();
        SurfaceGrid sg = data.getSurfaceGrid();

        int newRow = ship.getRow();
        int newCol = ship.getCol();

        switch(dir) {
            case UP -> newRow--;
            case DOWN -> newRow++;
            case LEFT -> newCol--;
            case RIGHT -> newCol++;
        }

        if (newRow < 0 || newRow >= sg.getRows() || newCol < 0
                || newCol >= sg.getCols()) {
            return false;
        }

        ship.consumeFuel(IGameConstants.FUEL_MOVE_SHIP);
        ship.setPosition(newRow, newCol);
        playSound(pt.isec.pa.deepsea.model.data.SoundEvent.SHIP_MOVE);

        DeepSeaLog.getInstance().log("Ship moved to (" + newRow + "," + newCol + ")");

        if(ship.getFuel() <= 0){
            DeepSeaLog.getInstance().log("Ship ran out of fuel — GAME OVER");
            changeState(DeepSeaState.GAME_OVER);
        }

        return true;
    }

    @Override
    public boolean launchDrone(int droneId){
        Ship ship = data.getShip();
        Drone activeDrone = null;

        for(Drone d : ship.getDrones()){
            if(d.getId() == droneId && !d.isDestroyed()) {
                activeDrone = d;
                break;
            }
        }

        if (activeDrone == null) return false;

        int sr = ship.getRow();
        int sc = ship.getCol();

        DescentGrid dg = data.getSurfaceGrid().getDescentGrid(sr, sc);
        SeaFloorGrid sf = data.getSurfaceGrid().getSeaFloorGrid(sr, sc);

        dg.generateObstacles();
        sf.generateMonsters();

        activeDrone.setPosition(0, dg.getCols() / 2);
        activeDrone.resetDamageSequence();
        data.setActiveDrone(activeDrone);

        DeepSeaLog.getInstance().log("Drone " + droneId + " launched at (" + sr + "," + sc + ")");

        changeState(DeepSeaState.DESCENT);
        return true;
    }

    @Override
    public DeepSeaState getState() {
        return DeepSeaState.SURFACE;
    }
}
