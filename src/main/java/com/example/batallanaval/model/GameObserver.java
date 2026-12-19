package com.example.batallanaval.model;

/**
 * PATRON DE COMPORTAMIENTO: Observer (observador).
 * <p>
 * Quien quiera enterarse de lo que pasa en la partida implementa esta
 * interfaz y se registra con {@link Game#addObserver(GameObserver)}. En este
 * proyecto hay dos observadores:
 * <ul>
 *   <li>{@code GameController}: redibuja la pantalla.</li>
 *   <li>{@code AutoSaveObserver}: guarda la partida en archivos.</li>
 * </ul>
 * El modelo no conoce ni a la vista ni a los archivos: solo avisa.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public interface GameObserver {

    /**
     * Se llama despues de cada disparo (con el turno ya actualizado).
     *
     * @param shot disparo realizado
     */
    void onShot(Shot shot);

    /**
     * Se llama cuando empieza la batalla (cambia la etapa de la partida).
     */
    void onBattleStarted();

    /**
     * Se llama cuando la partida termina.
     *
     * @param playerWon true si gano el jugador humano
     */
    void onGameOver(boolean playerWon);
}
