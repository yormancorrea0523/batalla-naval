package com.example.batallanaval.model;

import com.example.batallanaval.model.exceptions.InvalidPlacementException;
import com.example.batallanaval.model.exceptions.InvalidShotException;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    @Test
    void placesShipAndReportsItsCells() throws InvalidPlacementException {
        Board board = new Board();
        board.placeShip(ShipType.SUBMARINO, 2, 3, Orientation.VERTICAL);
        assertEquals(CellState.SHIP, board.getCellState(2, 3));
        assertEquals(CellState.SHIP, board.getCellState(4, 3));
        assertEquals(CellState.WATER, board.getCellState(5, 3));
        assertEquals(1, board.remainingToPlace(ShipType.SUBMARINO));
    }

    @Test
    void rejectsShipOutsideBoard() {
        Board board = new Board();
        assertThrows(InvalidPlacementException.class,
                () -> board.placeShip(ShipType.PORTAAVIONES, 0, 8, Orientation.HORIZONTAL));
        assertThrows(InvalidPlacementException.class,
                () -> board.placeShip(ShipType.PORTAAVIONES, 7, 0, Orientation.VERTICAL));
    }

    @Test
    void rejectsOverlappingShips() throws InvalidPlacementException {
        Board board = new Board();
        board.placeShip(ShipType.PORTAAVIONES, 5, 2, Orientation.HORIZONTAL);
        assertThrows(InvalidPlacementException.class,
                () -> board.placeShip(ShipType.DESTRUCTOR, 4, 3, Orientation.VERTICAL));
    }

    @Test
    void rejectsMoreShipsThanAllowed() throws InvalidPlacementException {
        Board board = new Board();
        board.placeShip(ShipType.PORTAAVIONES, 0, 0, Orientation.HORIZONTAL);
        assertThrows(InvalidPlacementException.class,
                () -> board.placeShip(ShipType.PORTAAVIONES, 5, 0, Orientation.HORIZONTAL));
    }

    @Test
    void shotResultsAreWaterHitAndSunk() throws InvalidPlacementException {
        Board board = new Board();
        board.placeShip(ShipType.DESTRUCTOR, 0, 0, Orientation.HORIZONTAL);
        assertEquals(ShotResult.AGUA, board.receiveShot(9, 9));
        assertEquals(CellState.MISS, board.getCellState(9, 9));
        assertEquals(ShotResult.TOCADO, board.receiveShot(0, 0));
        assertEquals(CellState.HIT, board.getCellState(0, 0));
        assertEquals(ShotResult.HUNDIDO, board.receiveShot(0, 1));
        assertEquals(CellState.SUNK, board.getCellState(0, 0));
        assertEquals(1, board.countSunkShips());
    }

    @Test
    void frigateSinksWithOneShot() throws InvalidPlacementException {
        Board board = new Board();
        board.placeShip(ShipType.FRAGATA, 4, 4, Orientation.HORIZONTAL);
        assertEquals(ShotResult.HUNDIDO, board.receiveShot(4, 4));
    }

    @Test
    void repeatedShotThrowsUncheckedException() {
        Board board = new Board();
        board.receiveShot(1, 1);
        assertThrows(InvalidShotException.class, () -> board.receiveShot(1, 1));
        assertThrows(IllegalArgumentException.class, () -> board.receiveShot(10, 0));
    }

    @Test
    void randomFleetIsCompleteAndValid() {
        Board board = new Board();
        FleetPlacer.placeRandomFleet(board, new Random(7));
        assertTrue(board.isFleetComplete());
        int shipCells = 0;
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                if (board.getShipAt(r, c) != null) {
                    shipCells++;
                }
            }
        }
        assertEquals(4 + 2 * 3 + 3 * 2 + 4, shipCells); // 20 casillas sin superposición
    }

    @Test
    void removeShipFreesItsCells() throws InvalidPlacementException {
        Board board = new Board();
        Ship ship = board.placeShip(ShipType.SUBMARINO, 0, 0, Orientation.HORIZONTAL);
        board.removeShip(ship);
        assertNull(board.getShipAt(0, 1));
        assertEquals(2, board.remainingToPlace(ShipType.SUBMARINO));
    }
}
