package com.example.batallanaval.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.Random;

/**
 * Estrategia de disparo aleatoria, como pide la HU-4.
 * <p>
 * ESTRUCTURA DE DATOS: COLA ({@link Queue}). Al crearse, mete las 100 casillas
 * en orden aleatorio en una cola; cada disparo saca la casilla del frente.
 * Así la máquina nunca repite una casilla y no tiene que "reintentar".
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class RandomShotStrategy implements ShotStrategy {

    /** Versión de la clase para la serialización (debe coincidir al cargar un archivo). */
    private static final long serialVersionUID = 1L;

    /** Casillas que faltan por disparar, en orden aleatorio. */
    private final Queue<int[]> pendingCells = new ArrayDeque<>();

    /** Crea la estrategia con una semilla aleatoria. */
    public RandomShotStrategy() {
        this(new Random());
    }

    /**
     * Crea la estrategia con un generador dado (útil para pruebas repetibles).
     *
     * @param random generador de números aleatorios
     */
    public RandomShotStrategy(Random random) {
        List<int[]> cells = new ArrayList<>();
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                cells.add(new int[]{r, c});
            }
        }
        Collections.shuffle(cells, random);
        pendingCells.addAll(cells);
    }

    @Override
    public int[] nextShot(Board enemyBoard) {
        while (!pendingCells.isEmpty()) {
            int[] cell = pendingCells.poll();
            if (!enemyBoard.isShot(cell[0], cell[1])) {
                return cell;
            }
        }
        // Excepción de Java NO MARCADA: no debería pasar, el juego termina antes.
        throw new IllegalStateException("No quedan casillas para disparar");
    }
}
