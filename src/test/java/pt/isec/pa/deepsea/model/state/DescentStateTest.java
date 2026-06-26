package pt.isec.pa.deepsea.model.state;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.isec.pa.deepsea.model.data.*;
import pt.isec.pa.deepsea.model.state.*;
import static org.junit.jupiter.api.Assertions.*;

class DescentStateTest {
    private DeepSeaContext context;

    @BeforeEach
    void setUp() {
        context = new DeepSeaContext();
        context.launchDrone(1);
    }

    @Test
    void testLaunchDroneChangesToDescent() {
        assertEquals(DeepSeaState.DESCENT, context.getState());
    }

    @Test
    void testMoveDroneConsumesFuel() {
        int fuelBefore = context.getDroneFuel();
        context.moveDrone(Direction.DOWN);
        assertTrue(context.getDroneFuel() < fuelBefore);
    }
}