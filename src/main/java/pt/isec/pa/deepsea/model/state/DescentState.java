package pt.isec.pa.deepsea.model.state;

import pt.isec.pa.deepsea.model.DeepSeaLog;
import pt.isec.pa.deepsea.model.data.*;

import java.io.Serializable;

public class DescentState extends DeepSeaStateAdapter implements Serializable {
    public DescentState(DeepSeaContext context, GameData data){
        super(context, data);
    }

    @Override
    public boolean moveDrone(Direction dir){
        Drone drone = data.getActiveDrone();
        if (drone == null) return false;

        Ship ship = data.getShip();
        DescentGrid dg = data.getSurfaceGrid().getDescentGrid(ship.getRow(), ship.getCol());

        int newRow = drone.getRow();
        int newCol = drone.getCol();

        switch (dir){
            case UP -> newRow--;
            case DOWN -> newRow++;
            case LEFT -> newCol--;
            case RIGHT -> newCol++;
        }

        if (newRow < 0 || newRow >= dg.getRows() ||
                newCol < 0 || newCol >= dg.getCols()){
            return false;
        }

        if(dg.isRock(newRow, newCol)){
            drone.takeDamage(0);
            DeepSeaLog.getInstance().log(
                    "Drone hit rock at (" + newRow + "," + newCol + ") — hull: " + drone.getHullIntegrity()
            );
            playSound(pt.isec.pa.deepsea.model.data.SoundEvent.ROCK_HIT);
            if(checkDroneLost(drone)) return true;
            return false;
        }

        IGridElement element = dg.getElementat(newRow, newCol);
        int fuelCost = IGameConstants.FUEL_MOVE_DRONE;

        if (element instanceof MarineAnimal){
            drone.takeDamage(0);
            DeepSeaLog.getInstance().log(
                    "Drone hit marine animal at (" + newRow + "," + newCol +
                            ") — hull: " + drone.getHullIntegrity()
            );
            playSound(pt.isec.pa.deepsea.model.data.SoundEvent.ANIMAL_HIT);
        } else if (element instanceof Stream){
            fuelCost = IGameConstants.FUEL_MOVE_DRONE_CURRENT;
            DeepSeaLog.getInstance().log(
                    "Drone in current at (" + newRow + "," + newCol +
                            ") — fuel cost doubled"
            );
            playSound(pt.isec.pa.deepsea.model.data.SoundEvent.DRONE_MOVE);
        } else {
            playSound(pt.isec.pa.deepsea.model.data.SoundEvent.DRONE_MOVE);
        }

        drone.setPosition(newRow, newCol);
        drone.consumeFuel(fuelCost);

        if(checkDroneLost(drone)) return true;

        if(newRow == dg.getRows() - 1){
            SeaFloorGrid sf = data.getSurfaceGrid().getSeaFloorGrid(ship.getRow(), ship.getCol());
            drone.setPosition(sf.getRows() / 2, sf.getCols() / 2);
            sf.reveal(drone.getRow(), drone.getCol());
            DeepSeaLog.getInstance().log("Drone reached the sea floor");
            changeState(DeepSeaState.SEAFLOOR);
        }

        return true;
    }

    private boolean checkDroneLost(Drone drone){
        Ship ship = data.getShip();
        if (drone.isDestroyed() || drone.getFuel() <= 0){
            String reason = drone.isDestroyed() ? "hull destroyed" : "out of fuel";
            DeepSeaLog.getInstance().log("Drone " + drone.getId() + " lost in descent: " + reason);
            playSound(pt.isec.pa.deepsea.model.data.SoundEvent.DRONE_LOST);
            ship.removeDrone(drone);
            data.setActiveDrone(null);
            if(ship.getActiveDroneCount() <= 0){
                DeepSeaLog.getInstance().log("All drones lost — GAME OVER");
                changeState(DeepSeaState.GAME_OVER);
            } else {
                changeState(DeepSeaState.SURFACE);
            }
            return true;
        }
        return false;
    }

    @Override
    public DeepSeaState getState(){
        return DeepSeaState.DESCENT;
    }
}