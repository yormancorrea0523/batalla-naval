package com.example.batallanaval.persistence;

import com.example.batallanaval.model.Board;
import com.example.batallanaval.model.FleetPlacer;
import com.example.batallanaval.model.Game;
import com.example.batallanaval.model.GamePhase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void savesAndRestoresExactState() throws IOException {
        Game game = new Game("Yorman", new Random(9));
        FleetPlacer.placeRandomFleet(game.getPlayerBoard(), new Random(2));
        game.startBattle();
        game.playerShoot(0, 0);

        GameRepository repository = new GameRepository(tempDir);
        repository.save(game);
        assertTrue(repository.hasSavedGame());

        Game loaded = repository.load();
        assertEquals("Yorman", loaded.getNickname());
        assertEquals(GamePhase.BATTLE, loaded.getPhase());
        assertEquals(game.isPlayerTurn(), loaded.isPlayerTurn());
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                assertEquals(game.getMachineBoard().getCellState(r, c), loaded.getMachineBoard().getCellState(r, c));
                assertEquals(game.getPlayerBoard().getCellState(r, c), loaded.getPlayerBoard().getCellState(r, c));
            }
        }
    }

    @Test
    void writesPlainFileWithNicknameAndSunkShips() throws IOException {
        Game game = new Game("Yorman", new Random(9));
        GameRepository repository = new GameRepository(tempDir);
        repository.save(game);

        assertTrue(Files.readString(repository.getPlayerFile()).contains("nickname=Yorman"));
        Map<String, String> info = repository.readPlayerInfo();
        assertEquals("0", info.get("barcosHundidosPorJugador"));
        assertEquals("0", info.get("barcosHundidosPorMaquina"));
    }

    @Test
    void deleteRemovesFiles() throws IOException {
        GameRepository repository = new GameRepository(tempDir);
        repository.save(new Game("X", new Random(1)));
        repository.deleteSave();
        assertFalse(repository.hasSavedGame());
    }

    @Test
    void loadingMissingFileThrowsCheckedException() {
        GameRepository repository = new GameRepository(tempDir.resolve("no-existe"));
        assertThrows(IOException.class, repository::load);
    }
}
