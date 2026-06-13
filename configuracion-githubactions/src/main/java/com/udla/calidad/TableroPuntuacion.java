package com.udla.calidad;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Tablero que administra a los jugadores de una partida y permite
 * consultar el ranking, el lider y los puntajes acumulados.
 */
public final class TableroPuntuacion {

    /** Lista interna de jugadores registrados en el tablero. */
    private final List<Jugador> jugadores = new ArrayList<>();

    /**
     * Registra un jugador en el tablero.
     *
     * @param jugador jugador a agregar; no puede ser nulo
     */
    public void agregarJugador(final Jugador jugador) {
        if (jugador == null) {
            throw new IllegalArgumentException("El jugador no puede ser nulo");
        }
        jugadores.add(jugador);
    }

    /**
     * Devuelve una vista inmodificable de los jugadores registrados.
     *
     * @return lista de jugadores que no puede ser modificada externamente
     */
    public List<Jugador> getJugadores() {
        return Collections.unmodifiableList(jugadores);
    }

    /**
     * Devuelve el jugador con mayor puntaje.
     *
     * @return el jugador lider, o {@code null} si el tablero esta vacio
     */
    public Jugador getLider() {
        return jugadores.stream()
                .max(Comparator.comparingInt(Jugador::getPuntaje))
                .orElse(null);
    }

    /**
     * Ordena a los jugadores de mayor a menor puntaje.
     */
    public void ordenarPorPuntaje() {
        jugadores.sort(Comparator.comparingInt(Jugador::getPuntaje).reversed());
    }

    /**
     * Genera un reporte de texto con el nombre y puntaje de cada jugador.
     *
     * @return reporte en formato de texto, una linea por jugador
     */
    public String generarReporte() {
        final StringBuilder reporte = new StringBuilder();
        for (final Jugador jugador : jugadores) {
            reporte.append(jugador.getNombre())
                    .append(": ")
                    .append(jugador.getPuntaje())
                    .append(System.lineSeparator());
        }
        return reporte.toString();
    }

    /**
     * Calcula la suma de los puntajes de todos los jugadores.
     *
     * @return total de puntos acumulados en el tablero
     */
    public int totalPuntos() {
        return jugadores.stream()
                .mapToInt(Jugador::getPuntaje)
                .sum();
    }
}
