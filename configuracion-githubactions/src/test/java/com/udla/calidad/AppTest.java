package com.udla.calidad;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;

/**
 * Prueba de humo de {@link App} para asegurar que la demostracion se ejecuta
 * sin lanzar excepciones.
 */
class AppTest {

    @Test
    void mainEjecutaSinErrores() {
        assertDoesNotThrow(() -> App.main(new String[] {}));
    }
}
