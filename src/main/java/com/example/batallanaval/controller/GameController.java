package com.example.batallanaval.controller;

import com.example.batallanaval.model.Board;
import com.example.batallanaval.model.FleetPlacer;
import com.example.batallanaval.model.Game;
import com.example.batallanaval.model.GameObserver;
import com.example.batallanaval.model.GamePhase;
import com.example.batallanaval.model.Orientation;
import com.example.batallanaval.model.Ship;
import com.example.batallanaval.model.ShipFactory;
import com.example.batallanaval.model.ShipType;
import com.example.batallanaval.model.Shot;
import com.example.batallanaval.model.exceptions.InvalidPlacementException;
import com.example.batallanaval.model.exceptions.InvalidShotException;
import com.example.batallanaval.persistence.AutoSaveObserver;
import com.example.batallanaval.persistence.GameRepository;
import com.example.batallanaval.view.BoardListenerAdapter;
import com.example.batallanaval.view.BoardView;
import com.example.batallanaval.view.ShapeFactory;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.WritableImage;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Controlador de la pantalla de juego.
 * <p>
 * Conecta la vista (FXML + {@link BoardView}) con el modelo ({@link Game}):
 * <ul>
 *   <li>Colocación de barcos arrastrándolos al tablero de posición (HU-1).</li>
 *   <li>Disparos en el tablero principal (HU-2).</li>
 *   <li>Opción para ver la flota de la máquina antes de empezar (HU-3).</li>
 *   <li>Turnos de la máquina con una pausa para que se vean (HU-4).</li>
 *   <li>Guardado automático mediante {@link AutoSaveObserver} (HU-5).</li>
 * </ul>
 * Implementa {@link GameObserver} para redibujar cada vez que hay un disparo.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class GameController implements GameObserver {

    /** Tamaño en píxeles de cada casilla de los tableros. */
    private static final double CELL = 38;

    /** Tamaño en píxeles de una casilla en los barcos del panel derecho. */
    private static final double PALETTE_CELL = 22;

    /** Pausa antes de cada disparo de la máquina, para que el jugador lo vea. */
    private static final Duration MACHINE_DELAY = Duration.millis(750);

    /** Contenedor principal de la pantalla. */
    @FXML
    private BorderPane root;
    /** Muestra el nickname del jugador. */
    @FXML
    private Label playerLabel;
    /** Mensajes para el jugador (turno, resultado, errores). */
    @FXML
    private Label statusLabel;
    /** Lugar donde va el tablero de posición. */
    @FXML
    private StackPane playerBoardHolder;
    /** Lugar donde va el tablero principal (enemigo). */
    @FXML
    private StackPane enemyBoardHolder;
    /** Texto que se ve mientras el tablero enemigo está oculto. */
    @FXML
    private Label enemyPlaceholder;
    /** Título del tablero enemigo. */
    @FXML
    private Label enemyTitleLabel;
    /** Panel derecho durante la colocación de barcos. */
    @FXML
    private VBox placementPanel;
    /** Lista de barcos que se pueden arrastrar. */
    @FXML
    private VBox shipPalette;
    /** Muestra la orientación actual (horizontal o vertical). */
    @FXML
    private Label orientationLabel;
    /** Botón para ver la flota de la máquina (HU-3). */
    @FXML
    private ToggleButton revealEnemyToggle;
    /** Botón "¡Comenzar batalla!". */
    @FXML
    private Button startButton;
    /** Panel derecho durante la batalla. */
    @FXML
    private VBox battlePanel;
    /** Marcador de barcos hundidos. */
    @FXML
    private Label scoreLabel;
    /** Historial de disparos. */
    @FXML
    private ListView<String> historyList;

    /** Tablero gráfico del jugador humano. */
    private final BoardView playerBoardView = new BoardView(CELL);

    /** Tablero gráfico de la máquina. */
    private final BoardView enemyBoardView = new BoardView(CELL);

    /** ESTRUCTURA DE DATOS: tabla (mapa) de tipo de barco a su etiqueta en el panel. */
    private final Map<ShipType, Label> paletteLabels = new HashMap<>();

    /** Partida que se está jugando. */
    private Game game;

    /** Guarda la partida automáticamente después de cada jugada. */
    private AutoSaveObserver autoSaver;

    /** Orientación con la que se arrastran los barcos. */
    private Orientation currentOrientation = Orientation.HORIZONTAL;

    /** Temporizador de la pausa antes del disparo de la máquina. */
    private PauseTransition machineTimer;

    /** Lo llama JavaFX al cargar el FXML. */
    @FXML
    private void initialize() {
        playerBoardHolder.getChildren().add(playerBoardView);
        enemyBoardHolder.getChildren().add(enemyBoardView);
        playerBoardView.setListener(new PlacementListener());
        enemyBoardView.setListener(new ShootingListener());
        buildPalette();
        root.sceneProperty().addListener((obs, oldScene, newScene) -> registerKeys(newScene));
    }

    /**
     * Recibe la partida que se va a jugar. Lo llama {@link Navigator}.
     *
     * @param game       partida nueva o cargada
     * @param repository repositorio para el guardado automático
     */
    public void init(Game game, GameRepository repository) {
        this.game = game;
        this.autoSaver = new AutoSaveObserver(game, repository, message -> showError(message));
        game.clearObservers();
        game.addObserver(autoSaver);
        game.addObserver(this);
        playerLabel.setText("Jugador: " + game.getNickname());
        if (game.getPhase() != GamePhase.PLACEMENT) {
            historyList.getItems().add("¡Comienza la batalla!");
            for (Shot shot : game.getHistory()) {
                historyList.getItems().add(shot.describe());
            }
            historyList.getItems().add("— Partida restaurada —");
            historyList.scrollTo(historyList.getItems().size() - 1);
        }
        autoSaver.saveNow();
        refresh();
        if (game.getPhase() == GamePhase.BATTLE && !game.getHistory().isEmpty()) {
            statusLabel.setText(game.isPlayerTurn()
                    ? "Partida restaurada: es tu turno."
                    : "Partida restaurada: turno de la máquina...");
        }
        if (game.isMachineTurn()) {
            scheduleMachineTurn();
        }
    }

    // ================================================================ colocación (HU-1)

    /** Crea en el panel derecho un elemento arrastrable por cada tipo de barco. */
    private void buildPalette() {
        for (ShipType type : ShipType.values()) {
            Group figure = ShapeFactory.createShip(type, Orientation.HORIZONTAL, PALETTE_CELL, false);
            Label label = new Label();
            label.getStyleClass().add("palette-label");
            VBox item = new VBox(2, figure, label);
            item.setAlignment(Pos.CENTER_LEFT);
            item.getStyleClass().add("palette-item");
            item.setOnDragDetected(event -> startShipDrag(item, type));
            paletteLabels.put(type, label);
            shipPalette.getChildren().add(item);
        }
    }

    /**
     * Empieza a arrastrar un barco desde el panel. Lo que viaja con el
     * arrastre es el nombre del tipo de barco (por ejemplo "SUBMARINO").
     *
     * @param source elemento del panel que se arrastra
     * @param type   tipo de barco
     */
    private void startShipDrag(VBox source, ShipType type) {
        if (game == null || game.getPhase() != GamePhase.PLACEMENT
                || game.getPlayerBoard().remainingToPlace(type) == 0) {
            return;
        }
        Dragboard dragboard = source.startDragAndDrop(TransferMode.MOVE);
        ClipboardContent content = new ClipboardContent();
        content.putString(type.name());
        dragboard.setContent(content);
        // Imagen que sigue al cursor: el barco al tamaño real del tablero.
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        WritableImage image = ShapeFactory.createShip(type, currentOrientation, CELL, false).snapshot(params, null);
        dragboard.setDragView(image, CELL / 2, CELL / 2);
    }

    /**
     * Hace que la tecla R gire la orientación de los barcos.
     *
     * @param scene escena de la pantalla de juego
     */
    private void registerKeys(Scene scene) {
        if (scene != null) {
            scene.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.R) {
                    onRotate();
                }
            });
        }
    }

    /** Botón "Rotar": cambia la orientación con la que se arrastran los barcos. */
    @FXML
    private void onRotate() {
        currentOrientation = currentOrientation.toggle();
        refresh();
    }

    /** Botón "Al azar": coloca toda la flota del jugador aleatoriamente. */
    @FXML
    private void onRandomFleet() {
        FleetPlacer.placeRandomFleet(game.getPlayerBoard(), new Random());
        statusLabel.setText("Flota colocada al azar. Puedes ajustarla o comenzar.");
        afterPlacementChange();
    }

    /** Botón "Limpiar": quita todos los barcos del tablero. */
    @FXML
    private void onClearFleet() {
        game.getPlayerBoard().clearShips();
        afterPlacementChange();
    }

    /** Botón "Ver tablero del oponente": solo disponible antes de iniciar (HU-3). */
    @FXML
    private void onToggleReveal() {
        refresh();
    }

    /** Botón "Comenzar batalla". */
    @FXML
    private void onStartBattle() {
        try {
            game.startBattle();
            revealEnemyToggle.setSelected(false);
            historyList.getItems().add("¡Comienza la batalla!");
        } catch (IllegalStateException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    /** Después de colocar, girar o quitar barcos: guarda y redibuja. */
    private void afterPlacementChange() {
        autoSaver.saveNow();
        refresh();
    }

    /**
     * Eventos del tablero de posición durante la colocación. Extiende el
     * adaptador y solo sobrescribe lo que necesita.
     */
    private class PlacementListener extends BoardListenerAdapter {

        @Override
        public boolean onDragOverCell(int row, int col, String data) {
            if (game.getPhase() != GamePhase.PLACEMENT) {
                return false;
            }
            ShipType type = parseType(data);
            if (type == null) {
                return false;
            }
            Board board = game.getPlayerBoard();
            String error = board.placementError(type, row, col, currentOrientation);
            boolean valid = error == null;
            statusLabel.setText(valid
                    ? "Suelta para colocar el " + type.getDisplayName().toLowerCase() + " en " + Board.coordinateName(row, col) + "."
                    : "No se puede colocar ahí: " + error.toLowerCase() + ".");
            playerBoardView.showPreview(
                    ShipFactory.createShip(type, row, col, currentOrientation).getCells(), valid);
            return valid;
        }

        @Override
        public boolean onDropOnCell(int row, int col, String data) {
            ShipType type = parseType(data);
            if (type == null || game.getPhase() != GamePhase.PLACEMENT) {
                return false;
            }
            try {
                game.getPlayerBoard().placeShip(type, row, col, currentOrientation);
                statusLabel.setText(type.getDisplayName() + " colocado en " + Board.coordinateName(row, col) + ".");
                afterPlacementChange();
                return true;
            } catch (InvalidPlacementException e) {
                statusLabel.setText(e.getMessage());
                return false;
            }
        }

        @Override
        public void onCellClicked(int row, int col, MouseButton button) {
            if (game.getPhase() != GamePhase.PLACEMENT) {
                return; // HU-1: después de iniciar, los barcos no se pueden modificar.
            }
            Ship ship = game.getPlayerBoard().getShipAt(row, col);
            if (ship == null) {
                return;
            }
            if (button == MouseButton.SECONDARY) {
                game.getPlayerBoard().removeShip(ship);
                statusLabel.setText(ship.getType().getDisplayName() + " devuelto a la paleta.");
            } else {
                rotatePlacedShip(ship);
            }
            afterPlacementChange();
        }

        @Override
        public void onBoardExited() {
            playerBoardView.clearPreview();
        }
    }

    /**
     * Gira un barco ya colocado. Si girado no cabe, lo deja como estaba.
     *
     * @param ship barco a girar
     */
    private void rotatePlacedShip(Ship ship) {
        Board board = game.getPlayerBoard();
        board.removeShip(ship);
        try {
            board.placeShip(ship.getType(), ship.getRow(), ship.getCol(), ship.getOrientation().toggle());
            statusLabel.setText(ship.getType().getDisplayName() + " girado.");
        } catch (InvalidPlacementException e) {
            try {
                // No cabe girado: se vuelve a poner como estaba.
                board.placeShip(ship.getType(), ship.getRow(), ship.getCol(), ship.getOrientation());
            } catch (InvalidPlacementException impossible) {
                throw new IllegalStateException(impossible);
            }
            statusLabel.setText("No se puede girar ahí: " + e.getMessage().toLowerCase());
        }
    }

    /**
     * Convierte el texto del arrastre en un tipo de barco.
     *
     * @param data texto recibido, por ejemplo "FRAGATA"
     * @return el tipo de barco, o null si el texto no es un barco
     */
    private ShipType parseType(String data) {
        try {
            return ShipType.valueOf(data);
        } catch (IllegalArgumentException e) {
            return null; // Se arrastró algo que no es un barco.
        }
    }

    // ================================================================ disparos (HU-2, HU-4)

    /** Eventos del tablero principal (enemigo): clic para disparar. */
    private class ShootingListener extends BoardListenerAdapter {

        @Override
        public void onCellClicked(int row, int col, MouseButton button) {
            if (button != MouseButton.PRIMARY || game.getPhase() != GamePhase.BATTLE || !game.isPlayerTurn()) {
                return;
            }
            try {
                game.playerShoot(row, col);
            } catch (InvalidShotException e) {
                statusLabel.setText(e.getMessage() + ". Elige otra casilla.");
                return;
            }
            if (game.isMachineTurn()) {
                scheduleMachineTurn();
            }
        }
    }

    /**
     * Programa el disparo de la máquina después de una pausa. Si la máquina
     * acierta, vuelve a programar otro disparo.
     */
    private void scheduleMachineTurn() {
        machineTimer = new PauseTransition(MACHINE_DELAY);
        machineTimer.setOnFinished(event -> {
            if (!game.isMachineTurn()) {
                return;
            }
            game.machineShoot();
            if (game.isMachineTurn()) {
                scheduleMachineTurn(); // Acertó: vuelve a disparar.
            }
        });
        machineTimer.play();
    }

    /** Observer: se llama después de cada disparo para actualizar la pantalla. */
    @Override
    public void onShot(Shot shot) {
        String line = shot.describe();
        historyList.getItems().add(line);
        historyList.scrollTo(historyList.getItems().size() - 1);
        refresh();
        if (!game.isFinished()) {
            if (game.isPlayerTurn()) {
                statusLabel.setText(line + " Te toca disparar.");
            } else {
                statusLabel.setText(line + " Turno de la máquina...");
            }
        }
    }

    /** Observer: al empezar la batalla se cambia el panel derecho. */
    @Override
    public void onBattleStarted() {
        refresh();
    }

    /** Observer: al terminar se muestra quién ganó. */
    @Override
    public void onGameOver(boolean playerWon) {
        String message;
        if (playerWon) {
            message = "¡Ganaste, " + game.getNickname() + "! Hundiste toda la flota enemiga.";
        } else {
            message = "La máquina hundió toda tu flota. ¡Suerte la próxima!";
        }
        statusLabel.setText(message);
        // Se muestra después de terminar de dibujar el último disparo.
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
            if (playerWon) {
                alert.setHeaderText("¡Victoria!");
            } else {
                alert.setHeaderText("Derrota");
            }
            alert.setTitle("Fin de la partida");
            alert.show();
        });
    }

    // ================================================================ dibujo de la pantalla

    /**
     * Redibuja toda la pantalla según el estado de la partida: tableros,
     * paneles, marcador y mensajes.
     */
    private void refresh() {
        if (game == null) {
            return;
        }
        boolean placing = game.getPhase() == GamePhase.PLACEMENT;
        Board playerBoard = game.getPlayerBoard();
        Board machineBoard = game.getMachineBoard();

        playerBoardView.render(playerBoard, true);

        setShown(placementPanel, placing);
        setShown(battlePanel, !placing);
        boolean showEnemy = !placing || revealEnemyToggle.isSelected();
        enemyBoardView.setVisible(showEnemy);
        enemyPlaceholder.setVisible(!showEnemy);
        if (placing) {
            enemyTitleLabel.setText(showEnemy ? "Flota del oponente (solo verificación)" : "Territorio enemigo");
            enemyBoardView.render(machineBoard, true);
            enemyBoardView.setInteractive(false);
            refreshPalette();
            int missing = ShipType.totalShips() - playerBoard.getShips().size();
            startButton.setDisable(missing > 0);
            if (missing > 0 && (statusLabel.getText() == null || statusLabel.getText().isEmpty())) {
                statusLabel.setText("Arrastra tus barcos al tablero de posición.");
            }
        } else {
            enemyTitleLabel.setText("Territorio enemigo (tablero principal)");
            enemyBoardView.render(machineBoard, false);
            enemyBoardView.setInteractive(game.getPhase() == GamePhase.BATTLE && game.isPlayerTurn());
            scoreLabel.setText("Barcos enemigos hundidos: " + machineBoard.countSunkShips() + " / " + ShipType.totalShips()
                    + "\nTus barcos hundidos: " + playerBoard.countSunkShips() + " / " + ShipType.totalShips());
            if (game.getPhase() == GamePhase.BATTLE && game.isPlayerTurn() && game.getHistory().isEmpty()) {
                statusLabel.setText("Tu turno: haz clic en el tablero enemigo para disparar.");
            }
        }
        if (game.isFinished()) {
            statusLabel.setText(game.isPlayerWinner()
                    ? "¡Ganaste! Hundiste toda la flota enemiga."
                    : "Perdiste: la máquina hundió toda tu flota.");
        }
    }

    /** Actualiza cuántos barcos de cada tipo faltan y la orientación actual. */
    private void refreshPalette() {
        Board board = game.getPlayerBoard();
        for (ShipType type : ShipType.values()) {
            int remaining = board.remainingToPlace(type);
            Label label = paletteLabels.get(type);
            label.setText(type.getDisplayName() + " (" + type.getSize() + ") — quedan " + remaining);
            label.getParent().setOpacity(remaining == 0 ? 0.35 : 1);
        }
        if (currentOrientation == Orientation.HORIZONTAL) {
            orientationLabel.setText("Orientación: horizontal (R)");
        } else {
            orientationLabel.setText("Orientación: vertical (R)");
        }
    }

    /**
     * Muestra u oculta un elemento; si está oculto no ocupa espacio.
     *
     * @param node  elemento
     * @param shown true para mostrarlo
     */
    private void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }

    // ================================================================ menú

    /** Botón "Menú principal": vuelve al inicio; la partida ya quedó guardada. */
    @FXML
    private void onBackToMenu() {
        if (machineTimer != null) {
            machineTimer.stop();
        }
        game.clearObservers();
        try {
            Navigator.showWelcome((Stage) root.getScene().getWindow());
        } catch (IOException e) {
            showError("No se pudo abrir el menú: " + e.getMessage());
        }
    }

    /**
     * Muestra una ventana de error.
     *
     * @param message texto del error
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setTitle("Error");
        alert.show();
    }

    /** Botón "Cómo se juega": abre la ventana de instrucciones. */
    @FXML
    private void onShowHelp() {
        try {
            Navigator.showHelp(root.getScene().getWindow());
        } catch (IOException e) {
            showError("No se pudo abrir la ayuda: " + e.getMessage());
        }
    }
}
