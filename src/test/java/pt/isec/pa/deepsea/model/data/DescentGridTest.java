package pt.isec.pa.deepsea.model.data;

import pt.isec.pa.deepsea.model.data.DescentGrid;
import pt.isec.pa.deepsea.model.data.IGameConstants;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DescentGridTest {

    @Test
    void testGridDimensions() {
        DescentGrid dg = new DescentGrid();
        assertEquals(IGameConstants.DESCENT_ROWS, dg.getRows());
        assertEquals(IGameConstants.DESCENT_COLS, dg.getCols());
    }

    @Test
    void testRocksDoNotExceed50Percent() {
        DescentGrid dg = new DescentGrid();
        int maxPerRow = dg.getCols() / 2;

        for (int r = 0; r < dg.getRows(); r++) {
            int rockCount = 0;
            for (int c = 0; c < dg.getCols(); c++) {
                if (dg.isRock(r, c)) {
                    rockCount++;
                }
            }
            assertTrue(rockCount <= maxPerRow,
                    "Row " + r + " has " + rockCount + " rocks, max is " + maxPerRow);
        }
    }
}
