package pt.isec.pa.deepsea.model.data;

import org.junit.jupiter.api.Test;
import pt.isec.pa.deepsea.model.data.IGameConstants;
import pt.isec.pa.deepsea.model.data.SurfaceGrid;

import static org.junit.jupiter.api.Assertions.*;

class SurfaceGridTest {

    @Test
    void testGridDimensions() {
        SurfaceGrid sg = new SurfaceGrid();
        assertEquals(IGameConstants.SURFACE_ROWS, sg.getRows());
        assertEquals(IGameConstants.SURFACE_COLS, sg.getCols());
    }

    @Test
    void testEachCellHasSubGrids() {
        SurfaceGrid sg = new SurfaceGrid();
        // Check a cell in the middle
        int r = sg.getRows() / 2;
        int c = sg.getCols() / 2;

        assertNotNull(sg.getDescentGrid(r, c));
        assertNotNull(sg.getSeaFloorGrid(r, c));
    }
}
