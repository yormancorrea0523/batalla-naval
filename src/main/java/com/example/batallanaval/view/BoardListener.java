package com.example.batallanaval.view;

import javafx.scene.input.MouseButton;

/**
 * Eventos que un {@link BoardView} le avisa al controlador.
 * <p>
 * Tiene varios métodos, pero cada pantalla solo necesita algunos; por eso
 * existe {@link BoardListenerAdapter}.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public interface BoardListener {

    /**
     * Se hizo clic en una casilla.
     *
     * @param row    fila
     * @param col    columna
     * @param button botón del mouse (izquierdo, derecho)
     */
    void onCellClicked(int row, int col, MouseButton button);

    /**
     * El mouse pasó por encima de una casilla.
     *
     * @param row fila
     * @param col columna
     */
    void onCellHovered(int row, int col);

    /** El mouse salió del tablero. */
    void onBoardExited();

    /**
     * Se está arrastrando algo sobre una casilla.
     *
     * @param row  fila
     * @param col  columna
     * @param data texto que viaja con el arrastre (el tipo de barco)
     * @return true si se acepta soltarlo ahí
     */
    boolean onDragOverCell(int row, int col, String data);

    /**
     * Se soltó algo sobre una casilla.
     *
     * @param row  fila
     * @param col  columna
     * @param data texto que viaja con el arrastre (el tipo de barco)
     * @return true si se colocó correctamente
     */
    boolean onDropOnCell(int row, int col, String data);
}
