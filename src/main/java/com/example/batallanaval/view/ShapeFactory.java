package com.example.batallanaval.view;

import com.example.batallanaval.model.Orientation;
import com.example.batallanaval.model.ShipType;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

/**
 * Dibuja con FIGURAS 2D de JavaFX (Polygon, Rectangle, Circle, Line) cada
 * barco y cada marca del juego: agua (X), tocado (explosión) y hundido (llamas).
 * No usa imágenes.
 * <p>
 * Idea para dibujar en las dos orientaciones: las medidas de cada figura se
 * dan "a lo largo" del barco y "a lo ancho" del barco. Si el barco es
 * horizontal, lo largo es el eje x y lo ancho el eje y; si es vertical, se
 * intercambian. Eso lo resuelven los métodos auxiliares {@link #rect},
 * {@link #polygon}, {@link #circle} y {@link #line}.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public final class ShapeFactory {

    /** Verde fosforescente del radar: contornos y detalles. */
    private static final Color RADAR_GREEN = Color.web("#39ff14");

    /** Verde claro para luces y líneas finas. */
    private static final Color LIGHT_GREEN = Color.web("#b6ffb0");

    /** Color del casco de un barco normal. */
    private static final Color HULL = Color.web("#0f4d24");

    /** Color oscuro para torres y cañones. */
    private static final Color HULL_DARK = Color.web("#07301a");

    /** Color de la cubierta. */
    private static final Color DECK = Color.web("#1f7a3c");

    /** Color del casco de un barco hundido. */
    private static final Color SUNK_HULL = Color.web("#5a0f0f");

    /** Color de la cubierta de un barco hundido. */
    private static final Color SUNK_DECK = Color.web("#8a1c1c");

    /** No se crean objetos de esta clase: solo tiene métodos estáticos. */
    private ShapeFactory() {
    }

    /**
     * Crea la figura de un barco según su tipo.
     *
     * @param type        tipo de barco
     * @param orientation horizontal o vertical
     * @param cell        tamaño en píxeles de una casilla
     * @param sunk        true para dibujarlo con colores de hundido
     * @return grupo de figuras; su esquina superior izquierda es la casilla de la proa
     */
    public static Group createShip(ShipType type, Orientation orientation, double cell, boolean sunk) {
        if (type == ShipType.PORTAAVIONES) {
            return aircraftCarrier(orientation, cell, sunk);
        } else if (type == ShipType.SUBMARINO) {
            return submarine(orientation, cell, sunk);
        } else if (type == ShipType.DESTRUCTOR) {
            return destroyer(orientation, cell, sunk);
        } else {
            return frigate(cell, sunk);
        }
    }

    /** Portaaviones (4 casillas): casco largo, pista con línea discontinua y torre de mando. */
    private static Group aircraftCarrier(Orientation o, double cell, boolean sunk) {
        double length = cell * 4;
        Polygon hull = polygon(o,
                cell * 0.1, cell * 0.2,
                length - cell * 0.35, cell * 0.2,
                length - cell * 0.1, cell * 0.5,
                length - cell * 0.35, cell * 0.8,
                cell * 0.1, cell * 0.8);
        hull.setFill(sunk ? SUNK_HULL : HULL);
        hull.setStroke(RADAR_GREEN);

        Rectangle deck = rect(o, cell * 0.2, cell * 0.3, length - cell * 0.6, cell * 0.4);
        deck.setFill(sunk ? SUNK_DECK : DECK);

        Line runway = line(o, cell * 0.3, cell * 0.5, length - cell * 0.5, cell * 0.5);
        runway.setStroke(LIGHT_GREEN);
        runway.getStrokeDashArray().addAll(cell * 0.15, cell * 0.1);

        Rectangle tower = rect(o, length * 0.6, cell * 0.08, cell * 0.35, cell * 0.25);
        tower.setFill(sunk ? SUNK_HULL : HULL_DARK);
        tower.setStroke(RADAR_GREEN);

        return new Group(hull, deck, runway, tower);
    }

    /** Submarino (3 casillas): cuerpo redondeado, torreta, periscopio y ventanas. */
    private static Group submarine(Orientation o, double cell, boolean sunk) {
        double length = cell * 3;
        Rectangle body = rect(o, cell * 0.1, cell * 0.3, length - cell * 0.2, cell * 0.45);
        body.setArcWidth(cell * 0.45);
        body.setArcHeight(cell * 0.45);
        body.setFill(sunk ? SUNK_HULL : HULL_DARK);
        body.setStroke(RADAR_GREEN);

        Rectangle tower = rect(o, length * 0.4, cell * 0.15, cell * 0.5, cell * 0.2);
        tower.setFill(sunk ? SUNK_DECK : HULL);
        tower.setStroke(RADAR_GREEN);

        Line periscope = line(o, length * 0.4 + cell * 0.35, cell * 0.15, length * 0.4 + cell * 0.35, cell * 0.04);
        periscope.setStroke(RADAR_GREEN);
        periscope.setStrokeWidth(2);

        Group group = new Group(body, tower, periscope);
        for (int i = 0; i < 3; i++) {
            Circle window = circle(o, cell * (0.6 + i * 0.8), cell * 0.52, cell * 0.06);
            window.setFill(LIGHT_GREEN);
            group.getChildren().add(window);
        }
        return group;
    }

    /** Destructor (2 casillas): casco en punta, puente de mando y cañón. */
    private static Group destroyer(Orientation o, double cell, boolean sunk) {
        double length = cell * 2;
        Polygon hull = polygon(o,
                cell * 0.1, cell * 0.3,
                length - cell * 0.4, cell * 0.3,
                length - cell * 0.05, cell * 0.5,
                length - cell * 0.4, cell * 0.72,
                cell * 0.1, cell * 0.72);
        hull.setFill(sunk ? SUNK_HULL : HULL);
        hull.setStroke(RADAR_GREEN);

        Rectangle bridge = rect(o, cell * 0.35, cell * 0.38, cell * 0.55, cell * 0.26);
        bridge.setFill(sunk ? SUNK_DECK : DECK);
        bridge.setStroke(RADAR_GREEN);

        Line barrel = line(o, length * 0.62, cell * 0.51, length * 0.62 + cell * 0.35, cell * 0.51);
        barrel.setStroke(RADAR_GREEN);
        barrel.setStrokeWidth(3);

        Circle turret = circle(o, length * 0.62, cell * 0.51, cell * 0.11);
        turret.setFill(sunk ? SUNK_HULL : HULL_DARK);
        turret.setStroke(RADAR_GREEN);

        return new Group(hull, bridge, barrel, turret);
    }

    /**
     * Fragata (1 casilla): barco pequeño con mástil y bandera. Ocupa una sola
     * casilla, así que se dibuja igual en las dos orientaciones.
     */
    private static Group frigate(double cell, boolean sunk) {
        Polygon hull = new Polygon(
                cell * 0.12, cell * 0.55,
                cell * 0.88, cell * 0.55,
                cell * 0.72, cell * 0.8,
                cell * 0.28, cell * 0.8);
        hull.setFill(sunk ? SUNK_HULL : HULL);
        hull.setStroke(RADAR_GREEN);

        Line mast = new Line(cell * 0.5, cell * 0.55, cell * 0.5, cell * 0.15);
        mast.setStroke(RADAR_GREEN);
        mast.setStrokeWidth(2);

        Polygon flag = new Polygon(
                cell * 0.5, cell * 0.15,
                cell * 0.75, cell * 0.25,
                cell * 0.5, cell * 0.35);
        flag.setFill(sunk ? Color.BLACK : Color.web("#e63946"));

        return new Group(hull, mast, flag);
    }

    // ---------------------------------------------------------------- marcas de disparo

    /**
     * Marca de AGUA: una X verde con una onda alrededor.
     *
     * @param cell tamaño de la casilla
     * @return figura de la marca
     */
    public static Group createMissMarker(double cell) {
        Circle ripple = new Circle(cell / 2, cell / 2, cell * 0.32, Color.TRANSPARENT);
        ripple.setStroke(Color.web("#39ff14", 0.45));

        double margin = cell * 0.27;
        Line line1 = new Line(margin, margin, cell - margin, cell - margin);
        Line line2 = new Line(cell - margin, margin, margin, cell - margin);
        line1.setStroke(RADAR_GREEN);
        line2.setStroke(RADAR_GREEN);
        line1.setStrokeWidth(3);
        line2.setStrokeWidth(3);

        return new Group(ripple, line1, line2);
    }

    /**
     * Marca de TOCADO: una explosión (estrella naranja con centro amarillo).
     *
     * @param cell tamaño de la casilla
     * @return figura de la marca
     */
    public static Group createHitMarker(double cell) {
        Polygon star = new Polygon();
        int points = 8;
        // La estrella alterna puntas largas (radio grande) y cortas (radio pequeño).
        for (int i = 0; i < points * 2; i++) {
            double radius;
            if (i % 2 == 0) {
                radius = cell * 0.42;
            } else {
                radius = cell * 0.2;
            }
            double angle = Math.PI * i / points;
            star.getPoints().add(cell / 2 + radius * Math.cos(angle));
            star.getPoints().add(cell / 2 + radius * Math.sin(angle));
        }
        star.setFill(Color.web("#ff7b00"));
        star.setStroke(Color.web("#c1121f"));

        Circle core = new Circle(cell / 2, cell / 2, cell * 0.13, Color.web("#ffd60a"));
        return new Group(star, core);
    }

    /**
     * Marca de HUNDIDO: una llama roja con centro amarillo.
     *
     * @param cell tamaño de la casilla
     * @return figura de la marca
     */
    public static Group createSunkMarker(double cell) {
        Polygon outer = new Polygon(
                cell * 0.5, cell * 0.12,
                cell * 0.72, cell * 0.45,
                cell * 0.68, cell * 0.78,
                cell * 0.32, cell * 0.78,
                cell * 0.28, cell * 0.45);
        outer.setFill(Color.web("#d00000"));

        Polygon inner = new Polygon(
                cell * 0.5, cell * 0.38,
                cell * 0.6, cell * 0.58,
                cell * 0.57, cell * 0.74,
                cell * 0.43, cell * 0.74,
                cell * 0.4, cell * 0.58);
        inner.setFill(Color.web("#ffba08"));

        return new Group(outer, inner);
    }

    // ---------------------------------------------------------------- auxiliares de orientación

    /**
     * Crea un rectángulo dando su posición y tamaño a lo largo y a lo ancho del barco.
     *
     * @param o      orientación del barco
     * @param along  posición a lo largo del barco
     * @param across posición a lo ancho del barco
     * @param length medida a lo largo
     * @param width  medida a lo ancho
     * @return el rectángulo en coordenadas x, y
     */
    private static Rectangle rect(Orientation o, double along, double across, double length, double width) {
        if (o == Orientation.HORIZONTAL) {
            return new Rectangle(along, across, length, width);
        }
        return new Rectangle(across, along, width, length);
    }

    /**
     * Crea un polígono con puntos dados en pares (a lo largo, a lo ancho).
     *
     * @param o      orientación del barco
     * @param points pares de números: a lo largo, a lo ancho, a lo largo, a lo ancho...
     * @return el polígono en coordenadas x, y
     */
    private static Polygon polygon(Orientation o, double... points) {
        Polygon polygon = new Polygon();
        for (int i = 0; i < points.length; i += 2) {
            double along = points[i];
            double across = points[i + 1];
            if (o == Orientation.HORIZONTAL) {
                polygon.getPoints().addAll(along, across);
            } else {
                polygon.getPoints().addAll(across, along);
            }
        }
        return polygon;
    }

    /**
     * Crea un círculo con su centro dado a lo largo y a lo ancho del barco.
     *
     * @param o      orientación del barco
     * @param along  centro a lo largo
     * @param across centro a lo ancho
     * @param radius radio
     * @return el círculo en coordenadas x, y
     */
    private static Circle circle(Orientation o, double along, double across, double radius) {
        if (o == Orientation.HORIZONTAL) {
            return new Circle(along, across, radius);
        }
        return new Circle(across, along, radius);
    }

    /**
     * Crea una línea con sus extremos dados a lo largo y a lo ancho del barco.
     *
     * @param o       orientación del barco
     * @param along1  inicio a lo largo
     * @param across1 inicio a lo ancho
     * @param along2  fin a lo largo
     * @param across2 fin a lo ancho
     * @return la línea en coordenadas x, y
     */
    private static Line line(Orientation o, double along1, double across1, double along2, double across2) {
        if (o == Orientation.HORIZONTAL) {
            return new Line(along1, across1, along2, across2);
        }
        return new Line(across1, along1, across2, along2);
    }
}
