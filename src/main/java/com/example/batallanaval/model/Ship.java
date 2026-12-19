package com.example.batallanaval.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Un barco colocado en el tablero. Guarda su tipo, la casilla de inicio
 * (proa), su orientación y cuántas de sus partes han sido tocadas.
 * <p>
 * Es Serializable para poder guardarse junto con el tablero.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class Ship implements Serializable {

    /** Versión de la clase para la serialización (debe coincidir al cargar un archivo). */
    private static final long serialVersionUID = 1L;

    /** Tipo de barco. */
    private final ShipType type;
    /** Fila de la proa (primera casilla). */
    private final int row;
    /** Columna de la proa (primera casilla). */
    private final int col;
    /** Horizontal o vertical. */
    private final Orientation orientation;
    /** Partes tocadas: la posición 0 es la proa. */
    private final boolean[] hitParts;

    /**
     * Crea un barco. Normalmente se usa {@link ShipFactory} en lugar de este constructor.
     *
     * @param type        tipo de barco
     * @param row         fila de la proa
     * @param col         columna de la proa
     * @param orientation horizontal o vertical
     */
    public Ship(ShipType type, int row, int col, Orientation orientation) {
        this.type = type;
        this.row = row;
        this.col = col;
        this.orientation = orientation;
        this.hitParts = new boolean[type.getSize()];
    }

    /** @return tipo de barco. */
    public ShipType getType() {
        return type;
    }

    /** @return fila de la proa. */
    public int getRow() {
        return row;
    }

    /** @return columna de la proa. */
    public int getCol() {
        return col;
    }

    /** @return orientación del barco. */
    public Orientation getOrientation() {
        return orientation;
    }

    /** @return tamaño del barco en casillas. */
    public int getSize() {
        return type.getSize();
    }

    /**
     * Calcula las casillas que ocupa el barco.
     *
     * @return lista de pares {fila, columna}, desde la proa hasta la popa
     */
    public List<int[]> getCells() {
        List<int[]> cells = new ArrayList<>();
        for (int i = 0; i < type.getSize(); i++) {
            cells.add(orientation == Orientation.HORIZONTAL
                    ? new int[]{row, col + i}
                    : new int[]{row + i, col});
        }
        return cells;
    }

    /**
     * Devuelve qué parte del barco está en la casilla dada (0 = proa).
     *
     * @param r fila
     * @param c columna
     * @return índice de la parte, o -1 si el barco no ocupa esa casilla
     */
    public int partIndexAt(int r, int c) {
        if (orientation == Orientation.HORIZONTAL && r == row && c >= col && c < col + getSize()) {
            return c - col;
        }
        if (orientation == Orientation.VERTICAL && c == col && r >= row && r < row + getSize()) {
            return r - row;
        }
        return -1;
    }

    /**
     * Marca como tocada la parte del barco ubicada en la casilla dada.
     *
     * @param r fila
     * @param c columna
     */
    public void registerHit(int r, int c) {
        int index = partIndexAt(r, c);
        if (index >= 0) {
            hitParts[index] = true;
        }
    }

    /** @return true si todas las partes del barco fueron tocadas. */
    public boolean isSunk() {
        for (boolean hit : hitParts) {
            if (!hit) {
                return false;
            }
        }
        return true;
    }
}
