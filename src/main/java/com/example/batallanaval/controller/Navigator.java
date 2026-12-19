package com.example.batallanaval.controller;

import com.example.batallanaval.BatallaNavalApplication;
import com.example.batallanaval.model.Game;
import com.example.batallanaval.persistence.GameRepository;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;

/**
 * Cambia entre la pantalla de inicio y la pantalla de juego cargando los
 * archivos FXML correspondientes.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public final class Navigator {

    /** Hoja de estilos que usan todas las pantallas. */
    private static final String STYLES = "styles.css";

    /** No se crean objetos de esta clase: solo tiene métodos estáticos. */
    private Navigator() {
        // Clase de utilidad.
    }

    /**
     * Muestra la pantalla de inicio.
     *
     * @param stage ventana principal
     * @throws IOException si no se encuentra o no se puede leer el FXML (excepción MARCADA)
     */
    public static void showWelcome(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(resource("welcome-view.fxml"));
        Parent root = loader.load();
        stage.setResizable(true);
        setRoot(stage, root);
        stage.sizeToScene();
        stage.setResizable(false);
        stage.centerOnScreen();
    }

    /**
     * Muestra la pantalla de juego con una partida (nueva o cargada).
     *
     * @param stage      ventana principal
     * @param game       partida a jugar
     * @param repository dónde se guarda automáticamente
     * @throws IOException si no se puede leer el FXML
     */
    public static void showGame(Stage stage, Game game, GameRepository repository) throws IOException {
        FXMLLoader loader = new FXMLLoader(resource("game-view.fxml"));
        Parent root = loader.load();
        GameController controller = loader.getController();
        setRoot(stage, root);
        controller.init(game, repository);
        stage.setResizable(true);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    /**
     * Abre la ventana "Cómo se juega" encima de la ventana actual. Mientras
     * está abierta no se puede usar la ventana de atrás (ventana modal).
     *
     * @param owner ventana desde la que se abre
     * @throws IOException si no se puede leer el FXML
     */
    public static void showHelp(Window owner) throws IOException {
        FXMLLoader loader = new FXMLLoader(resource("help-view.fxml"));
        Parent root = loader.load();
        Stage helpStage = new Stage();
        helpStage.setTitle("Cómo se juega");
        helpStage.initOwner(owner);
        helpStage.initModality(Modality.WINDOW_MODAL);
        setRoot(helpStage, root);
        helpStage.setResizable(false);
        helpStage.showAndWait();
    }

    /**
     * Crea la escena con la pantalla dada, le aplica los estilos y la pone en la ventana.
     *
     * @param stage ventana donde se muestra
     * @param root  contenido de la pantalla (cargado del FXML)
     */
    private static void setRoot(Stage stage, Parent root) {
        Scene scene = new Scene(root);
        scene.setFill(Color.BLACK);
        URL css = resource(STYLES);
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        stage.setScene(scene);
    }

    /**
     * Busca un archivo (FXML o CSS) en la carpeta de recursos del juego.
     *
     * @param name nombre del archivo
     * @return ubicación del archivo, o null si no existe
     */
    private static URL resource(String name) {
        return BatallaNavalApplication.class.getResource(name);
    }
}
