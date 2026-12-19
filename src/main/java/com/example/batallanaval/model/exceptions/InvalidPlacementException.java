package com.example.batallanaval.model.exceptions;

/**
 * Excepción PROPIA y MARCADA (checked): se lanza cuando un barco no se puede
 * colocar porque se sale del tablero, se superpone con otro barco o ya se
 * colocaron todos los barcos de ese tipo.
 * <p>
 * Al ser marcada, el compilador obliga a quien llama a manejarla con
 * try/catch o a declararla con throws.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class InvalidPlacementException extends Exception {

    /** Versión de la clase para la serialización (debe coincidir al cargar un archivo). */
    private static final long serialVersionUID = 1L;

    /**
     * @param message explicación del error, se muestra al jugador
     */
    public InvalidPlacementException(String message) {
        super(message);
    }
}
