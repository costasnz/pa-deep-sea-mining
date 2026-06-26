package pt.isec.pa.deepsea.model.data;

import java.io.Serializable;

/**
 * Representa uma célula da grelha de superfície.
 *
 * <p>A cada posição da superfície corresponde uma grelha de descida/subida
 * ({@link DescentGrid}) e uma grelha de fundo do mar ({@link SeaFloorGrid}),
 * ambas guardadas dentro da célula.</p>
 */
public class SurfaceCell implements Serializable {
    private DescentGrid descentGrid;
    private SeaFloorGrid seaFloorGrid;

    /** Cria a célula, inicializando a sua grelha de descida e a de fundo. */
    public SurfaceCell() {
        this.descentGrid = new DescentGrid();
        this.seaFloorGrid = new SeaFloorGrid();
    }

    /** @return a grelha de descida/subida desta célula. */
    public DescentGrid getDescentGrid() {
        return descentGrid;
    }

    /** @return a grelha de fundo do mar desta célula. */
    public SeaFloorGrid getSeaFloorGrid() {
        return seaFloorGrid;
    }

    /**
     * Define a grelha de descida desta célula.
     * @param descentGrid nova grelha de descida
     */
    public void setDescentGrid(DescentGrid descentGrid) {
        this.descentGrid = descentGrid;
    }

    /**
     * Define a grelha de fundo desta célula.
     * @param seaFloorGrid nova grelha de fundo
     */
    public void setSeaFloorGrid(SeaFloorGrid seaFloorGrid) {
        this.seaFloorGrid = seaFloorGrid;
    }
}
