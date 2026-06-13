package com.udla.calidad;

import java.util.Objects;

/**
 * Representa a un jugador dentro del sistema de puntuacion de un juego.
 *
 * <p>Cada jugador tiene un nombre identificador y un puntaje acumulado que
 * solo puede incrementarse mediante {@link #sumarPuntos(int)}.</p>
 */
public final class Jugador {

    /** Nombre identificador del jugador. */
    private final String nombre;

    /** Puntaje acumulado del jugador. */
    private int puntaje;

    /**
     * Crea un nuevo jugador con puntaje inicial en cero.
     *
     * @param nombre nombre identificador del jugador; no puede ser nulo ni vacio
     */
    public Jugador(final String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo ni vacio");
        }
        this.nombre = nombre;
        this.puntaje = 0;
    }

    /**
     * Devuelve el nombre del jugador.
     *
     * @return nombre del jugador
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve el puntaje acumulado del jugador.
     *
     * @return puntaje actual
     */
    public int getPuntaje() {
        return puntaje;
    }

    /**
     * Suma puntos al puntaje acumulado del jugador.
     *
     * @param puntos cantidad de puntos a sumar; debe ser mayor o igual a cero
     * @throws IllegalArgumentException si {@code puntos} es negativo
     */
    public void sumarPuntos(final int puntos) {
        if (puntos < 0) {
            throw new IllegalArgumentException("Los puntos no pueden ser negativos");
        }
        this.puntaje += puntos;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final Jugador otro = (Jugador) o;
        return Objects.equals(nombre, otro.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre);
    }

    @Override
    public String toString() {
        return nombre + ": " + puntaje;
    }
}
