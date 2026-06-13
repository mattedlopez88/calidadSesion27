package com.udla.calidad;

/**
 * Calcula puntajes a partir de aciertos, errores y nivel de dificultad,
 * y clasifica a los jugadores segun su puntaje final.
 */
public final class CalculadoraPuntaje {

    /** Puntos otorgados por cada acierto. */
    private static final int PUNTOS_POR_ACIERTO = 10;

    /** Puntos descontados por cada error. */
    private static final int PUNTOS_POR_ERROR = 5;

    /** Bonificacion otorgada por una partida perfecta. */
    private static final int BONUS_PERFECTO = 100;

    /** Umbral de puntaje para la categoria "Maestro". */
    private static final int UMBRAL_MAESTRO = 1000;

    /** Umbral de puntaje para la categoria "Avanzado". */
    private static final int UMBRAL_AVANZADO = 500;

    /** Umbral de puntaje para la categoria "Intermedio". */
    private static final int UMBRAL_INTERMEDIO = 100;

    /**
     * Calcula el puntaje base ponderado por el nivel de dificultad.
     *
     * @param aciertos cantidad de respuestas correctas
     * @param errores  cantidad de respuestas incorrectas
     * @param nivel    multiplicador de dificultad (1 o mayor)
     * @return puntaje calculado; nunca es negativo
     */
    public int calcularPuntaje(final int aciertos, final int errores, final int nivel) {
        final int base = aciertos * PUNTOS_POR_ACIERTO - errores * PUNTOS_POR_ERROR;
        final int conNivel = base * nivel;
        return Math.max(conNivel, 0);
    }

    /**
     * Aplica una bonificacion al puntaje si la partida fue perfecta.
     *
     * @param puntaje  puntaje actual
     * @param perfecto indica si la partida fue perfecta
     * @return puntaje con la bonificacion aplicada cuando corresponde
     */
    public int aplicarBonus(final int puntaje, final boolean perfecto) {
        if (perfecto) {
            return puntaje + BONUS_PERFECTO;
        }
        return puntaje;
    }

    /**
     * Clasifica a un jugador segun su puntaje final.
     *
     * @param puntaje puntaje a clasificar
     * @return categoria del jugador
     */
    public String clasificar(final int puntaje) {
        if (puntaje >= UMBRAL_MAESTRO) {
            return "Maestro";
        } else if (puntaje >= UMBRAL_AVANZADO) {
            return "Avanzado";
        } else if (puntaje >= UMBRAL_INTERMEDIO) {
            return "Intermedio";
        } else {
            return "Principiante";
        }
    }

    /**
     * Calcula el promedio de un conjunto de puntajes.
     *
     * @param puntajes arreglo de puntajes; no puede ser nulo ni vacio
     * @return promedio de los puntajes como valor de punto flotante
     * @throws IllegalArgumentException si el arreglo es nulo o esta vacio
     */
    public double promedio(final int[] puntajes) {
        if (puntajes == null || puntajes.length == 0) {
            throw new IllegalArgumentException("Se requiere al menos un puntaje");
        }
        int suma = 0;
        for (final int puntaje : puntajes) {
            suma += puntaje;
        }
        return (double) suma / puntajes.length;
    }
}
