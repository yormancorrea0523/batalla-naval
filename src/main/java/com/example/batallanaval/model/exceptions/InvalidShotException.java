package com.example.batallanaval.model.exceptions;

/**
 * Excepción PROPIA y NO MARCADA (unchecked): se lanza cuando se dispara a una
 * casilla en la que ya se había disparado, o cuando no es el turno de quien
 * dispara.
 * <p>
 * Hereda de RuntimeException, así que el compilador no obliga a capturarla;
 * representa un error de uso que la interfaz debería evitar.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class InvalidShotException extends RuntimeException {

    /** Versión de la clase para la serialización (debe coincidir al cargar un archivo). */
    private static final long serialVersionUID = 1L;

    /**
     * @param message explicación del error
     */
    public InvalidShotException(String message) {
        super(message);
    }
}
