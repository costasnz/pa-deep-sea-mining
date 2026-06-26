package pt.isec.pa.deepsea.model.state;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.isec.pa.deepsea.model.data.GameData;
import static org.junit.jupiter.api.Assertions.*;

class SeaFloorStateTest {
    DeepSeaContext context;
    GameData data;

    @BeforeEach
    void setUp() {
        data = new GameData();
        context = new DeepSeaContext();
        // Nota: Se o changeState der erro por ser protected, o teste
        // TEM de estar na pasta pt.isec.pa.deepsea.model.state
    }

    @Test
    void testCollectArtifactTransition() {
        // Em vez de forçar o estado, testamos a ação pública se possível
        context.collectArtifact();
        assertNotNull(context.getState(), "O estado não deve ser nulo após a ação");
    }

    @Test
    void testSeaFloorStateReportsCorrectState() {
        // Um SeaFloorState criado diretamente deve reportar o estado SEAFLOOR.
        SeaFloorState state = new SeaFloorState(context, data);
        assertEquals(DeepSeaState.SEAFLOOR, state.getState(),
                "O SeaFloorState deve reportar o estado SEAFLOOR");
    }
}