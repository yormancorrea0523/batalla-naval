package com.example.batallanaval.view;

import com.example.batallanaval.model.Board;
import com.example.batallanaval.model.CellState;
import com.example.batallanaval.model.Ship;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

import java.util.List;

/**
 * Vista de un tablero de 10x10 con columnas A-J y filas 1-10.
 * <p>
 * Se dibuja en capas sobre un {@link Pane}:
 * <ol>
 *   <li>Agua: un rectángulo por casilla.</li>
 *   <li>Vista previa: casillas verdes/rojas mientras se arrastra un barco.</li>
 *   <li>Barcos: la figura completa de cada barco.</li>
 *   <li>Marcas: X, explosiones y llamas.</li>
 * </ol>
 * La vista no decide nada: solo dibuja el {@link Board} que recibe y avisa los
 * eventos del mouse a un {@link BoardListener}.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class BoardView extends GridPane {

    /** Color del fondo de cada casilla (pantalla de radar). */
    private static final Color WATER = Color.web("#020d05");

    /** Color de la casilla cuando el mouse está encima (para apuntar). */
    private static final Color WATER_HOVER = Color.web("#0b3d1a");

    /** Color de las líneas de la cuadrícula: verde fosforescente tenue. */
    private static final Color GRID = Color.web("#39ff14", 0.35);

    /** Tamaño en píxeles de cada casilla. */
    private final double cell;

    /** Panel donde se dibuja el tablero (sin las coordenadas). */
    private final Pane boardPane = new Pane();

    /** Capa con la vista previa verde/roja al arrastrar un barco. */
    private final Pane previewLayer = new Pane();

    /** Capa con las figuras de los barcos. */
    private final Pane shipLayer = new Pane();

    /** Capa con las marcas de disparo (X, explosión, llamas). */
    private final Pane markerLayer = new Pane();

    /** Rectángulos de agua de cada casilla (para resaltar la casilla apuntada). */
    private final Rectangle[][] waterCells = new Rectangle[Board.SIZE][Board.SIZE];

    /** Quién recibe los eventos del tablero. Al inicio uno vacío que no hace nada. */
    private BoardListener listener = new BoardListenerAdapter() {
    };

    /** true si el tablero resalta la casilla bajo el mouse (tablero para disparar). */
    private boolean interactive;

    /**
     * @param cell tamaño en píxeles de cada casilla
     */
    public BoardView(double cell) {
        this.cell = cell;
        getStyleClass().add("board-view");
        buildCoordinates();
        buildWater();

        double size = cell * Board.SIZE;
        boardPane.setPrefSize(size, size);
        boardPane.setMinSize(size, size);
        boardPane.setMaxSize(size, size);
        // Las capas de encima no deben "robar" los clics: los recibe boardPane.
        previewLayer.setMouseTransparent(true);
        shipLayer.setMouseTransparent(true);
        markerLayer.setMouseTransparent(true);
        boardPane.getChildren().addAll(previewLayer, shipLayer, markerLayer);
        add(boardPane, 1, 1);
        registerEvents();
    }

    /** Crea las etiquetas de columnas (A-J) arriba y de filas (1-10) a la izquierda. */
    private void buildCoordinates() {
        HBox numbers = new HBox();
        VBox letters = new VBox();
        for (int i = 0; i < Board.SIZE; i++) {
            // Columnas con letras (A-J) y filas con números (1-10), como en el enunciado.
            Label number = new Label(String.valueOf((char) ('A' + i)));
            number.setMinWidth(cell);
            number.setPrefWidth(cell);
            number.setAlignment(Pos.CENTER);
            number.getStyleClass().add("coordinate");
            numbers.getChildren().add(number);

            Label letter = new Label(String.valueOf(i + 1));
            letter.setMinHeight(cell);
            letter.setPrefHeight(cell);
            letter.setMinWidth(cell * 0.6);
            letter.setAlignment(Pos.CENTER);
            letter.getStyleClass().add("coordinate");
            letters.getChildren().add(letter);
        }
        add(numbers, 1, 0);
        add(letters, 0, 1);
    }

    /**
     * Crea los 100 rectángulos de las casillas y, encima, los círculos y la
     * cruz de una pantalla de radar (solo decoración).
     */
    private void buildWater() {
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Rectangle water = new Rectangle(c * cell, r * cell, cell, cell);
                water.setFill(WATER);
                water.setStroke(GRID);
                water.setMouseTransparent(true);
                waterCells[r][c] = water;
                boardPane.getChildren().add(water);
            }
        }
        double center = cell * Board.SIZE / 2;
        for (int i = 1; i <= 3; i++) {
            Circle ring = new Circle(center, center, center * i / 3, Color.TRANSPARENT);
            ring.setStroke(Color.web("#39ff14", 0.18));
            ring.setMouseTransparent(true);
            boardPane.getChildren().add(ring);
        }
        Line horizontal = new Line(0, center, center * 2, center);
        Line vertical = new Line(center, 0, center, center * 2);
        horizontal.setStroke(Color.web("#39ff14", 0.18));
        vertical.setStroke(Color.web("#39ff14", 0.18));
        horizontal.setMouseTransparent(true);
        vertical.setMouseTransparent(true);
        boardPane.getChildren().addAll(horizontal, vertical);
    }

    /**
     * Convierte una posición del mouse en píxeles a la casilla correspondiente.
     *
     * @param x posición horizontal en píxeles
     * @param y posición vertical en píxeles
     * @return {fila, columna}, o null si está fuera del tablero
     */
    private int[] cellAt(double x, double y) {
        int col = (int) (x / cell);
        int row = (int) (y / cell);
        return Board.isInside(row, col) ? new int[]{row, col} : null;
    }

    /** Conecta los eventos del mouse y del arrastre con el {@link BoardListener}. */
    private void registerEvents() {
        boardPane.setOnMouseClicked(e -> {
            int[] pos = cellAt(e.getX(), e.getY());
            if (pos != null) {
                listener.onCellClicked(pos[0], pos[1], e.getButton());
            }
        });
        boardPane.setOnMouseMoved(e -> {
            int[] pos = cellAt(e.getX(), e.getY());
            highlightHover(pos);
            if (pos != null) {
                listener.onCellHovered(pos[0], pos[1]);
            }
        });
        boardPane.setOnMouseExited(e -> {
            highlightHover(null);
            listener.onBoardExited();
        });
        // Arrastre: se acepta soltar solo si el controlador dice que es válido.
        boardPane.setOnDragOver(e -> {
            Dragboard db = e.getDragboard();
            int[] pos = cellAt(e.getX(), e.getY());
            if (db.hasString() && pos != null && listener.onDragOverCell(pos[0], pos[1], db.getString())) {
                e.acceptTransferModes(TransferMode.MOVE);
            }
            e.consume();
        });
        boardPane.setOnDragExited(e -> {
            clearPreview();
            listener.onBoardExited();
        });
        boardPane.setOnDragDropped(e -> {
            Dragboard db = e.getDragboard();
            int[] pos = cellAt(e.getX(), e.getY());
            boolean success = db.hasString() && pos != null
                    && listener.onDropOnCell(pos[0], pos[1], db.getString());
            e.setDropCompleted(success);
            clearPreview();
            e.consume();
        });
    }

    /**
     * Aclara la casilla que está bajo el mouse (solo si el tablero es interactivo).
     *
     * @param pos casilla apuntada, o null para no resaltar ninguna
     */
    private void highlightHover(int[] pos) {
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                boolean hovered = interactive && pos != null && pos[0] == r && pos[1] == c;
                waterCells[r][c].setFill(hovered ? WATER_HOVER : WATER);
            }
        }
    }

    /**
     * @param listener quién recibe los eventos del tablero
     */
    public void setListener(BoardListener listener) {
        this.listener = listener;
    }

    /**
     * Activa o desactiva el resaltado y el cursor de mira (para disparar).
     *
     * @param interactive true si se puede hacer clic en el tablero
     */
    public void setInteractive(boolean interactive) {
        this.interactive = interactive;
        boardPane.setCursor(interactive ? Cursor.CROSSHAIR : Cursor.DEFAULT);
        if (!interactive) {
            highlightHover(null);
        }
    }

    /**
     * Dibuja el estado actual de un tablero.
     *
     * @param board        tablero a dibujar
     * @param revealShips  true para mostrar todos los barcos (tablero propio o
     *                     verificación del profesor); false para mostrar solo los hundidos
     */
    public void render(Board board, boolean revealShips) {
        shipLayer.getChildren().clear();
        markerLayer.getChildren().clear();
        for (Ship ship : board.getShips()) {
            if (revealShips || ship.isSunk()) {
                Node figure = ShapeFactory.createShip(ship.getType(), ship.getOrientation(), cell, ship.isSunk());
                figure.setLayoutX(ship.getCol() * cell);
                figure.setLayoutY(ship.getRow() * cell);
                shipLayer.getChildren().add(figure);
            }
        }
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                CellState state = board.getCellState(r, c);
                Node marker = null;
                if (state == CellState.MISS) {
                    marker = ShapeFactory.createMissMarker(cell);
                } else if (state == CellState.HIT) {
                    marker = ShapeFactory.createHitMarker(cell);
                } else if (state == CellState.SUNK) {
                    marker = ShapeFactory.createSunkMarker(cell);
                }
                if (marker != null) {
                    marker.setLayoutX(c * cell);
                    marker.setLayoutY(r * cell);
                    markerLayer.getChildren().add(marker);
                }
            }
        }
    }

    /**
     * Pinta la vista previa de dónde quedaría un barco.
     *
     * @param cells casillas {fila, columna} que ocuparía (las de fuera del tablero se ignoran)
     * @param valid true = verde (se puede), false = rojo (no se puede)
     */
    public void showPreview(List<int[]> cells, boolean valid) {
        clearPreview();
        for (int[] pos : cells) {
            if (Board.isInside(pos[0], pos[1])) {
                Rectangle r = new Rectangle(pos[1] * cell, pos[0] * cell, cell, cell);
                if (valid) {
                    r.setFill(Color.web("#39ff14", 0.45));
                } else {
                    r.setFill(Color.web("#ff3b3b", 0.55));
                }
                previewLayer.getChildren().add(r);
            }
        }
    }

    /** Borra la vista previa. */
    public void clearPreview() {
        previewLayer.getChildren().clear();
    }
}
