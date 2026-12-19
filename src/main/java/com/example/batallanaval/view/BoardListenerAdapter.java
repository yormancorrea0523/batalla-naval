package com.example.batallanaval.view;

import javafx.scene.input.MouseButton;

/**
 * PATRÓN ESTRUCTURAL: Adapter (adaptador).
 * <p>
 * Implementa {@link BoardListener} con métodos vacíos. Así, quien solo
 * necesita reaccionar a un evento (por ejemplo, el clic en el tablero
 * enemigo para disparar) extiende esta clase y sobrescribe solo ese método,
 * en lugar de implementar los cinco. Es la misma idea de
 * {@code java.awt.event.MouseAdapter}.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public abstract class BoardListenerAdapter implements BoardListener {

    @Override
    public void onCellClicked(int row, int col, MouseButton button) {
    }

    @Override
    public void onCellHovered(int row, int col) {
    }

    @Override
    public void onBoardExited() {
    }

    @Override
    public boolean onDragOverCell(int row, int col, String data) {
        return false;
    }

    @Override
    public boolean onDropOnCell(int row, int col, String data) {
        return false;
    }
}
