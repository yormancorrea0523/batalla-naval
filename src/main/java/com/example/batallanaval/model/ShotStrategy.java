package com.example.batallanaval.model;

import java.io.Serializable;

/**
 * Estrategia de disparo de la máquina (parte del patrón Strategy).
 * <p>
 * Permite cambiar la forma en que la máquina elige sus disparos sin tocar la
 * clase {@link Game}: basta con crear otra implementación.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public interface ShotStrategy extends Serializable {

    /**
     * Elige la siguiente casilla a la que disparará la máquina.
     *
     * @param enemyBoard tablero del jugador humano (solo se consulta qué casillas ya recibieron disparo)
     * @return par {fila, columna} de una casilla sin disparar
     */
    int[] nextShot(Board enemyBoard);
}
