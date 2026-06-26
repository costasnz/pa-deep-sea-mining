package pt.isec.pa.deepsea.model.data;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ObstacleTest  {

    @Test
    void testObstacleIdsAreSequential() {
        // Garantir que o contador começa do zero para o teste
        Obstacle.resetIdCounter();

        MarineAnimal a1 = new MarineAnimal(1, 1);
        Monster m1 = new Monster(2, 2);

        // O primeiro tem de ser 1001, o segundo 1002
        assertEquals(1001, a1.getId(), "O primeiro ID deve ser 1001");
        assertEquals(1002, m1.getId(), "O segundo ID deve ser 1002");
    }

    @Test
    void testObstaclePosition() {
        Stream c = new Stream(10, 20);
        assertEquals(10, c.getRow());
        assertEquals(20, c.getCol());
    }
}

