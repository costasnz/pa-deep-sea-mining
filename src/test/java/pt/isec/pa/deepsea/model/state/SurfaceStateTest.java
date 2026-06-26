package pt.isec.pa.deepsea.model.state;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.isec.pa.deepsea.model.data.*;
import pt.isec.pa.deepsea.model.state.*;
import static org.junit.jupiter.api.Assertions.*;

class SurfaceStateTest {
    private DeepSeaContext context;

    @BeforeEach
    void setUp() {
        context = new DeepSeaContext();
    }

    @Test
    void testInitialStateIsSurface() {
        assertEquals(DeepSeaState.SURFACE, context.getState());
    }

    @Test
    void testOpenWorkshopChangesState() {
        context.openWorkshop();
        assertEquals(DeepSeaState.WORKSHOP, context.getState());
    }
}