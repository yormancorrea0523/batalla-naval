package com.example.batallanaval.persistence;

import com.example.batallanaval.model.Game;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Guarda y carga la partida (HU-5 y HU-6) usando dos tipos de archivo:
 * <ul>
 *   <li><b>Serializable</b> ({@code partida.ser}): el objeto {@link Game} completo,
 *       con los dos tableros, para restaurar el estado exacto.</li>
 *   <li><b>Plano</b> ({@code jugador.txt}): texto legible con el nickname y la
 *       cantidad de barcos hundidos de cada lado.</li>
 * </ul>
 * Los métodos lanzan {@link IOException}, que es una excepción de Java MARCADA.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class GameRepository {

    /** Nombre del archivo serializado con la partida. */
    public static final String GAME_FILE = "partida.ser";
    /** Nombre del archivo plano con los datos del jugador. */
    public static final String PLAYER_FILE = "jugador.txt";

    /** Carpeta donde se guardan los archivos. */
    private final Path saveDirectory;

    /** Usa la carpeta {@code partidas_guardadas} dentro de la carpeta donde se ejecuta el juego. */
    public GameRepository() {
        this(Paths.get("partidas_guardadas"));
    }

    /**
     * @param saveDirectory carpeta donde se guardan los archivos
     */
    public GameRepository(Path saveDirectory) {
        this.saveDirectory = saveDirectory;
    }

    /** @return ruta del archivo serializado. */
    public Path getGameFile() {
        return saveDirectory.resolve(GAME_FILE);
    }

    /** @return ruta del archivo plano. */
    public Path getPlayerFile() {
        return saveDirectory.resolve(PLAYER_FILE);
    }

    /**
     * Guarda la partida en los dos archivos.
     *
     * @param game partida a guardar
     * @throws IOException si no se puede escribir en disco
     */
    public void save(Game game) throws IOException {
        Files.createDirectories(saveDirectory);
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(getGameFile()))) {
            out.writeObject(game);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(getPlayerFile(), StandardCharsets.UTF_8)) {
            writer.write("nickname=" + game.getNickname());
            writer.newLine();
            writer.write("barcosHundidosPorJugador=" + game.getMachineBoard().countSunkShips());
            writer.newLine();
            writer.write("barcosHundidosPorMaquina=" + game.getPlayerBoard().countSunkShips());
            writer.newLine();
            writer.write("estado=" + game.getPhase());
            writer.newLine();
        }
    }

    /** @return true si existe una partida guardada. */
    public boolean hasSavedGame() {
        return Files.exists(getGameFile());
    }

    /**
     * Carga la última partida guardada.
     *
     * @return la partida restaurada
     * @throws IOException si el archivo no existe, está dañado o es de otra versión
     */
    public Game load() throws IOException {
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(getGameFile()))) {
            return (Game) in.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new InvalidClassException("El archivo de guardado no contiene una partida válida");
        }
    }

    /**
     * Lee el archivo plano del jugador.
     *
     * @return pares clave-valor (nickname, barcos hundidos, estado), en el orden del archivo
     * @throws IOException si no se puede leer
     */
    public Map<String, String> readPlayerInfo() throws IOException {
        Map<String, String> info = new LinkedHashMap<>();
        try (BufferedReader reader = Files.newBufferedReader(getPlayerFile(), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                int separator = line.indexOf('=');
                if (separator > 0) {
                    info.put(line.substring(0, separator), line.substring(separator + 1));
                }
            }
        }
        return info;
    }

    /**
     * Borra los archivos de guardado (al empezar una partida nueva).
     *
     * @throws IOException si no se pueden borrar
     */
    public void deleteSave() throws IOException {
        Files.deleteIfExists(getGameFile());
        Files.deleteIfExists(getPlayerFile());
    }
}
