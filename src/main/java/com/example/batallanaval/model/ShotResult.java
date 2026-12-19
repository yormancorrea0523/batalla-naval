package com.example.batallanaval.model;

/**
 * Resultado de un disparo, con el texto que se muestra al jugador.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public enum ShotResult {
    /** El disparo no tocó ningún barco. */
    AGUA("¡Agua!"),
    /** El disparo tocó una parte de un barco. */
    TOCADO("¡Tocado!"),
    /** El disparo tocó la última parte sana de un barco. */
    HUNDIDO("¡Hundido!");

    /** Texto que se muestra al jugador. */
    private final String message;

    /**
     * Constructor de cada resultado.
     *
     * @param message texto para mostrar
     */
    ShotResult(String message) {
        this.message = message;
    }

    /** @return mensaje para mostrar en la interfaz. */
    public String getMessage() {
        return message;
    }

    /** @return true si quien disparó conserva el turno (tocado o hundido). */
    public boolean keepsTurn() {
        return this != AGUA;
    }
}
