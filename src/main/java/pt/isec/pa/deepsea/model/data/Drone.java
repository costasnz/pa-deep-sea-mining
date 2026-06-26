package pt.isec.pa.deepsea.model.data;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Representa um drone de exploração subaquática.
 *
 * <p>Cada drone tem combustível (com um máximo que pode ser melhorado na
 * oficina), integridade de casco (entre 0 e o máximo), uma posição na grelha
 * atual e a carga que transporta (minérios e artefactos). O dano ao casco
 * segue uma sequência de números primos, reiniciada a cada descida ao fundo.</p>
 *
 * <p>Os drones são comparáveis por combustível e podem ainda ser ordenados por
 * integridade do casco através dos comparadores fornecidos.</p>
 */
public class Drone implements Serializable, Comparable<Drone> {
    @Serial
    private static final long serialVersionUID = 1L;

    /** Sequência de valores de dano aplicada ao casco a cada colisão. */
    private static final int[] PRIMES = {
            1, 2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37, 41, 43, 47
    };

    private final int id;
    private int fuel;
    private int maxFuel;
    private int hullIntegrity;
    private int maxHull;
    private int row;
    private int col;
    private final List<Artifact> carriedArtifacts;
    private int carriedMinerals;
    private int damageSequenceIndex;

    /**
     * Cria um drone com os valores iniciais definidos nas constantes do jogo
     * (depósito cheio, casco no máximo, sem carga e sem posição na grelha).
     *
     * @param id identificador único do drone
     */
    public Drone(int id) {
        this.id = id;
        this.fuel = IGameConstants.DRONE_INITIAL_FUEL;
        this.maxFuel = IGameConstants.DRONE_MAX_FUEL;
        this.hullIntegrity = IGameConstants.DRONE_MAX_HULL;
        this.maxHull = IGameConstants.DRONE_MAX_HULL;
        this.row = -1;
        this.col = -1;
        this.carriedArtifacts = new ArrayList<>();
        this.carriedMinerals = 0;
        this.damageSequenceIndex = 0;
    }

    /** @return o identificador único do drone. */
    public int getId() {
        return id;
    }

    /** @return o combustível atual do drone. */
    public int getFuel() {
        return fuel;
    }

    /** @return a capacidade máxima de combustível do drone. */
    public int getMaxFuel() {
        return maxFuel;
    }

    /** @return a integridade atual do casco. */
    public int getHullIntegrity() {
        return hullIntegrity;
    }

    /** @return a integridade máxima do casco. */
    public int getMaxHull() {
        return maxHull;
    }

    /** @return {@code true} se o casco chegou a zero (drone destruído). */
    public boolean isDestroyed() {
        return hullIntegrity <= 0;
    }

    /** @return a linha atual do drone na grelha. */
    public int getRow() {
        return row;
    }

    /** @return a coluna atual do drone na grelha. */
    public int getCol() {
        return col;
    }

    /** @return cópia imutável da lista de artefactos transportados. */
    public List<Artifact> getCarriedArtifacts() {
        return List.copyOf(carriedArtifacts);
    }

    /** @return a quantidade de minérios transportados. */
    public int getCarriedMinerals() {
        return carriedMinerals;
    }

    /**
     * Define o combustível, limitando o valor ao intervalo [0, máximo].
     * @param fuel novo valor de combustível
     */
    public void setFuel(int fuel) {
        this.fuel = Math.max(0, Math.min(fuel, maxFuel));
    }

    /**
     * Coloca o drone numa posição da grelha.
     * @param row linha
     * @param col coluna
     */
    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /**
     * Acrescenta combustível, sem ultrapassar o máximo. Valores negativos são
     * ignorados.
     * @param amount quantidade a acrescentar
     */
    public void addFuel(int amount) {
        if (amount < 0) return;
        fuel = Math.min(fuel + amount, maxFuel);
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
     * Aplica dano ao casco segundo o próximo valor da sequência de primos e
     * avança o índice dessa sequência. Não tem efeito se o drone já estiver
     * destruído.
     *
     * @param damage parâmetro mantido por compatibilidade com a interface; o
     *               dano efetivo é determinado pela sequência interna e não
     *               por este valor
     */
    public void takeDamage(int damage) {
        if (isDestroyed()) return;
        int dmg = PRIMES[Math.min(damageSequenceIndex, PRIMES.length - 1)];
        damageSequenceIndex = Math.min(damageSequenceIndex + 1, PRIMES.length - 1);
        hullIntegrity = Math.max(0, hullIntegrity - dmg);
    }

    /**
     * Repara o casco até ao máximo. Não tem efeito se o valor for não positivo
     * ou se o drone estiver destruído.
     * @param amount quantidade de reparação
     */
    public void repair(int amount) {
        if (amount <= 0 || isDestroyed()) return;
        hullIntegrity = Math.min(hullIntegrity + amount, maxHull);
    }

    /**
     * Aumenta a capacidade máxima de combustível.
     * @param bonus valor a somar ao máximo (ignorado se não positivo)
     */
    public void upgradeMaxFuel(int bonus) {
        if (bonus > 0) maxFuel += bonus;
    }

    /**
     * Aumenta a integridade máxima do casco.
     * @param bonus valor a somar ao máximo (ignorado se não positivo)
     */
    public void upgradeMaxHull(int bonus) {
        if (bonus > 0) maxHull += bonus;
    }

    /**
     * Acrescenta um artefacto à carga do drone.
     * @param a artefacto a transportar (ignorado se {@code null})
     */
    public void addArtifact(Artifact a) {
        if (a != null) carriedArtifacts.add(a);
    }

    /**
     * Acrescenta minérios à carga do drone.
     * @param amount quantidade (ignorada se não positiva)
     */
    public void addMinerals(int amount) {
        if (amount > 0) carriedMinerals += amount;
    }

    /** Limpa toda a carga transportada (artefactos e minérios). */
    public void clearCargo() {
        carriedArtifacts.clear();
        carriedMinerals = 0;
    }

    /** Reinicia a sequência de dano (chamado no início de cada descida). */
    public void resetDamageSequence() {
        damageSequenceIndex = 0;
    }

    /**
     * Compara drones pela quantidade de combustível.
     * @param other outro drone
     * @return resultado da comparação por combustível
     */
    @Override
    public int compareTo(Drone other) {
        return Integer.compare(this.fuel, other.fuel);
    }

    /** @return comparador que ordena drones por integridade do casco. */
    public static Comparator<Drone> byHullIntegrity() {
        return Comparator.comparingInt(Drone::getHullIntegrity);
    }

    /** @return comparador que ordena drones por combustível. */
    public static Comparator<Drone> byFuel() {
        return Comparator.comparingInt(Drone::getFuel);
    }

    /**
     * Dois drones são iguais se tiverem o mesmo identificador.
     * @param o objeto a comparar
     * @return {@code true} se forem o mesmo drone
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Drone other)) return false;
        return id == other.id;
    }

    /** @return código de dispersão baseado no identificador. */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /** @return representação textual do estado do drone. */
    @Override
    public String toString() {
        return "Drone{id=" + id +
                ", fuel=" + fuel + "/" + maxFuel +
                ", hull=" + hullIntegrity + "/" + maxHull +
                ", destroyed=" + isDestroyed() + "}";
    }
}
