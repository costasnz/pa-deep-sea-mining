package pt.isec.pa.deepsea.model.data;

import java.io.Serial;

/**
 * Representa um depósito de minério no fundo do mar.
 *
 * <p>Cada minério tem uma posição na grelha do fundo e uma quantidade. A
 * quantidade pode ser ajustada (nunca para valores negativos).</p>
 */
public class Mineral implements IGridElement {
    @Serial
    private static final long serialVersionUID = 1L;

    private int row;
    private int col;
    private int quantity;

    /**
     * Cria um minério numa dada posição com uma quantidade.
     * @param row linha no fundo do mar
     * @param col coluna no fundo do mar
     * @param quantity quantidade de minério
     */
    public Mineral(int row, int col, int quantity) {
        this.row = row;
        this.col = col;
        this.quantity = quantity;
    }

    /** @return a linha do minério no fundo do mar. */
    public int getRow() {
        return row;
    }

    /** @return a coluna do minério no fundo do mar. */
    public int getCol() {
        return col;
    }

    /** @return a quantidade de minério. */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Define a quantidade de minério (nunca inferior a zero).
     * @param quantity nova quantidade
     */
    public void setQuantity(int quantity) {
        this.quantity = Math.max(0, quantity);
    }

    /**
     * Define a posição do minério na grelha do fundo.
     * @param row linha
     * @param col coluna
     */
    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /** @return representação textual do minério. */
    @Override
    public String toString() {
        return "Mineral{pos=(" + row + "," + col + "), qty=" + quantity + "}";
    }
}
