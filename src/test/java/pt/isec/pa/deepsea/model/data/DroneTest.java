package pt.isec.pa.deepsea.model.data;
import pt.isec.pa.deepsea.model.data.Drone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DroneTest {
    private Drone drone;

    @BeforeEach
    void setUp() {
        drone = new Drone(1);
    }

    @Test
    void testTakeDamageFollowsPrimeSequence() {
        int initialHull = drone.getHullIntegrity();

        drone.takeDamage(0);
        assertEquals(initialHull - 1, drone.getHullIntegrity());

        drone.takeDamage(0);
        assertEquals(initialHull - 3, drone.getHullIntegrity());

        drone.takeDamage(0);
        assertEquals(initialHull - 6, drone.getHullIntegrity());
    }

    @Test
    void testResetDamageSequenceRestartsFromPrime1() {
        drone.takeDamage(0);
        drone.takeDamage(0);
        drone.resetDamageSequence();

        int hullBeforeReset = drone.getHullIntegrity();
        drone.takeDamage(0);

        assertEquals(hullBeforeReset - 1, drone.getHullIntegrity());
    }

    @Test
    void testCompareToOrdersByFuel() {
        Drone d1 = new Drone(1);
        Drone d2 = new Drone(2);

        d1.setFuel(80);
        d2.setFuel(150);

        assertTrue(d1.compareTo(d2) < 0);
        assertTrue(d2.compareTo(d1) > 0);

        d1.setFuel(150);
        assertEquals(0, d1.compareTo(d2));
    }

    @Test
    void testIsDestroyedWhenHullIsZero() {
        assertFalse(drone.isDestroyed());

        while (!drone.isDestroyed()) {
            drone.takeDamage(0);
        }

        assertTrue(drone.isDestroyed());
        assertEquals(0, drone.getHullIntegrity());
    }
}
