package com.example.batallanaval.model;

import com.example.batallanaval.model.exceptions.InvalidShotException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Lógica de una partida de Batalla Naval: humano contra máquina. No conoce
 * nada de la interfaz gráfica: el controlador le pide acciones y consulta su
 * estado.
 * <p>
 * Reglas de turnos (HU-2): si el disparo es agua, el turno pasa al oponente;
 * si es tocado o hundido, quien disparó vuelve a disparar.
 * <p>
 * Es Serializable: se guarda completa en un archivo (HU-5).
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class Game implements Serializable {

    /** Versión de la clase para la serialización (debe coincidir al cargar un archivo). */
    private static final long serialVersionUID = 1L;

    /** Nombre del jugador humano. */
    private final String nickname;

    /** Tablero de posición del humano (sus barcos y los disparos de la máquina). */
    private final Board playerBoard = new Board();

    /** Tablero de la máquina (donde dispara el humano). */
    private final Board machineBoard = new Board();

    /** Forma en que la máquina elige sus disparos (al azar). */
    private final ShotStrategy machineStrategy;

    /** Etapa actual: colocación, batalla o terminada. */
    private GamePhase phase = GamePhase.PLACEMENT;

    /** true si le toca al humano, false si le toca a la máquina. */
    private boolean playerTurn = true;

    /** Al terminar: true si ganó el humano. */
    private boolean playerWon;

    /** ESTRUCTURA DE DATOS: lista con el historial de disparos, en orden. */
    private final List<Shot> history = new ArrayList<>();

    /**
     * Observadores que reciben los avisos de la partida.
     * <p>
     * Es {@code transient}: NO se guarda en el archivo, porque son objetos de
     * la interfaz (controlador) que no se pueden serializar. Al cargar una
     * partida este campo queda en null y se vuelve a crear vacío.
     */
    private transient List<GameObserver> observers;

    /**
     * Crea una partida nueva: la máquina ubica su flota al azar y el jugador
     * empieza con su tablero vacío.
     *
     * @param nickname nombre del jugador
     * @throws IllegalArgumentException si el nickname está vacío
     */
    public Game(String nickname) {
        this(nickname, new Random());
    }

    /**
     * Crea una partida con un generador aleatorio dado (se usa en las pruebas
     * para que el resultado siempre sea el mismo).
     *
     * @param nickname nombre del jugador
     * @param random   generador de números aleatorios
     */
    public Game(String nickname, Random random) {
        if (nickname == null || nickname.isBlank()) {
            // Excepción de Java NO MARCADA.
            throw new IllegalArgumentException("El nickname no puede estar vacío");
        }
        this.nickname = nickname.trim();
        this.machineStrategy = new RandomShotStrategy(random);
        FleetPlacer.placeRandomFleet(machineBoard, random);
    }

    // ---------------------------------------------------------------- observadores

    /**
     * Registra un observador que será avisado de cada jugada.
     *
     * @param observer observador
     */
    public void addObserver(GameObserver observer) {
        getObservers().add(observer);
    }

    /** Quita todos los observadores (al salir de la pantalla de juego). */
    public void clearObservers() {
        getObservers().clear();
    }

    /**
     * Devuelve la lista de observadores, creándola si está en null (pasa
     * después de cargar una partida guardada, ver el campo {@code observers}).
     *
     * @return lista de observadores
     */
    private List<GameObserver> getObservers() {
        if (observers == null) {
            observers = new ArrayList<>();
        }
        return observers;
    }

    // ---------------------------------------------------------------- jugadas

    /**
     * Pasa de la colocación de barcos a la batalla. Desde aquí los barcos ya
     * no se pueden mover (HU-1).
     *
     * @throws IllegalStateException si faltan barcos o la batalla ya empezó (Java, no marcada)
     */
    public void startBattle() {
        if (phase != GamePhase.PLACEMENT) {
            throw new IllegalStateException("La batalla ya comenzó");
        }
        if (!playerBoard.isFleetComplete()) {
            throw new IllegalStateException("Debes colocar los " + ShipType.totalShips() + " barcos antes de empezar");
        }
        phase = GamePhase.BATTLE;
        playerTurn = true;
        for (GameObserver observer : new ArrayList<>(getObservers())) {
            observer.onBattleStarted();
        }
    }

    /**
     * El jugador humano dispara al tablero de la máquina.
     *
     * @param row fila
     * @param col columna
     * @return el disparo con su resultado
     * @throws InvalidShotException si no es su turno o ya disparó en esa casilla (propia, no marcada)
     */
    public Shot playerShoot(int row, int col) {
        if (phase != GamePhase.BATTLE || !playerTurn) {
            throw new InvalidShotException("No es tu turno");
        }
        ShotResult result = machineBoard.receiveShot(row, col);
        Shot shot = new Shot(row, col, result, true);
        afterShot(shot, machineBoard);
        return shot;
    }

    /**
     * La máquina dispara al tablero del jugador, eligiendo la casilla al azar.
     *
     * @return el disparo con su resultado
     * @throws InvalidShotException si no es el turno de la máquina
     */
    public Shot machineShoot() {
        if (phase != GamePhase.BATTLE || playerTurn) {
            throw new InvalidShotException("No es el turno de la máquina");
        }
        int[] cell = machineStrategy.nextShot(playerBoard);
        ShotResult result = playerBoard.receiveShot(cell[0], cell[1]);
        Shot shot = new Shot(cell[0], cell[1], result, false);
        afterShot(shot, playerBoard);
        return shot;
    }

    /**
     * Lo que pasa después de cualquier disparo: se guarda en el historial, se
     * revisa si alguien ganó, se decide de quién es el turno y se avisa a los
     * observadores.
     *
     * @param shot        disparo realizado
     * @param targetBoard tablero que recibió el disparo
     */
    private void afterShot(Shot shot, Board targetBoard) {
        history.add(shot);
        if (targetBoard.allShipsSunk()) {
            // Quien disparó hundió toda la flota: gana.
            phase = GamePhase.FINISHED;
            playerWon = shot.isByPlayer();
        } else if (shot.getResult() == ShotResult.AGUA) {
            // Agua: el turno pasa al otro jugador.
            playerTurn = !shot.isByPlayer();
        }
        // Tocado o hundido: el turno no cambia, se vuelve a disparar.

        for (GameObserver observer : new ArrayList<>(getObservers())) {
            observer.onShot(shot);
        }
        if (phase == GamePhase.FINISHED) {
            for (GameObserver observer : new ArrayList<>(getObservers())) {
                observer.onGameOver(playerWon);
            }
        }
    }

    // ---------------------------------------------------------------- consultas

    /** @return nickname del jugador. */
    public String getNickname() {
        return nickname;
    }

    /** @return tablero de posición del jugador humano. */
    public Board getPlayerBoard() {
        return playerBoard;
    }

    /** @return tablero de la máquina (el "tablero principal" donde dispara el humano). */
    public Board getMachineBoard() {
        return machineBoard;
    }

    /** @return etapa actual. */
    public GamePhase getPhase() {
        return phase;
    }

    /** @return true si le toca al jugador humano. */
    public boolean isPlayerTurn() {
        return playerTurn;
    }

    /** @return true si está en batalla y le toca a la máquina. */
    public boolean isMachineTurn() {
        return phase == GamePhase.BATTLE && !playerTurn;
    }

    /** @return true si la partida terminó. */
    public boolean isFinished() {
        return phase == GamePhase.FINISHED;
    }

    /** @return true si terminó y ganó el humano. */
    public boolean isPlayerWinner() {
        return playerWon;
    }

    /** @return historial de disparos de solo lectura, del primero al último. */
    public List<Shot> getHistory() {
        return Collections.unmodifiableList(history);
    }
}
