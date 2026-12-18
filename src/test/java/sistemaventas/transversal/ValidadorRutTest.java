package sistemaventas.transversal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorRutTest {

    @Test
    void aceptaRutValidos() {
        assertTrue(ValidadorRut.esValido("15555555-6"));
        assertTrue(ValidadorRut.esValido("11111111-1"));
        assertTrue(ValidadorRut.esValido("10000013-K"));
    }

    @Test
    void rechazaRutInvalidos() {
        assertFalse(ValidadorRut.esValido("15555555-1"));
        assertFalse(ValidadorRut.esValido("15.555.555-6"));
        assertFalse(ValidadorRut.esValido(""));
    }
}
