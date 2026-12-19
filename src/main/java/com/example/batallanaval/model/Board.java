package com.example.batallanaval.model;

import com.example.batallanaval.model.exceptions.InvalidPlacementException;
import com.example.batallanaval.model.exceptions.InvalidShotException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tablero de 10x10 de un jugador: guarda dónde están sus barcos y qué
 * casillas han recibido disparos.
 * <p>
 * ESTRUCTURAS DE DATOS usadas:
 * <ul>
 *   <li>Matriz {@code Ship[][]}: qué barco ocupa cada casilla (acceso directo).</li>
 *   <li>Matriz {@code boolean[][]}: qué casillas ya recibieron disparo.</li>
 *   <li>Lista {@code ArrayList<Ship>}: la flota colocada.</li>
 *   <li>Tabla {@code HashMap<ShipType, Integer>}: cuántos barcos de cada tipo hay.</li>
 * </ul>
 * Es Serializable para guardar la partida (HU-5).
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class Board implements Serializable {

    /** Versión de la clase para la serialización (debe coincidir al cargar un archivo). */
    private static final long serialVersionUID = 1L;

    /** Tamaño del tablero (10x10). */
    public static final int SIZE = 10;

    /** Qué barco ocupa cada casilla (null = agua). */
    private final Ship[][] shipGrid = new Ship[SIZE][SIZE];

    /** Qué casillas ya recibieron un disparo. */
    private final boolean[][] shotGrid = new boolean[SIZE][SIZE];

    /** Barcos colocados en el tablero. */
    private final List<Ship> ships = new ArrayList<>();

    /** Cuántos barcos de cada tipo se han colocado. */
    private final Map<ShipType, Integer> placedCount = new HashMap<>();

    /**
     * Convierte una casilla al formato del enunciado: letra de columna (A-J)
     * + número de fila (1-10).
     *
     * @param row fila (0-9)
     * @param col columna (0-9)
     * @return por ejemplo "A1" o "J10"
     */
    public static String coordinateName(int row, int col) {
        return (char) ('A' + col) + String.valueOf(row + 1);
    }

    /**
     * @param row fila
     * @param col columna
     * @return true si la casilla está dentro del tablero
     */
    public static boolean isInside(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    /**
     * Verifica si un barco se puede colocar, sin colocarlo.
     *
     * @param type        tipo de barco
     * @param row         fila de la proa
     * @param col         columna de la proa
     * @param orientation orientación
     * @return true si cabe, no se superpone y aún quedan barcos de ese tipo
     */
    public boolean canPlace(ShipType type, int row, int col, Orientation orientation) {
        return placementError(type, row, col, orientation) == null;
    }

    /**
     * Explica por qué un barco no se puede colocar.
     *
     * @param type        tipo de barco
     * @param row         fila de la proa
     * @param col         columna de la proa
     * @param orientation orientación
     * @return el motivo, o null si sí se puede colocar
     */
    public String placementError(ShipType type, int row, int col, Orientation orientation) {
        try {
            validatePlacement(type, row, col, orientation);
            return null;
        } catch (InvalidPlacementException e) {
            return e.getMessage();
        }
    }

    /**
     * Coloca un barco en el tablero.
     *
     * @param type        tipo de barco
     * @param row         fila de la proa
     * @param col         columna de la proa
     * @param orientation orientación
     * @return el barco colocado
     * @throws InvalidPlacementException si se sale del tablero, se superpone
     *                                   o ya están todos los barcos de ese tipo
     */
    public Ship placeShip(ShipType type, int row, int col, Orientation orientation)
            throws InvalidPlacementException {
        validatePlacement(type, row, col, orientation);
        Ship ship = ShipFactory.createShip(type, row, col, orientation);
        for (int[] cell : ship.getCells()) {
            shipGrid[cell[0]][cell[1]] = ship;
        }
        ships.add(ship);
        placedCount.put(type, placedCount.getOrDefault(type, 0) + 1);
        return ship;
    }

    /**
     * Revisa todas las reglas de colocación: que queden barcos de ese tipo,
     * que no se salga del tablero y que no se superponga con otro barco.
     *
     * @param type        tipo de barco
     * @param row         fila de la proa
     * @param col         columna de la proa
     * @param orientation orientación
     * @throws InvalidPlacementException con el motivo, si alguna regla no se cumple
     */
    private void validatePlacement(ShipType type, int row, int col, Orientation orientation)
            throws InvalidPlacementException {
        if (remainingToPlace(type) <= 0) {
            throw new InvalidPlacementException(
                    "Ya colocaste todos los barcos de tipo " + type.getDisplayName());
        }
        int endRow = orientation == Orientation.VERTICAL ? row + type.getSize() - 1 : row;
        int endCol = orientation == Orientation.HORIZONTAL ? col + type.getSize() - 1 : col;
        if (!isInside(row, col) || !isInside(endRow, endCol)) {
            throw new InvalidPlacementException("El barco se sale del tablero");
        }
        for (int i = 0; i < type.getSize(); i++) {
            int r = orientation == Orientation.VERTICAL ? row + i : row;
            int c = orientation == Orientation.HORIZONTAL ? col + i : col;
            if (shipGrid[r][c] != null) {
                throw new InvalidPlacementException(
                        "El barco se superpone con otro en " + coordinateName(r, c));
            }
        }
    }

    /**
     * Quita un barco del tablero (solo se usa antes de iniciar la batalla,
     * para que el jugador pueda reubicarlo).
     *
     * @param ship barco a quitar
     */
    public void removeShip(Ship ship) {
        if (ships.remove(ship)) {
            for (int[] cell : ship.getCells()) {
                shipGrid[cell[0]][cell[1]] = null;
            }
            placedCount.put(ship.getType(), placedCount.getOrDefault(ship.getType(), 0) - 1);
        }
    }

    /** Quita todos los barcos (para "Colocar al azar" o reiniciar). */
    public void clearShips() {
        // Se recorre una copia porque removeShip modifica la lista original.
        for (Ship ship : new ArrayList<>(ships)) {
            removeShip(ship);
        }
    }

    /**
     * @param type tipo de barco
     * @return cuántos barcos de ese tipo faltan por colocar
     */
    public int remainingToPlace(ShipType type) {
        return type.getQuantity() - placedCount.getOrDefault(type, 0);
    }

    /** @return true si ya se colocaron los 10 barcos. */
    public boolean isFleetComplete() {
        return ships.size() == ShipType.totalShips();
    }

    /**
     * Dispara a una casilla del tablero.
     *
     * @param row fila
     * @param col columna
     * @return AGUA, TOCADO o HUNDIDO
     * @throws IllegalArgumentException si la casilla está fuera del tablero (Java, no marcada)
     * @throws InvalidShotException     si ya se había disparado ahí (propia, no marcada)
     */
    public ShotResult receiveShot(int row, int col) {
        if (!isInside(row, col)) {
            throw new IllegalArgumentException("Casilla fuera del tablero: " + row + "," + col);
        }
        if (shotGrid[row][col]) {
            throw new InvalidShotException("Ya disparaste en " + coordinateName(row, col));
        }
        shotGrid[row][col] = true;
        Ship ship = shipGrid[row][col];
        if (ship == null) {
            return ShotResult.AGUA;
        }
        ship.registerHit(row, col);
        return ship.isSunk() ? ShotResult.HUNDIDO : ShotResult.TOCADO;
    }

    /**
     * @param row fila
     * @param col columna
     * @return true si esa casilla ya recibió un disparo
     */
    public boolean isShot(int row, int col) {
        return shotGrid[row][col];
    }

    /**
     * @param row fila
     * @param col columna
     * @return el barco en esa casilla, o null si hay agua
     */
    public Ship getShipAt(int row, int col) {
        return shipGrid[row][col];
    }

    /**
     * Calcula qué se debe dibujar en una casilla.
     *
     * @param row fila
     * @param col columna
     * @return estado de la casilla
     */
    public CellState getCellState(int row, int col) {
        Ship ship = shipGrid[row][col];
        if (shotGrid[row][col]) {
            if (ship == null) {
                return CellState.MISS;
            }
            return ship.isSunk() ? CellState.SUNK : CellState.HIT;
        }
        return ship == null ? CellState.WATER : CellState.SHIP;
    }

    /** @return lista de solo lectura con los barcos colocados. */
    public List<Ship> getShips() {
        return Collections.unmodifiableList(ships);
    }

    /** @return cuántos barcos de este tablero están hundidos. */
    public int countSunkShips() {
        int sunk = 0;
        for (Ship ship : ships) {
            if (ship.isSunk()) {
                sunk++;
            }
        }
        return sunk;
    }

    /** @return true si la flota está completa y todos sus barcos hundidos. */
    public boolean allShipsSunk() {
        return isFleetComplete() && countSunkShips() == ships.size();
    }
}
