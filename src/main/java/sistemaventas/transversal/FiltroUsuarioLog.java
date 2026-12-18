package sistemaventas.transversal;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.security.SecurityProperties;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

// agrega el usuario de la petición a cada línea del log (RNF009)
@Component
@Order(SecurityProperties.DEFAULT_FILTER_ORDER + 1)
public class FiltroUsuarioLog extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain cadena)
            throws ServletException, IOException {
        try {
            if (req.getUserPrincipal() != null) {
                MDC.put("usuario", req.getUserPrincipal().getName());
            }
            cadena.doFilter(req, res);
        } finally {
            MDC.remove("usuario");
        }
    }
}
