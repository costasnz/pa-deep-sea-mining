package pt.isec.pa.deepsea.model.state;

import pt.isec.pa.deepsea.model.data.*;
import pt.isec.pa.deepsea.model.DeepSeaLog;

import java.io.Serializable;

public class WorkshopState extends DeepSeaStateAdapter implements Serializable {

    public WorkshopState(DeepSeaContext context, GameData data){
        super(context, data);
    }

    @Override
    public boolean selectDrone(int droneId){
        Ship ship = data.getShip();
        for(Drone d : ship.getDrones()) {
            if(d.getId() == droneId && !d.isDestroyed()){
                data.setActiveDrone(d);
                DeepSeaLog.getInstance().log("Workshop: selected drone " + droneId);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean refuelDrone(int amount){
        Ship ship = data.getShip();
        Drone drone = data.getActiveDrone();
        if (drone == null || amount <= 0) return false;
        if (ship.getFuel() < amount) return false;
        ship.consumeFuel(amount);
        drone.addFuel(amount);
        DeepSeaLog.getInstance().log("Workshop: refueled drone " + drone.getId() + " with " + amount + " fuel");
        return true;
    }

    @Override
    public boolean repairDrone(){
        Ship ship = data.getShip();
        Drone drone = data.getActiveDrone();
        if(drone == null || drone.isDestroyed()) return false;
        if (drone.getHullIntegrity() >= drone.getMaxHull()) return false;
        ship.consumeFuel(IGameConstants.DRONE_REPAIR_FUEL_COST);
        drone.repair(drone.getMaxHull());
        DeepSeaLog.getInstance().log("Workshop: repaired drone " + drone.getId());
        return true;
    }

    @Override
    public boolean upgradeFuel(int mineralCost) {
        Ship ship = data.getShip();
        Drone drone = data.getActiveDrone();
        if (drone == null) return false;
        int cost = IGameConstants.UPGRADE_FUEL_COST_MINERALS;
        if (!ship.consumeMinerals(cost)) return false;
        drone.upgradeMaxFuel(IGameConstants.UPGRADE_FUEL_BONUS);
        DeepSeaLog.getInstance().log("Workshop: upgraded drone " + drone.getId()
                + " max fuel (+" + IGameConstants.UPGRADE_FUEL_BONUS
                + ", cost " + cost + " minerals)");
        return true;
    }

    @Override
    public boolean upgradeHull(int mineralCost) {
        Ship ship = data.getShip();
        Drone drone = data.getActiveDrone();
        if (drone == null) return false;
        int cost = IGameConstants.UPGRADE_HULL_COST_MINERALS;
        if (!ship.consumeMinerals(cost)) return false;
        drone.upgradeMaxHull(IGameConstants.UPGRADE_HULL_BONUS);
        DeepSeaLog.getInstance().log("Workshop: upgraded drone " + drone.getId()
                + " max hull (+" + IGameConstants.UPGRADE_HULL_BONUS
                + ", cost " + cost + " minerals)");
        return true;
    }

    @Override
    public boolean exitWorkshop() {
        changeState(DeepSeaState.SURFACE);
        return true;
    }

    @Override
    public DeepSeaState getState() {
        return DeepSeaState.WORKSHOP;
    }
}