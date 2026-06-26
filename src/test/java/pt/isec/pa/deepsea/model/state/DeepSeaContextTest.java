package pt.isec.pa.deepsea.model.state;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.isec.pa.deepsea.model.data.Direction;
import pt.isec.pa.deepsea.model.state.DeepSeaContext;
import pt.isec.pa.deepsea.model.state.DeepSeaState;

import static org.junit.jupiter.api.Assertions.*;

class DeepSeaContextTest {
    private DeepSeaContext context;

    @BeforeEach
    void setUp() {
        context = new DeepSeaContext();
    }

    // Test 1 — initial state is SURFACE
    @Test
    void testInitialStateIsSurface() {
        assertEquals(DeepSeaState.SURFACE, context.getState(),
                "Game must start in SURFACE state");
    }

    // Test 2 — SURFACE -> WORKSHOP via openWorkshop()
    @Test
    void testOpenWorkshopTransitionToWorkshop() {
        boolean result = context.openWorkshop();
        assertTrue(result, "openWorkshop() must return true in SURFACE state");
        assertEquals(DeepSeaState.WORKSHOP, context.getState(),
                "State must be WORKSHOP after openWorkshop()");
    }

    // Test 3 — invalid actions in SURFACE return false
    @Test
    void testInvalidActionsReturnFalseInSurface() {
        assertFalse(context.moveDrone(Direction.DOWN),
                "moveDrone() must return false in SURFACE state");

        assertFalse(context.slidePuzzle(Direction.LEFT),
                "slidePuzzle() must return false in SURFACE state");
    }

    // Test 4 — WORKSHOP -> SURFACE via exitWorkshop()
    @Test
    void testExitWorkshopReturnsToSurface() {
        context.openWorkshop();
        assertEquals(DeepSeaState.WORKSHOP, context.getState());

        boolean result = context.exitWorkshop();
        assertTrue(result, "exitWorkshop() must return true in WORKSHOP state");
        assertEquals(DeepSeaState.SURFACE, context.getState(),
                "State must return to SURFACE after exitWorkshop()");
    }
}
