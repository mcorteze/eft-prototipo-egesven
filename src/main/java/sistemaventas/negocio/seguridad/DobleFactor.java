package sistemaventas.negocio.seguridad;

import jakarta.servlet.http.HttpSession;
import java.security.SecureRandom;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

// segundo factor de identidad: código de 6 dígitos que vence en 1 minuto (RNF002)
@Component
public class DobleFactor {

    private static final Logger LOG = LoggerFactory.getLogger(DobleFactor.class);
    static final String PENDIENTE = "dobleFactor.autenticacion";
    private static final String CODIGO = "dobleFactor.codigo";
    private static final String VENCE = "dobleFactor.vence";
    private static final String INTENTOS = "dobleFactor.intentos";
    private static final int MAX_INTENTOS = 3;

    private final SecureRandom azar = new SecureRandom();
    private final long vigenciaSegundos;

    public DobleFactor(@Value("${egesven.doble-factor.vigencia-segundos}") long vigenciaSegundos) {
        this.vigenciaSegundos = vigenciaSegundos;
    }

    public void iniciar(HttpSession sesion, Authentication autenticacion) {
        sesion.setAttribute(PENDIENTE, autenticacion);
        nuevoCodigo(sesion);
    }

    public void nuevoCodigo(HttpSession sesion) {
        String codigo = String.format("%06d", azar.nextInt(1_000_000));
        sesion.setAttribute(CODIGO, codigo);
        sesion.setAttribute(VENCE, Instant.now().plusSeconds(vigenciaSegundos));
        sesion.setAttribute(INTENTOS, 0);
        Authentication a = pendiente(sesion);
        // en el prototipo el envío del código se simula en la pantalla de verificación
        LOG.info("Código de verificación enviado a {}", a == null ? "-" : a.getName());
    }

    public Authentication pendiente(HttpSession sesion) {
        return (Authentication) sesion.getAttribute(PENDIENTE);
    }

    public String codigoEnviado(HttpSession sesion) {
        return (String) sesion.getAttribute(CODIGO);
    }

    public long segundosRestantes(HttpSession sesion) {
        Instant vence = (Instant) sesion.getAttribute(VENCE);
        return vence == null ? 0 : Math.max(0, vence.getEpochSecond() - Instant.now().getEpochSecond());
    }

    // devuelve null si el código es correcto o el motivo del rechazo
    public String validar(HttpSession sesion, String ingresado) {
        if (pendiente(sesion) == null) {
            return "Tu sesión de verificación terminó. Vuelve a ingresar con tu correo y contraseña.";
        }
        if (segundosRestantes(sesion) == 0) {
            return "El código venció. Solicita uno nuevo.";
        }
        int intentos = (Integer) sesion.getAttribute(INTENTOS) + 1;
        sesion.setAttribute(INTENTOS, intentos);
        if (intentos > MAX_INTENTOS) {
            limpiar(sesion);
            LOG.warn("Demasiados intentos de segundo factor para {}", pendiente(sesion));
            return "Superaste los 3 intentos. Vuelve a ingresar con tu correo y contraseña.";
        }
        if (ingresado == null || !ingresado.trim().equals(codigoEnviado(sesion))) {
            LOG.warn("Código de verificación incorrecto ({} de {})", intentos, MAX_INTENTOS);
            return "El código no es correcto. Te quedan " + (MAX_INTENTOS - intentos) + " intentos.";
        }
        return null;
    }

    public void limpiar(HttpSession sesion) {
        sesion.removeAttribute(PENDIENTE);
        sesion.removeAttribute(CODIGO);
        sesion.removeAttribute(VENCE);
        sesion.removeAttribute(INTENTOS);
    }
}
