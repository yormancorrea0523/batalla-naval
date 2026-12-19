package com.example.batallanaval.model;

/**
 * Tipos de barco de la flota, con su tamaño (casillas) y la cantidad
 * que cada jugador debe tener, según el enunciado.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public enum ShipType {
    /** 1 portaaviones de 4 casillas. */
    PORTAAVIONES("Portaaviones", 4, 1),
    /** 2 submarinos de 3 casillas. */
    SUBMARINO("Submarino", 3, 2),
    /** 3 destructores de 2 casillas. */
    DESTRUCTOR("Destructor", 2, 3),
    /** 4 fragatas de 1 casilla. */
    FRAGATA("Fragata", 1, 4);

    /** Nombre que se muestra en pantalla. */
    private final String displayName;
    /** Casillas que ocupa. */
    private final int size;
    /** Cuántos hay en una flota completa. */
    private final int quantity;

    /**
     * Constructor de cada tipo.
     *
     * @param displayName nombre para mostrar
     * @param size        casillas que ocupa
     * @param quantity    cuántos hay en la flota
     */
    ShipType(String displayName, int size, int quantity) {
        this.displayName = displayName;
        this.size = size;
        this.quantity = quantity;
    }

    /** @return nombre legible del barco. */
    public String getDisplayName() {
        return displayName;
    }

    /** @return número de casillas que ocupa el barco. */
    public int getSize() {
        return size;
    }

    /** @return cantidad de barcos de este tipo en una flota completa. */
    public int getQuantity() {
        return quantity;
    }

    /** @return cantidad total de barcos de una flota completa (10). */
    public static int totalShips() {
        int total = 0;
        for (ShipType type : values()) {
            total += type.quantity;
        }
        return total;
    }
}
