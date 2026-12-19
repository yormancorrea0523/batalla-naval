package com.example.batallanaval.persistence;

import com.example.batallanaval.model.Game;
import com.example.batallanaval.model.GameObserver;
import com.example.batallanaval.model.Shot;

import java.io.IOException;
import java.util.function.Consumer;

/**
 * Observador que guarda la partida automáticamente después de cada jugada,
 * sea del jugador o de la máquina (HU-5).
 * <p>
 * Es un ejemplo del patrón Observer: el modelo solo avisa "hubo un disparo"
 * y esta clase decide guardar, sin que {@link Game} sepa nada de archivos.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class AutoSaveObserver implements GameObserver {

    /** Partida que se guarda. */
    private final Game game;

    /** Clase que escribe los archivos. */
    private final GameRepository repository;

    /** Acción que se ejecuta si falla el guardado (mostrar un mensaje en pantalla). */
    private final Consumer<String> errorHandler;

    /**
     * @param game         partida a guardar
     * @param repository   dónde guardar
     * @param errorHandler qué hacer si falla el guardado (por ejemplo mostrar un aviso)
     */
    public AutoSaveObserver(Game game, GameRepository repository, Consumer<String> errorHandler) {
        this.game = game;
        this.repository = repository;
        this.errorHandler = errorHandler;
    }

    /** Después de cada disparo (del jugador o de la máquina) se guarda. */
    @Override
    public void onShot(Shot shot) {
        saveNow();
    }

    /** Al empezar la batalla también se guarda. */
    @Override
    public void onBattleStarted() {
        saveNow();
    }

    /** Al terminar no hace falta: ya se guardó con el último disparo. */
    @Override
    public void onGameOver(boolean playerWon) {
    }

    /** Guarda en este momento; si falla, avisa con el manejador de errores. */
    public void saveNow() {
        try {
            repository.save(game);
        } catch (IOException e) {
            errorHandler.accept("No se pudo guardar la partida: " + e.getMessage());
        }
    }
}
