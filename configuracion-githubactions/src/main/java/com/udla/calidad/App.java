package com.udla.calidad;

/**
 * Punto de entrada de demostracion del sistema de puntuacion de juego.
 *
 * <p>Crea un tablero con dos jugadores, calcula sus puntajes y muestra el
 * reporte resultante junto con el jugador lider.</p>
 */
public final class App {

    /** Puntaje de demostracion del primer jugador. */
    private static final int PUNTAJE_ANA = 120;

    /** Puntaje de demostracion del segundo jugador. */
    private static final int PUNTAJE_LUIS = 80;

    private App() {
        // Clase utilitaria: no debe instanciarse.
    }

    /**
     * Ejecuta la demostracion del sistema de puntuacion.
     *
     * @param args argumentos de linea de comandos (no utilizados)
     */
    public static void main(final String[] args) {
        final TableroPuntuacion tablero = new TableroPuntuacion();
        final Jugador ana = new Jugador("Ana");
        final Jugador luis = new Jugador("Luis");
        ana.sumarPuntos(PUNTAJE_ANA);
        luis.sumarPuntos(PUNTAJE_LUIS);
        tablero.agregarJugador(ana);
        tablero.agregarJugador(luis);
        tablero.ordenarPorPuntaje();
        System.out.print(tablero.generarReporte());
        final Jugador lider = tablero.getLider();
        if (lider != null) {
            System.out.println("Lider: " + lider.getNombre());
        }
    }
}
