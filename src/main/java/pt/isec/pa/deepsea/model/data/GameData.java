package pt.isec.pa.deepsea.model.data;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe principal do modelo de dados (Root do Modelo).
 * Agrega e coordena todos os elementos do jogo: Navio, Grelhas e Puzzles.
 */
public class GameData implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Ship ship;
    private SurfaceGrid surfaceGrid;
    private Puzzle puzzle;
    private List<Artifact> artifacts;
    private Drone activeDrone;

    /**
     * Persiste o estado normal e, adicionalmente, o valor atual do contador
     * (static) de IDs de obstáculos, que de outra forma não seria gravado.
     */
    @Serial
    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        out.writeInt(Obstacle.getNextId());
    }

    /**
     * Restaura o estado e repõe o contador de IDs de obstáculos para o valor
     * gravado, evitando que novos obstáculos colidam com os já existentes.
     */
    @Serial
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        Obstacle.setNextId(in.readInt());
    }

    public GameData() {
        initGame();
    }

    public void initGame() {
        this.artifacts = new ArrayList<>();

        if (!IGameConstants.DEFENSE_MODE) {
            for (int i = 0; i < IGameConstants.NUM_ARTIFACTS; i++) {
                int r = (int) (Math.random() * IGameConstants.SURFACE_ROWS);
                int c = (int) (Math.random() * IGameConstants.SURFACE_COLS);
                artifacts.add(new Artifact(i + 1, r, c, -1, -1));
            }
        }

        this.ship = new Ship(IGameConstants.SURFACE_ROWS, IGameConstants.SURFACE_COLS);
        this.surfaceGrid = new SurfaceGrid();

        if (IGameConstants.DEFENSE_MODE) {
            setupDefenseMode();
        } else {
            surfaceGrid.generate(artifacts);
        }

        this.puzzle = new Puzzle();
    }

    private void setupDefenseMode() {
        int centerR = IGameConstants.SURFACE_ROWS / 2;
        int centerC = IGameConstants.SURFACE_COLS / 2;
        artifacts.add(new Artifact(1, centerR, centerC, -1, -1));
        artifacts.add(new Artifact(2, centerR, centerC + 1, -1, -1));
        surfaceGrid.generate(artifacts);
    }

    public Drone getActiveDrone() { return activeDrone; }
    public void setActiveDrone(Drone drone) { this.activeDrone = drone; }
    public Ship getShip() { return ship; }
    public SurfaceGrid getSurfaceGrid() { return surfaceGrid; }
    public Puzzle getPuzzle() { return puzzle; }

    // Versão do Ricardo — obtém a grelha do fundo baseada na posição do navio
    public SeaFloorGrid getSeaFloorGrid() {
        return surfaceGrid.getSeaFloorGrid(ship.getRow(), ship.getCol());
    }
}