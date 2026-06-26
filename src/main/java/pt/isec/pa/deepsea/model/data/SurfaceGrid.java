package pt.isec.pa.deepsea.model.data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Grelha única de superfície do jogo.
 *
 * <p>É um array bidimensional de {@link SurfaceCell}; cada célula contém a sua
 * grelha de descida e a sua grelha de fundo. Esta classe sabe gerar o jogo:
 * coloca os artefactos no fundo das células indicadas e sorteia os minérios nas
 * restantes. Existe também uma variante para o modo de defesa.</p>
 */
public class SurfaceGrid implements Serializable{
    private final int rows;
    private final int cols;
    private final SurfaceCell[][] grid;
    private final Random random;

    /** Cria a grelha de superfície e inicializa todas as células. */
    public SurfaceGrid() {
        this.rows = IGameConstants.SURFACE_ROWS;
        this.cols = IGameConstants.SURFACE_COLS;
        this.grid = new SurfaceCell[rows][cols];
        this.random = new Random();

        for(int r = 0; r < rows; r++){
            for(int c = 0; c < cols; c++){
                grid[r][c] = new SurfaceCell();
            }
        }
    }

    /** @return número de linhas da grelha de superfície. */
    public int getRows(){
        return rows;
    }

    /** @return número de colunas da grelha de superfície. */
    public int getCols(){
        return cols;
    }

    /**
     * Devolve a célula numa posição, ou {@code null} se estiver fora dos limites.
     * @param r linha
     * @param c coluna
     * @return a célula, ou {@code null}
     */
    public SurfaceCell getCell(int r, int c){
        if (r < 0 || r >= rows || c < 0 || c >= cols){
            return null;
        }
        return grid[r][c];
    }

    /**
     * Devolve a grelha de descida da célula indicada.
     * @param row linha
     * @param col coluna
     * @return a grelha de descida, ou {@code null} se a posição for inválida
     */
    public DescentGrid getDescentGrid(int row, int col){
        SurfaceCell cell = getCell(row, col);
        return cell != null ? cell.getDescentGrid() : null;
    }

    /**
     * Devolve a grelha de fundo da célula indicada.
     * @param row linha
     * @param col coluna
     * @return a grelha de fundo, ou {@code null} se a posição for inválida
     */
    public SeaFloorGrid getSeaFloorGrid(int row, int col){
        SurfaceCell cell = getCell(row, col);
        return cell != null ? cell.getSeaFloorGrid() : null;
    }

    /**
     * Indica se existe algum artefacto no fundo da célula indicada (usado para
     * destacar essa célula no mapa de superfície).
     * @param row linha
     * @param col coluna
     * @return {@code true} se houver um artefacto por baixo
     */
    public boolean hasArtifactBelow(int row, int col){
        SeaFloorGrid sf = getSeaFloorGrid(row, col);
        if (sf == null) return false;

        for(int r = 0; r < sf.getRows(); r++){
            for(int c = 0; c < sf.getCols(); c++){
                if(sf.getElementAt(r, c) instanceof Artifact){
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Gera o conteúdo do fundo de todas as células: coloca cada artefacto na
     * sua posição (sorteando-a se ainda não estiver definida) e sorteia os
     * minérios nas restantes posições livres. Em modo de defesa usa a variante
     * simplificada.
     *
     * @param artifacts lista de artefactos a posicionar
     */
    public void generate(List<Artifact> artifacts){
        if(IGameConstants.DEFENSE_MODE){
            generateDefenseMode(artifacts);
            return;
        }

        for(Artifact a : artifacts){
            int sr = a.getSurfaceRow();
            int sc = a.getSurfaceCol();

            SeaFloorGrid sf = grid[sr][sc].getSeaFloorGrid();

            if (a.getSeaFloorRow() < 0 || a.getSeaFloorCol() < 0) {
                int sfRow = random.nextInt(sf.getRows());
                int sfCol = random.nextInt(sf.getCols());

                while (sf.getElementAt(sfRow, sfCol) != null) {
                    sfRow = random.nextInt(sf.getRows());
                    sfCol = random.nextInt(sf.getCols());
                }
                a.setSeaFloorPosition(sfRow, sfCol);
            }

            List<Artifact> cellArtifacts = new ArrayList<>();
            cellArtifacts.add(a);
            sf.placeArtifacts(cellArtifacts);
        }

        for(int r = 0; r < rows; r++){
            for(int c = 0; c < cols; c++){
                grid[r][c].getSeaFloorGrid().placeMinerals();
            }
        }
    }

    private void generateDefenseMode(List<Artifact> artifacts){
        int centerRow = rows / 2;
        int centerCol = cols / 2;

        int[][] zones = {
                {centerRow, centerCol},
                {centerRow, centerCol + 1}
        };

        for(int i= 0; i < artifacts.size(); i++){
            int[] zone = zones[i % zones.length];
            Artifact a = artifacts.get(i);
            a.setSeaFloorPosition(IGameConstants.SEAFLOOR_ROWS /2,
                    IGameConstants.SEAFLOOR_COLS/2 + (i % 2 == 0 ? 0 : 1));

            SeaFloorGrid sf = grid[zone[0]][zone[1]].getSeaFloorGrid();
            sf.generateDefenseMode();
            List<Artifact> cellArtifacts = new ArrayList<>();
            cellArtifacts.add(a);
            sf.placeArtifacts(cellArtifacts);
        }

        for(int r = 0; r < rows; r++){
            for(int c = 0; c < cols; c++){
                boolean isZone = false;
                for(int[] z : zones){
                    if(r == z[0] && c == z[1]) isZone = true;
                }
                if (!isZone){
                    grid[r][c].getSeaFloorGrid().placeMinerals();
                }
            }
        }
    }
}
