package pt.isec.pa.deepsea.model.data;

import org.junit.jupiter.api.Test;
import pt.isec.pa.deepsea.model.data.IGameConstants;
import pt.isec.pa.deepsea.model.data.SeaFloorGrid;

import static org.junit.jupiter.api.Assertions.*;

class SeaFloorGridTest {

    @Test
    void testRevealChangesVisibility() {
        SeaFloorGrid sf = new SeaFloorGrid();

        assertFalse(sf.isVisited(0, 0));  // starts dark
        sf.reveal(0, 0);
        assertTrue(sf.isVisited(0, 0));   // now visible
    }

    @Test
    void testMonstersDoNotExceedMax() {
        SeaFloorGrid sf = new SeaFloorGrid();
        sf.generateMonsters();

        assertTrue(sf.getMonsters().size() <= IGameConstants.MAX_MONSTERS);
    }
}
