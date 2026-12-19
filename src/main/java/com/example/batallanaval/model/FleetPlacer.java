package com.example.batallanaval.model;

import com.example.batallanaval.model.exceptions.InvalidPlacementException;

import java.util.Random;

/**
 * Coloca una flota completa al azar en un tablero, respetando las reglas
 * (sin salirse ni superponerse). La usa la máquina (HU-4) y también el botón
 * "Colocar al azar" del jugador.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public final class FleetPlacer {

    /** No se crean objetos de esta clase: solo tiene métodos estáticos. */
    private FleetPlacer() {
        // Clase de utilidad.
    }

    /**
     * Vacía el tablero y coloca los 10 barcos en posiciones aleatorias válidas.
     *
     * @param board  tablero a llenar
     * @param random generador de números aleatorios
     */
    public static void placeRandomFleet(Board board, Random random) {
        board.clearShips();
        // Se colocan primero los barcos grandes: así es más fácil que quepan todos.
        for (ShipType type : ShipType.values()) {
            while (board.remainingToPlace(type) > 0) {
                int row = random.nextInt(Board.SIZE);
                int col = random.nextInt(Board.SIZE);
                Orientation orientation = random.nextBoolean() ? Orientation.HORIZONTAL : Orientation.VERTICAL;
                try {
                    board.placeShip(type, row, col, orientation);
                } catch (InvalidPlacementException e) {
                    // Posición inválida: se intenta con otra casilla al azar.
                }
            }
        }
    }
}
