package com.example.batallanaval.model;

/**
 * Etapas de una partida.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public enum GamePhase {
    /** El jugador está ubicando sus barcos. */
    PLACEMENT,
    /** Se están realizando disparos. */
    BATTLE,
    /** Alguien hundió toda la flota enemiga. */
    FINISHED
}
