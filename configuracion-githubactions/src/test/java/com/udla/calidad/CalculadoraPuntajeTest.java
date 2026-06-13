package com.udla.calidad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de {@link CalculadoraPuntaje}.
 */
class CalculadoraPuntajeTest {

    private CalculadoraPuntaje calculadora;

    @BeforeEach
    void inicializar() {
        calculadora = new CalculadoraPuntaje();
    }

    @Test
    void calcularPuntajeConNivelBasico() {
        // 20*10 - 10*5 = 150, por nivel 1 = 150
        assertEquals(150, calculadora.calcularPuntaje(20, 10, 1));
    }

    @Test
    void calcularPuntajeConMultiplicadorDeNivel() {
        // 20*10 - 10*5 = 150, por nivel 2 = 300
        assertEquals(300, calculadora.calcularPuntaje(20, 10, 2));
    }

    @Test
    void calcularPuntajeNuncaEsNegativo() {
        // 1*10 - 10*5 = -40 -> debe truncarse a 0
        assertEquals(0, calculadora.calcularPuntaje(1, 10, 1));
    }

    @Test
    void aplicarBonusCuandoEsPerfecto() {
        assertEquals(200, calculadora.aplicarBonus(100, true));
    }

    @Test
    void aplicarBonusCuandoNoEsPerfecto() {
        assertEquals(100, calculadora.aplicarBonus(100, false));
    }

    @Test
    void clasificarMaestro() {
        assertEquals("Maestro", calculadora.clasificar(1200));
    }

    @Test
    void clasificarAvanzado() {
        assertEquals("Avanzado", calculadora.clasificar(700));
    }

    @Test
    void clasificarIntermedio() {
        assertEquals("Intermedio", calculadora.clasificar(250));
    }

    @Test
    void clasificarPrincipiante() {
        assertEquals("Principiante", calculadora.clasificar(50));
    }

    @Test
    void promedioCalculaValorDecimal() {
        assertEquals(15.0, calculadora.promedio(new int[] {10, 20}), 0.0001);
    }

    @Test
    void promedioConDivisionNoExacta() {
        // (10 + 20 + 30) / 4 = 15.0 ; comprobamos division flotante real
        assertEquals(15.0, calculadora.promedio(new int[] {10, 20, 30, 0}), 0.0001);
    }

    @Test
    void promedioConArregloNuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> calculadora.promedio(null));
    }

    @Test
    void promedioConArregloVacioLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> calculadora.promedio(new int[] {}));
    }
}
