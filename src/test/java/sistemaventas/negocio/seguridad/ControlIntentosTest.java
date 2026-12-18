package sistemaventas.negocio.seguridad;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ControlIntentosTest {

    @Test
    void bloqueaAlQuintoIntentoFallido() {
        ControlIntentos control = new ControlIntentos();
        for (int i = 1; i < ControlIntentos.MAX_INTENTOS; i++) {
            control.registrarFallo("cliente@correo.cl");
            assertFalse(control.estaBloqueado("cliente@correo.cl"));
        }
        control.registrarFallo("Cliente@Correo.cl");
        assertTrue(control.estaBloqueado("cliente@correo.cl"));
    }

    @Test
    void unIngresoCorrectoReiniciaElConteo() {
        ControlIntentos control = new ControlIntentos();
        for (int i = 1; i < ControlIntentos.MAX_INTENTOS; i++) {
            control.registrarFallo("otro@correo.cl");
        }
        control.limpiar("otro@correo.cl");
        control.registrarFallo("otro@correo.cl");
        assertFalse(control.estaBloqueado("otro@correo.cl"));
    }
}
