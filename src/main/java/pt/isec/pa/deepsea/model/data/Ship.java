package pt.isec.pa.deepsea.model.data;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Representa o navio à superfície.
 *
 * <p>O navio guarda o seu combustível, a sua posição na grelha de superfície,
 * os minérios e artefactos já recolhidos e o conjunto de drones disponíveis.
 * Começa com o depósito cheio, no centro da grelha, e com o número de drones
 * definido nas constantes do jogo.</p>
 */
public class Ship implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int fuel;
    private int row;
    private int col;
    private int minerals;

    private final List<Artifact> collectedArtifacts;
    private final Set<Drone> drones;

    /**
     * Cria o navio no centro da grelha de superfície, com o depósito cheio e
     * o conjunto inicial de drones.
     *
     * @param surfaceRows número de linhas da grelha de superfície
     * @param surfaceCols número de colunas da grelha de superfície
     */
    public Ship(int surfaceRows, int surfaceCols) {
        this.fuel = IGameConstants.SHIP_INITIAL_FUEL;
        this.row = surfaceRows / 2;
        this.col = surfaceCols / 2;
        this.minerals = 0;
        this.collectedArtifacts = new ArrayList<>();
        this.drones = new HashSet<>();

        for (int i = 1; i <= IGameConstants.NUM_DRONES; i++) {
            drones.add(new Drone(i));
        }
    }

    /** @return o combustível atual do navio. */
    public int getFuel() {
        return fuel;
    }

    /** @return a linha atual do navio na grelha de superfície. */
    public int getRow() {
        return row;
    }

    /** @return a coluna atual do navio na grelha de superfície. */
    public int getCol() {
        return col;
    }

    /** @return a quantidade de minérios no navio. */
    public int getMinerals() {
        return minerals;
    }

    /** @return cópia imutável dos artefactos já recolhidos. */
    public List<Artifact> getCollectedArtifacts() {
        return List.copyOf(collectedArtifacts);
    }

    /** @return conjunto imutável dos drones disponíveis. */
    public Set<Drone> getDrones() {
        return Collections.unmodifiableSet(drones);
    }

    /** @return o número de drones disponíveis. */
    public int getActiveDroneCount() {
        return drones.size();
    }

    /**
     * Coloca o navio numa posição da grelha de superfície.
     * @param row linha
     * @param col coluna
     */
    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /**
     * Consome combustível, sem descer abaixo de zero. Valores negativos são
     * ignorados.
     * @param amount quantidade a consumir
     */
    public void consumeFuel(int amount) {
        if (amount < 0) return;
        fuel = Math.max(0, fuel - amount);
    }

    /**
     * Acrescenta minérios ao navio.
     * @param amount quantidade (ignorada se não positiva)
     */
    public void addMinerals(int amount) {
        if (amount > 0) minerals += amount;
    }

    /**
     * Tenta gastar uma quantidade de minérios.
     * @param amount quantidade a gastar
     * @return {@code true} se havia minérios suficientes e foram gastos
     */
    public boolean consumeMinerals(int amount) {
        if (amount <= 0 || minerals < amount) return false;
        minerals -= amount;
        return true;
    }

    /**
     * Acrescenta um artefacto recolhido ao portefólio do navio.
     * @param a artefacto (ignorado se {@code null})
     */
    public void addArtifact(Artifact a) {
        if (a != null) collectedArtifacts.add(a);
    }

    /**
     * Remove um drone do conjunto de drones disponíveis (drone perdido).
     * @param d drone a remover
     */
    public void removeDrone(Drone d) {
        drones.remove(d);
    }

    /** @return lista dos drones ordenada por combustível (crescente). */
    public List<Drone> getDronesByFuel() {
        List<Drone> sorted = new ArrayList<>(drones);
        sorted.sort(Drone.byFuel());
        return sorted;
    }

    /** @return lista dos drones ordenada por integridade do casco (crescente). */
    public List<Drone> getDronesByHull() {
        List<Drone> sorted = new ArrayList<>(drones);
        sorted.sort(Drone.byHullIntegrity());
        return sorted;
    }

    /** @return representação textual do estado do navio. */
    @Override
    public String toString() {
        return "Ship{fuel=" + fuel +
                ", pos=(" + row + "," + col + ")" +
                ", drones=" + drones.size() +
                ", artifacts=" + collectedArtifacts.size() + "}";
    }
}
