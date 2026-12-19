package com.example.batallanaval.controller;

import com.example.batallanaval.model.Game;
import com.example.batallanaval.persistence.GameRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Map;

/**
 * Controlador de la pantalla de inicio (HU-6).
 * <p>
 * Si hay una partida guardada sin terminar, ofrece continuarla. Si la última
 * partida ya terminó, solo permite iniciar una nueva.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class WelcomeController {

    /** Recuadro con la opción de continuar (solo si hay partida guardada). */
    @FXML
    private VBox continueBox;
    /** Resumen de la partida guardada (leído del archivo plano). */
    @FXML
    private Label savedGameLabel;
    /** Botón "Continuar partida". */
    @FXML
    private Button continueButton;
    /** Campo para escribir el nickname. */
    @FXML
    private TextField nicknameField;
    /** Mensajes para el jugador (errores o avisos). */
    @FXML
    private Label messageLabel;

    /** Lee y borra los archivos de guardado. */
    private final GameRepository repository = new GameRepository();
    /** Partida guardada sin terminar (null si no hay). */
    private Game savedGame;

    /** Lo llama JavaFX al cargar el FXML: revisa si hay partida guardada. */
    @FXML
    private void initialize() {
        showContinueOption(false);
        if (!repository.hasSavedGame()) {
            return;
        }
        try {
            Game game = repository.load();
            if (game.isFinished()) {
                messageLabel.setText("Tu última partida ya terminó. Inicia una nueva.");
                return;
            }
            savedGame = game;
            savedGameLabel.setText(describeSavedGame(game));
            nicknameField.setText(game.getNickname());
            showContinueOption(true);
        } catch (IOException e) {
            messageLabel.setText("No se pudo leer la partida guardada; inicia una nueva.");
        }
    }

    /**
     * Arma el resumen de la partida guardada usando el archivo plano.
     *
     * @param game partida cargada (se usa si el archivo plano no se puede leer)
     * @return texto con nickname y barcos hundidos
     */
    private String describeSavedGame(Game game) {
        try {
            // Se lee el archivo plano para mostrar el resumen guardado.
            Map<String, String> info = repository.readPlayerInfo();
            return "Jugador: " + info.getOrDefault("nickname", game.getNickname())
                    + "\nBarcos enemigos hundidos: " + info.getOrDefault("barcosHundidosPorJugador", "0")
                    + "\nTus barcos hundidos: " + info.getOrDefault("barcosHundidosPorMaquina", "0");
        } catch (IOException e) {
            return "Jugador: " + game.getNickname();
        }
    }

    /**
     * Muestra u oculta el recuadro de "Continuar partida".
     *
     * @param visible true para mostrarlo
     */
    private void showContinueOption(boolean visible) {
        continueBox.setVisible(visible);
        continueBox.setManaged(visible);
    }

    /** Botón "Continuar partida". */
    @FXML
    private void onContinue() {
        if (savedGame != null) {
            openGame(savedGame);
        }
    }

    /** Botón "Nueva partida": valida el nickname y crea la partida. */
    @FXML
    private void onNewGame() {
        String nickname = nicknameField.getText() == null ? "" : nicknameField.getText().trim();
        if (nickname.isEmpty()) {
            messageLabel.setText("Escribe tu nickname para empezar.");
            nicknameField.requestFocus();
            return;
        }
        if (nickname.length() > 20) {
            messageLabel.setText("El nickname puede tener máximo 20 caracteres.");
            return;
        }
        try {
            repository.deleteSave();
        } catch (IOException e) {
            messageLabel.setText("No se pudo borrar la partida anterior: " + e.getMessage());
            return;
        }
        openGame(new Game(nickname));
    }

    /**
     * Abre la pantalla de juego con la partida dada.
     *
     * @param game partida nueva o cargada
     */
    private void openGame(Game game) {
        Stage stage = (Stage) nicknameField.getScene().getWindow();
        try {
            Navigator.showGame(stage, game, repository);
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "No se pudo abrir el juego: " + e.getMessage());
            alert.showAndWait();
        }
    }

    /** Botón "Cómo se juega": abre la ventana de instrucciones. */
    @FXML
    private void onShowHelp() {
        try {
            Navigator.showHelp(nicknameField.getScene().getWindow());
        } catch (IOException e) {
            messageLabel.setText("No se pudo abrir la ayuda: " + e.getMessage());
        }
    }
}
