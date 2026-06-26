package pt.isec.pa.deepsea.model.data;

import java.io.Serial;

/**
 * Representa um artefacto a recuperar.
 *
 * <p>Cada artefacto tem um identificador único, a célula de superfície que o
 * orienta no mapa e a posição onde está no fundo do mar. A posição no fundo
 * pode ser alterada quando o artefacto é novamente disposto após a perda de
 * um drone.</p>
 */
public class Artifact implements IGridElement {
    @Serial
    private static final long serialVersionUID = 1L;

    private final int id;
    private final int surfaceRow;
    private final int surfaceCol;
    private int seaFloorRow;
    private int seaFloorCol;

    /**
     * Cria um artefacto.
     * @param id identificador único
     * @param surfaceRow linha na grelha de superfície
     * @param surfaceCol coluna na grelha de superfície
     * @param seaFloorRow linha no fundo do mar (ou -1 se ainda por sortear)
     * @param seaFloorCol coluna no fundo do mar (ou -1 se ainda por sortear)
     */
    public Artifact(int id, int surfaceRow, int surfaceCol, int seaFloorRow, int seaFloorCol) {
        this.id = id;
        this.surfaceRow = surfaceRow;
        this.surfaceCol = surfaceCol;
        this.seaFloorRow = seaFloorRow;
        this.seaFloorCol = seaFloorCol;
    }

    /** @return o identificador único do artefacto. */
    public int getId() {
        return id;
    }

    /** @return a linha da célula de superfície associada. */
    public int getSurfaceRow() {
        return surfaceRow;
    }

    /** @return a coluna da célula de superfície associada. */
    public int getSurfaceCol() {
        return surfaceCol;
    }

    /** @return a linha do artefacto no fundo do mar. */
    public int getSeaFloorRow() {
        return seaFloorRow;
    }

    /** @return a coluna do artefacto no fundo do mar. */
    public int getSeaFloorCol() {
        return seaFloorCol;
    }

    /**
     * Define a posição do artefacto no fundo do mar.
     * @param row linha
     * @param col coluna
     */
    public void setSeaFloorPosition(int row, int col) {
        this.seaFloorRow = row;
        this.seaFloorCol = col;
    }

    /** @return representação textual do artefacto. */
    @Override
    public String toString() {
        return "Artifact{id=" + id +
                ", surface=(" + surfaceRow + "," + surfaceCol + ")" +
                ", seaFloor=(" + seaFloorRow + "," + seaFloorCol + ")}";
    }
}
