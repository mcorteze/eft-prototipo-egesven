package sistemaventas.negocio.seguridad;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

// bloqueo temporal de la cuenta tras varios intentos fallidos de contraseña (mejora producto del ATAM)
@Component
public class ControlIntentos {

    private static final Logger LOG = LoggerFactory.getLogger(ControlIntentos.class);
    static final int MAX_INTENTOS = 5;
    static final long MINUTOS_BLOQUEO = 15;

    private record Estado(int fallidos, Instant bloqueadoHasta) {
    }

    private final Map<String, Estado> estados = new ConcurrentHashMap<>();

    public boolean estaBloqueado(String correo) {
        Estado e = estados.get(clave(correo));
        return e != null && e.bloqueadoHasta() != null && Instant.now().isBefore(e.bloqueadoHasta());
    }

    public void registrarFallo(String correo) {
        estados.compute(clave(correo), (k, e) -> {
            int fallidos = (e == null || (e.bloqueadoHasta() != null && Instant.now().isAfter(e.bloqueadoHasta())))
                    ? 1 : e.fallidos() + 1;
            if (fallidos >= MAX_INTENTOS) {
                LOG.warn("Cuenta {} bloqueada por {} minutos tras {} intentos fallidos", k, MINUTOS_BLOQUEO, fallidos);
                return new Estado(fallidos, Instant.now().plusSeconds(MINUTOS_BLOQUEO * 60));
            }
            return new Estado(fallidos, null);
        });
    }

    public void limpiar(String correo) {
        estados.remove(clave(correo));
    }

    private String clave(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase();
    }
}
