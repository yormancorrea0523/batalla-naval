package com.example.batallanaval.model;

import java.io.Serializable;

/**
 * Un disparo ya realizado: quien disparo, a que casilla y con que resultado.
 * Es Serializable porque el historial de disparos se guarda con la partida.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class Shot implements Serializable {

    /** Versión de la clase para la serialización (debe coincidir al cargar un archivo). */
    private static final long serialVersionUID = 1L;

    /** Fila de la casilla (0 a 9). */
    private final int row;

    /** Columna de la casilla (0 a 9). */
    private final int col;

    /** Resultado: agua, tocado o hundido. */
    private final ShotResult result;

    /** true si disparo el humano, false si disparo la maquina. */
    private final boolean byPlayer;

    /**
     * Crea el registro de un disparo.
     *
     * @param row      fila
     * @param col      columna
     * @param result   resultado del disparo
     * @param byPlayer true si disparo el humano
     */
    public Shot(int row, int col, ShotResult result, boolean byPlayer) {
        this.row = row;
        this.col = col;
        this.result = result;
        this.byPlayer = byPlayer;
    }

    /** @return fila de la casilla. */
    public int getRow() {
        return row;
    }

    /** @return columna de la casilla. */
    public int getCol() {
        return col;
    }

    /** @return resultado del disparo. */
    public ShotResult getResult() {
        return result;
    }

    /** @return true si disparo el humano. */
    public boolean isByPlayer() {
        return byPlayer;
    }

    /** @return la casilla en formato del juego, por ejemplo "B7". */
    public String getCoordinate() {
        return Board.coordinateName(row, col);
    }

    /** @return texto para el historial, por ejemplo "Tu -> B7: ¡Tocado!". */
    public String describe() {
        String who;
        if (byPlayer) {
            who = "Tú";
        } else {
            who = "Máquina";
        }
        return who + " → " + getCoordinate() + ": " + result.getMessage();
    }
}
