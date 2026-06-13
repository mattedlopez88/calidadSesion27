package com.udla.calidad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de {@link Jugador}.
 */
class JugadorTest {

    @Test
    void nuevoJugadorIniciaEnCero() {
        final Jugador jugador = new Jugador("Ana");
        assertEquals("Ana", jugador.getNombre());
        assertEquals(0, jugador.getPuntaje());
    }

    @Test
    void sumarPuntosAcumula() {
        final Jugador jugador = new Jugador("Ana");
        jugador.sumarPuntos(30);
        jugador.sumarPuntos(20);
        assertEquals(50, jugador.getPuntaje());
    }

    @Test
    void sumarPuntosNegativosLanzaExcepcion() {
        final Jugador jugador = new Jugador("Ana");
        assertThrows(IllegalArgumentException.class, () -> jugador.sumarPuntos(-5));
    }

    @Test
    void crearJugadorConNombreNuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Jugador(null));
    }

    @Test
    void crearJugadorConNombreVacioLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Jugador("  "));
    }

    @Test
    void jugadoresConMismoNombreSonIguales() {
        final Jugador a = new Jugador("Ana");
        final Jugador b = new Jugador("Ana");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void jugadoresConDistintoNombreNoSonIguales() {
        assertNotEquals(new Jugador("Ana"), new Jugador("Luis"));
    }

    @Test
    void equalsCasosBorde() {
        final Jugador ana = new Jugador("Ana");
        assertTrue(ana.equals(ana));
        assertFalse(ana.equals(null));
        assertFalse(ana.equals("Ana"));
    }

    @Test
    void toStringIncluyeNombreYPuntaje() {
        final Jugador jugador = new Jugador("Ana");
        jugador.sumarPuntos(40);
        assertEquals("Ana: 40", jugador.toString());
    }
}
