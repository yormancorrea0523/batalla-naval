# Batalla Naval — Mini proyecto 4

Curso **750014C Fundamentos de Programación Orientada a Eventos** — Universidad del Valle.

Juego de Batalla Naval en Java + JavaFX (FXML): un jugador humano contra la máquina, con dos tableros de 10×10 (columnas A–J y filas 1–10). La interfaz tiene estilo de pantalla de radar militar: fondo negro, verde fosforescente y letra de consola.

## Integrantes

| Nombre            | Código  |
|-------------------|---------|
| Santiago Jurado   | 2537685 |
| Samuel Tutalcha   | 2536990 |
| Yorman Correa     | 2538731 |

---

## Cómo ejecutarlo

Requisitos: JDK 17 o superior (probado con JDK 21) e IntelliJ IDEA.

1. En IntelliJ: **File → Open** y elegir la carpeta del proyecto (la que tiene `pom.xml`). IntelliJ descarga JavaFX y JUnit con Maven.
2. Ejecutar la clase `com.example.batallanaval.BatallaNavalApplication`,
   o desde la pestaña Maven: **Plugins → javafx → javafx:run**.
3. Pruebas: clic derecho en `src/test/java` → **Run 'All Tests'** (o `mvn test`).
4. Javadoc: `mvn javadoc:javadoc` (queda en `target/site/apidocs`).

La partida se guarda en la carpeta `partidas_guardadas/` (se crea junto al proyecto al jugar).

## Cómo se juega

El botón **? Cómo se juega** (en el inicio y en la pantalla de juego) abre una ventana con estas mismas instrucciones.


1. **Inicio:** si hay una partida sin terminar, se puede continuar. Si no la hay, o si ya terminó, se escribe el nickname y se empieza una nueva.
2. **Colocar la flota:** se arrastra cada barco desde el panel derecho hasta el tablero.
   - **R** o el botón **Rotar** cambia entre horizontal y vertical.
   - Clic sobre un barco ya colocado lo gira; clic derecho lo devuelve al panel.
   - **Al azar** coloca toda la flota de forma aleatoria.
   - **Ver flota enemiga (profesor)** muestra los barcos de la máquina. Es solo para verificación y únicamente está disponible antes de empezar.
3. **Batalla:** se hace clic en el tablero enemigo para disparar.
   - Agua → X y el turno pasa a la máquina.
   - Tocado → explosión, y se vuelve a disparar.
   - Hundido → se ve el barco completo con llamas, y se vuelve a disparar.

## Estructura (Modelo – Vista – Controlador)

```
src/main/java/com/example/batallanaval/
├── BatallaNavalApplication.java   ← arranque de JavaFX
├── model/                         ← MODELO: reglas del juego, sin nada de interfaz
│   ├── Game.java                  partida: tableros, turnos, etapas
│   ├── Board.java                 tablero 10x10: colocar barcos, recibir disparos
│   ├── Ship.java / ShipType.java  barcos y tipos (tamaño y cantidad)
│   ├── ShipFactory.java           patrón Factory
│   ├── GameObserver.java          patrón Observer
│   ├── ShotStrategy.java / RandomShotStrategy.java   patrón Strategy (IA aleatoria)
│   ├── FleetPlacer.java           coloca una flota al azar (máquina y botón "Al azar")
│   └── exceptions/                excepciones propias
├── persistence/                   ← guardado (archivos planos y serializables)
│   ├── GameRepository.java
│   └── AutoSaveObserver.java
├── view/                          ← VISTA: dibujo con figuras 2D
│   ├── BoardView.java             tablero gráfico
│   ├── ShapeFactory.java          dibujo de barcos, X, explosión y llamas
│   ├── BoardListener.java
│   └── BoardListenerAdapter.java  patrón Adapter
└── controller/                    ← CONTROLADORES de los FXML
    ├── WelcomeController.java     pantalla de inicio (HU-6)
    ├── GameController.java        pantalla de juego (HU-1 a HU-5)
    ├── HelpController.java        ventana "Cómo se juega"
    └── Navigator.java             cambio de pantallas
src/main/resources/com/example/batallanaval/
├── welcome-view.fxml, game-view.fxml, help-view.fxml   ← interfaces hechas en FXML (se abren con Scene Builder)
└── styles.css
```

