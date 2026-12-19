/**
 * Módulo principal del juego Batalla Naval.
 */
module com.example.batallanaval {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.batallanaval to javafx.fxml;
    opens com.example.batallanaval.controller to javafx.fxml;

    exports com.example.batallanaval;
    exports com.example.batallanaval.controller;
    exports com.example.batallanaval.model;
    exports com.example.batallanaval.model.exceptions;
    exports com.example.batallanaval.persistence;
    exports com.example.batallanaval.view;
}
