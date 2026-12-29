package es.uah.oleum.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TextoTest {

    @Test
    void quitaTildesEnesYMayusculas() {
        assertEquals("jaen", Texto.normalizar("Jaén"));
        assertEquals("manzanilla cacerena", Texto.normalizar("Manzanilla Cacereña"));
    }
}