## Cómo se cumple la rúbrica

| Criterio | Dónde está |
|---|---|
| Interfaz en FXML y JavaFX | `welcome-view.fxml`, `game-view.fxml`, `help-view.fxml`, `styles.css`; botón de ayuda "Cómo se juega" |
| Arquitectura MVC | paquetes `model`, `view`, `controller` (el modelo no importa nada de JavaFX) |
| Código documentado | Javadoc en todas las clases, atributos y métodos, con `@author` |
| Estructuras de datos | **Cola** (`ArrayDeque`) en `RandomShotStrategy`; **listas** (`ArrayList`) de barcos y del historial; **tabla** (`HashMap`) de barcos por tipo en `Board` y en `GameController`; **matrices** de casillas |
| Excepciones marcadas | `IOException` en `GameRepository`; `InvalidPlacementException` (propia) |
| Excepciones no marcadas | `IllegalArgumentException`, `IllegalStateException`; `InvalidShotException` (propia) |
| Excepciones propias | `model/exceptions/InvalidPlacementException` (marcada), `InvalidShotException` (no marcada) |
| Patrón creacional | **Factory**: `ShipFactory` crea todos los barcos |
| Patrón estructural | **Adapter**: `BoardListenerAdapter` implementa `BoardListener` con métodos vacíos |
| Patrón de comportamiento | **Observer**: `GameObserver` (lo usan `GameController` y `AutoSaveObserver`); además **Strategy** en `ShotStrategy` |
| Archivos serializables | `partida.ser`: la partida con los dos tableros (`Game`, `Board` y `Ship` son `Serializable`) |
| Archivos planos | `jugador.txt`: nickname, barcos hundidos por cada lado y estado |
| Figuras 2D por barco | `ShapeFactory`: un dibujo distinto por tipo, con `Polygon`, `Rectangle`, `Circle` y `Line`. Para los barcos verticales solo se intercambian x y y (métodos `rect`, `polygon`, `circle`, `line`) |
| Funcionalidad HU-1 a HU-6 | ver la sección "Cómo se juega" |
| GitHub (2 PR y 3 commits por estudiante) | **Lo hace el grupo**: ver la siguiente sección |

## Trabajo en GitHub

Cada integrante trabajó en su propia rama, con 3 commits y 2 Pull Requests:

| Integrante | Ramas | Parte del proyecto |
|---|---|---|
| Santiago Jurado | `feature/modelo-base`, `feature/logica-partida` | modelo: barcos, tablero, partida, IA y pruebas del modelo |
| Samuel Tutalcha | `feature/figuras-2d`, `feature/interfaces-fxml` | vista: figuras 2D, tablero gráfico, FXML y estilos |
| Yorman Correa | `feature/persistencia`, `feature/controladores` | guardado en archivos y controladores |

## Antes de la sustentación

En la sustentación el profesor pide un cambio en 30 minutos y hace preguntas sobre el código. Además, quita puntos si hay código generado con IA que no se entiende. **Cada integrante debe poder explicar** al menos esto:

- Cómo `Game.afterShot` decide si el turno se mantiene o pasa al otro jugador, y cuándo alguien gana.
- Cómo `Board.validatePlacement` evita que los barcos se salgan del tablero o se superpongan.
- Para qué sirven el Observer (`GameObserver`), el Adapter (`BoardListenerAdapter`) y el Factory (`ShipFactory`).
- La diferencia entre `InvalidPlacementException` (marcada) e `InvalidShotException` (no marcada).
- Qué se guarda en `partida.ser` y qué en `jugador.txt`, y por qué la lista de observadores de `Game` es `transient`.

Cambios típicos que pueden pedir, como práctica: cambiar el tamaño del tablero (`Board.SIZE`), agregar un tipo de barco (`ShipType`), cambiar los colores (`styles.css`, constantes de `BoardView` y `ShapeFactory`) o las figuras (`ShapeFactory`), mostrar un contador de disparos o cambiar la pausa de la máquina (`MACHINE_DELAY`).
