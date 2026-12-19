package com.example.batallanaval.controller;

import com.example.batallanaval.view.ShapeFactory;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Controlador de la ventana "Cómo se juega". Muestra las instrucciones y,
 * junto a cada resultado de disparo, la misma figura 2D que se ve en el tablero.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class HelpController {

    /** Tamaño en píxeles de los íconos de la leyenda. */
    private static final double ICON_SIZE = 34;

    /** Lugar del ícono de agua (X). */
    @FXML
    private StackPane missIcon;

    /** Lugar del ícono de tocado (explosión). */
    @FXML
    private StackPane hitIcon;

    /** Lugar del ícono de hundido (llamas). */
    @FXML
    private StackPane sunkIcon;

    /** Lo llama JavaFX al cargar el FXML: dibuja los íconos de la leyenda. */
    @FXML
    private void initialize() {
        missIcon.getChildren().add(ShapeFactory.createMissMarker(ICON_SIZE));
        hitIcon.getChildren().add(ShapeFactory.createHitMarker(ICON_SIZE));
        sunkIcon.getChildren().add(ShapeFactory.createSunkMarker(ICON_SIZE));
    }

    /** Botón "Entendido": cierra la ventana de ayuda. */
    @FXML
    private void onClose() {
        Stage stage = (Stage) missIcon.getScene().getWindow();
        stage.close();
    }
}
