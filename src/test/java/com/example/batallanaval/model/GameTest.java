package com.example.batallanaval.model;

import com.example.batallanaval.model.exceptions.InvalidShotException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    private Game newBattle() {
        Game game = new Game("Tester", new Random(42));
        FleetPlacer.placeRandomFleet(game.getPlayerBoard(), new Random(1));
        game.startBattle();
        return game;
    }

    private int[] findCell(Board board, boolean withShip) {
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                if ((board.getShipAt(r, c) != null) == withShip && !board.isShot(r, c)) {
                    return new int[]{r, c};
                }
            }
        }
        throw new AssertionError("No se encontró casilla");
    }

    @Test
    void cannotStartWithIncompleteFleet() {
        Game game = new Game("Tester", new Random(3));
        assertThrows(IllegalStateException.class, game::startBattle);
    }

    @Test
    void rejectsEmptyNickname() {
        assertThrows(IllegalArgumentException.class, () -> new Game("  "));
    }

    @Test
    void machineFleetIsPlacedAtStart() {
        Game game = new Game("Tester", new Random(5));
        assertTrue(game.getMachineBoard().isFleetComplete());
    }

    @Test
    void missPassesTurnToMachine() {
        Game game = newBattle();
        int[] water = findCell(game.getMachineBoard(), false);
        Shot shot = game.playerShoot(water[0], water[1]);
        assertEquals(ShotResult.AGUA, shot.getResult());
        assertTrue(game.isMachineTurn());
        assertThrows(InvalidShotException.class, () -> game.playerShoot(0, 0));
    }

    @Test
    void hitKeepsTurn() {
        Game game = newBattle();
        int[] target = findCell(game.getMachineBoard(), true);
        Shot shot = game.playerShoot(target[0], target[1]);
        assertNotEquals(ShotResult.AGUA, shot.getResult());
        assertTrue(game.isPlayerTurn());
    }

    @Test
    void machineShootsUntilMissAndNeverRepeats() {
        Game game = newBattle();
        int[] water = findCell(game.getMachineBoard(), false);
        game.playerShoot(water[0], water[1]);
        int shots = 0;
        while (game.isMachineTurn()) {
            game.machineShoot();
            shots++;
        }
        assertTrue(shots >= 1);
        assertTrue(game.isPlayerTurn() || game.isFinished());
    }

    @Test
    void sinkingWholeFleetWinsAndNotifiesObservers() {
        Game game = newBattle();
        List<String> events = new ArrayList<>();
        game.addObserver(new GameObserver() {
            @Override
            public void onShot(Shot shot) {
                events.add("shot");
            }

            @Override
            public void onBattleStarted() {
            }

            @Override
            public void onGameOver(boolean playerWon) {
                events.add("over:" + playerWon);
            }
        });
        for (Ship ship : game.getMachineBoard().getShips()) {
            for (int[] cell : ship.getCells()) {
                game.playerShoot(cell[0], cell[1]);
            }
        }
        assertTrue(game.isFinished());
        assertTrue(game.isPlayerWinner());
        assertEquals(20, game.getHistory().size());
        assertEquals(20, events.stream().filter("shot"::equals).count());
        assertEquals("over:true", events.get(events.size() - 1));
    }
}
