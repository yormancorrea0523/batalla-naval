package com.example.batallanaval;

import com.example.batallanaval.controller.Navigator;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Punto de entrada de JavaFX. Abre la pantalla de inicio (HU-6), donde el
 * jugador elige continuar la última partida o empezar una nueva.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class BatallaNavalApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        stage.setTitle("Batalla Naval");
        Navigator.showWelcome(stage);
        stage.show();
    }

    /**
     * @param args argumentos de la línea de comandos
     */
    public static void main(String[] args) {
        launch(args);
    }
}
