package pt.isec.pa.deepsea.model;
import org.junit.jupiter.api.Test;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;

class DeepSeaManagerTest {

    @Test
    void testSaveAndLoad() {
        DeepSeaManager manager = new DeepSeaManager();
        int initialFuel = manager.getShipFuel();
        File tempFile = new File("test_save.bin");

        try {
            // Testar Gravação
            assertTrue(manager.save(tempFile));

            // Criar um novo manager e carregar
            DeepSeaManager newManager = new DeepSeaManager();
            assertTrue(newManager.load(tempFile));

            // Verificar se os dados são iguais
            assertEquals(initialFuel, newManager.getShipFuel(), "O combustível deve ser igual após o Load");

        } finally {
            if (tempFile.exists()) tempFile.delete(); // Limpar o ficheiro de teste
        }
    }

    @Test
    void testNewGameResetsState() {
        DeepSeaManager manager = new DeepSeaManager();
        // Um jogo novo deve começar na superfície com combustível positivo.
        manager.newGame();
        assertEquals(pt.isec.pa.deepsea.model.state.DeepSeaState.SURFACE, manager.getState(),
                "Um novo jogo deve começar no estado SURFACE");
        assertTrue(manager.getShipFuel() > 0,
                "Um novo jogo deve começar com combustível no navio");
    }
}