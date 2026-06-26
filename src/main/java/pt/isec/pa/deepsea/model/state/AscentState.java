package pt.isec.pa.deepsea.model.state;

import pt.isec.pa.deepsea.model.data.Direction;
import pt.isec.pa.deepsea.model.DeepSeaLog;
import pt.isec.pa.deepsea.model.data.*;

import java.io.Serializable;
import java.util.List;
import java.util.Random;

public class AscentState extends DeepSeaStateAdapter implements Serializable {

    public AscentState(DeepSeaContext context, GameData data) {
        super(context, data);
    }

    @Override
    public boolean moveDrone(Direction dir) {
        Drone drone = data.getActiveDrone();
        if (drone == null) return false;

        Ship ship = data.getShip();
        DescentGrid dg = data.getSurfaceGrid().getDescentGrid(ship.getRow(), ship.getCol());

        int newRow = drone.getRow();
        int newCol = drone.getCol();

        switch (dir) {
            case UP -> newRow--;
            case DOWN -> newRow++;
            case LEFT -> newCol--;
            case RIGHT -> newCol++;
        }

        if (newRow < 0 || newRow >= dg.getRows() ||
                newCol < 0 || newCol >= dg.getCols()) {
            return false;
        }

        if (dg.isRock(newRow, newCol)) {
            drone.takeDamage(0);
            DeepSeaLog.getInstance().log("Ascent: drone hit a rock - hull: " + drone.getHullIntegrity());
            playSound(pt.isec.pa.deepsea.model.data.SoundEvent.ROCK_HIT);
            if (checkDroneLost(drone)) return true;
            return false;
        }

        IGridElement element = dg.getElementat(newRow, newCol);
        int fuelCost = IGameConstants.FUEL_MOVE_DRONE;

        if (element instanceof MarineAnimal) {
            drone.takeDamage(0);
            DeepSeaLog.getInstance().log("Ascent: drone hit marine animal at (" + newRow + "," + newCol +
                    ") — hull: " + drone.getHullIntegrity());
            playSound(pt.isec.pa.deepsea.model.data.SoundEvent.ANIMAL_HIT);
        } else if (element instanceof Stream) {
            fuelCost = IGameConstants.FUEL_MOVE_DRONE_CURRENT;
            DeepSeaLog.getInstance().log("Ascent: drone in stream at (" + newRow + "," + newCol +
                    ") - fuel cost doubled");
            playSound(pt.isec.pa.deepsea.model.data.SoundEvent.DRONE_MOVE);
        } else {
            playSound(pt.isec.pa.deepsea.model.data.SoundEvent.DRONE_MOVE);
        }

        drone.setPosition(newRow, newCol);
        drone.consumeFuel(fuelCost);

        if (checkDroneLost(drone)) return true;

        if (newRow == 0) {
            handleSucessfulReturn(drone, ship);
        }

        return true;
    }

    private void handleSucessfulReturn(Drone drone, Ship ship) {
        int minerals = drone.getCarriedMinerals();
        if (minerals > 0) {
            ship.addMinerals(minerals);
            DeepSeaLog.getInstance().log("Transferred " + minerals + " minerals to ship");
        }

        List<Artifact> artifacts = drone.getCarriedArtifacts();
        for (Artifact a : artifacts) {
            ship.addArtifact(a);
            DeepSeaLog.getInstance().log("Transferred artifact #" + a.getId() + " to ship");
        }

        drone.clearCargo();
        data.setActiveDrone(null);

        DeepSeaLog.getInstance().log("Drone " + drone.getId() + " returned successfully");

        if (ship.getCollectedArtifacts().size() >= IGameConstants.NUM_ARTIFACTS) {
            DeepSeaLog.getInstance().log("All artifacts collected — VICTORY!");
            playSound(pt.isec.pa.deepsea.model.data.SoundEvent.VICTORY);
            changeState(DeepSeaState.GAME_OVER);
        } else {
            changeState(DeepSeaState.SURFACE);
        }
    }

    private boolean checkDroneLost(Drone drone) {
        if (!drone.isDestroyed() && drone.getFuel() > 0) return false;

        Ship ship = data.getShip();
        String reason = drone.isDestroyed() ? "hull destroyed" : "out of fuel";
        DeepSeaLog.getInstance().log("Drone " + drone.getId() + " lost in ascent: " + reason);
        playSound(pt.isec.pa.deepsea.model.data.SoundEvent.DRONE_LOST);

        SeaFloorGrid sf = data.getSurfaceGrid().getSeaFloorGrid(ship.getRow(), ship.getCol());
        redepositResources(drone, sf);
        sf.resetVisibility();

        ship.removeDrone(drone);
        data.setActiveDrone(null);

        if (ship.getActiveDroneCount() <= 0) {
            DeepSeaLog.getInstance().log("All drones lost — GAME OVER");
            changeState(DeepSeaState.GAME_OVER);
        } else {
            changeState(DeepSeaState.SURFACE);
        }

        return true;
    }

    private void redepositResources(Drone drone, SeaFloorGrid sf) {
        Random random = new Random();
        int maxAttempts = sf.getRows() * sf.getCols() * 3;

        for (Artifact a : drone.getCarriedArtifacts()) {
            int r, c, attempts = 0;
            do {
                r = random.nextInt(sf.getRows());
                c = random.nextInt(sf.getCols());
                attempts++;
            } while (sf.getElementAt(r, c) != null && attempts < maxAttempts);

            a.setSeaFloorPosition(r, c);
            sf.placeArtifacts(java.util.List.of(a));
            DeepSeaLog.getInstance().log("Artifact #" + a.getId() + " redeposited at (" + r + "," + c + ")");
        }

        int carriedMinerals = drone.getCarriedMinerals();
        if (carriedMinerals > 0) {
            int r, c, attempts = 0;
            do {
                r = random.nextInt(sf.getRows());
                c = random.nextInt(sf.getCols());
                attempts++;
            } while (sf.getElementAt(r, c) != null && attempts < maxAttempts);

            if (sf.placeMineral(r, c, carriedMinerals)) {
                DeepSeaLog.getInstance().log(carriedMinerals + " minerals redeposited at (" + r + "," + c + ")");
            }
        }

        drone.clearCargo();
    }

    @Override
    public DeepSeaState getState() {
        return DeepSeaState.ASCENT;
    }
}