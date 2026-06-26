package pt.isec.pa.deepsea.model.data;

/**
 * Classe abstrata que serve de base para todos os obstáculos do jogo.
 * Gere a atribuição automática de IDs únicos e a posição na grelha.
 * * @author Miguel Silva (Pessoa 3)
 */
public abstract class Obstacle implements IGridElement {
    private static int nextId =IGameConstants.OBSTACLE_START_ID;

    private final int id;
    private int row;
    private int col;

    protected Obstacle(int row, int col) {
        this.id = nextId++;
        this.row = row;
        this.col = col;
    }


    public int getId() {
        return id;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public static void resetIdCounter() {
        nextId = IGameConstants.OBSTACLE_START_ID;
    }

    /**
     * Devolve o valor atual do contador de IDs (próximo ID a atribuir).
     * Usado para persistir o contador junto com o jogo.
     */
    public static int getNextId() {
        return nextId;
    }

    /**
     * Repõe o contador de IDs num valor concreto (usado ao restaurar um jogo
     * gravado, para que novos obstáculos não colidam com os já existentes).
     */
    public static void setNextId(int value) {
        nextId = Math.max(IGameConstants.OBSTACLE_START_ID, value);
    }
}
