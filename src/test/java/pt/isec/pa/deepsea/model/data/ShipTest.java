package pt.isec.pa.deepsea.model.data;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.isec.pa.deepsea.model.data.Drone;
import pt.isec.pa.deepsea.model.data.IGameConstants;
import pt.isec.pa.deepsea.model.data.Ship;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShipTest {
    private Ship ship;

    @BeforeEach
    void setUp() {
        ship = new Ship(IGameConstants.SURFACE_ROWS, IGameConstants.SURFACE_COLS);
    }

    @Test
    void testInitialState() {
        assertEquals(IGameConstants.SHIP_INITIAL_FUEL, ship.getFuel());
        assertEquals(IGameConstants.SURFACE_ROWS / 2, ship.getRow());
        assertEquals(IGameConstants.SURFACE_COLS / 2, ship.getCol());
        assertEquals(IGameConstants.NUM_DRONES, ship.getActiveDroneCount());
        assertEquals(0, ship.getMinerals());
        assertTrue(ship.getCollectedArtifacts().isEmpty());
    }

    @Test
    void testGetDronesByFuelOrdering() {
        List<Drone> drones = new ArrayList<>(ship.getDrones());
        drones.get(0).setFuel(50);
        drones.get(1).setFuel(150);
        drones.get(2).setFuel(100);

        List<Drone> sorted = ship.getDronesByFuel();

        assertEquals(IGameConstants.NUM_DRONES, sorted.size());
        assertTrue(sorted.get(0).getFuel() <= sorted.get(1).getFuel());
        assertTrue(sorted.get(1).getFuel() <= sorted.get(2).getFuel());
    }

    @Test
    void testConsumeFuelClampsToZero() {
        ship.consumeFuel(IGameConstants.SHIP_INITIAL_FUEL + 999);
        assertEquals(0, ship.getFuel());
    }

    @Test
    void testRemoveDroneReducesCount() {
        Drone d = ship.getDrones().iterator().next();
        ship.removeDrone(d);
        assertEquals(IGameConstants.NUM_DRONES - 1, ship.getActiveDroneCount());
    }
}
