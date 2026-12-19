package com.example.batallanaval.model;

/**
 * PATRÓN CREACIONAL: Factory (fábrica).
 * <p>
 * Centraliza la creación de barcos. El resto del código no llama a
 * {@code new Ship(...)} directamente sino a esta fábrica, así que si mañana
 * cambia la forma de construir un barco (por ejemplo, una subclase por tipo)
 * solo hay que modificar esta clase.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public final class ShipFactory {

    /** No se crean objetos de esta clase: solo tiene métodos estáticos. */
    private ShipFactory() {
        // Clase de utilidad: no se instancia.
    }

    /**
     * Crea un barco del tipo indicado.
     *
     * @param type        tipo de barco
     * @param row         fila de la proa
     * @param col         columna de la proa
     * @param orientation orientación
     * @return el barco nuevo, sin partes tocadas
     */
    public static Ship createShip(ShipType type, int row, int col, Orientation orientation) {
        if (type == null || orientation == null) {
            // Excepción de Java NO MARCADA.
            throw new IllegalArgumentException("El tipo y la orientación del barco son obligatorios");
        }
        return new Ship(type, row, col, orientation);
    }
}
