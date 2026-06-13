package com.udla.calidad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de {@link TableroPuntuacion}.
 */
class TableroPuntuacionTest {

    private TableroPuntuacion tablero;

    @BeforeEach
    void inicializar() {
        tablero = new TableroPuntuacion();
    }

    @Test
    void totalPuntosSumaCorrecta() {
        final Jugador ana = new Jugador("Ana");
        ana.sumarPuntos(50);
        final Jugador luis = new Jugador("Luis");
        luis.sumarPuntos(30);
        tablero.agregarJugador(ana);
        tablero.agregarJugador(luis);
        assertEquals(80, tablero.totalPuntos());
    }

    @Test
    void agregarJugadorNuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> tablero.agregarJugador(null));
    }

    @Test
    void getLiderDevuelveElDeMayorPuntaje() {
        final Jugador ana = new Jugador("Ana");
        ana.sumarPuntos(50);
        final Jugador luis = new Jugador("Luis");
        luis.sumarPuntos(90);
        tablero.agregarJugador(ana);
        tablero.agregarJugador(luis);
        assertEquals("Luis", tablero.getLider().getNombre());
    }

    @Test
    void getLiderEnTableroVacioEsNulo() {
        assertNull(tablero.getLider());
    }

    @Test
    void ordenarPorPuntajeDescendente() {
        final Jugador ana = new Jugador("Ana");
        ana.sumarPuntos(50);
        final Jugador luis = new Jugador("Luis");
        luis.sumarPuntos(90);
        tablero.agregarJugador(ana);
        tablero.agregarJugador(luis);
        tablero.ordenarPorPuntaje();
        assertEquals("Luis", tablero.getJugadores().get(0).getNombre());
        assertEquals("Ana", tablero.getJugadores().get(1).getNombre());
    }

    @Test
    void generarReporteIncluyeTodosLosJugadores() {
        final Jugador ana = new Jugador("Ana");
        ana.sumarPuntos(50);
        tablero.agregarJugador(ana);
        final String reporte = tablero.generarReporte();
        assertEquals(true, reporte.contains("Ana: 50"));
    }

    @Test
    void getJugadoresDevuelveVistaInmodificable() {
        tablero.agregarJugador(new Jugador("Ana"));
        assertThrows(UnsupportedOperationException.class,
                () -> tablero.getJugadores().add(new Jugador("Intruso")));
    }
}
