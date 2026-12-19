package com.example.batallanaval.model;

/**
 * Orientación de un barco en el tablero.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public enum Orientation {
    /** De izquierda a derecha. */
    HORIZONTAL,
    /** De arriba hacia abajo. */
    VERTICAL;

    /** @return la orientación contraria (para el botón "Rotar"). */
    public Orientation toggle() {
        return this == HORIZONTAL ? VERTICAL : HORIZONTAL;
    }
}
