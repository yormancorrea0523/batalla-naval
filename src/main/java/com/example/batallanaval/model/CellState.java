package com.example.batallanaval.model;

/**
 * Estado visible de una casilla del tablero.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public enum CellState {
    /** Casilla sin barco y sin disparo. */
    WATER,
    /** Casilla con un barco intacto (solo visible para su dueño). */
    SHIP,
    /** Disparo al agua: se dibuja una X. */
    MISS,
    /** Parte de un barco tocado. */
    HIT,
    /** Parte de un barco hundido. */
    SUNK
}
