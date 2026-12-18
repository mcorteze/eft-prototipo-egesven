package sistemaventas.controladores;

import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.servlet.support.RequestContextUtils;
import sistemaventas.negocio.ErrorNegocio;

// mensajes claros para el usuario y registro de cada error en el log (RNF004, RNF009)
@ControllerAdvice
public class ManejadorErrores {

    private static final Logger LOG = LoggerFactory.getLogger(ManejadorErrores.class);

    @ExceptionHandler(ErrorNegocio.class)
    public String errorNegocio(ErrorNegocio e, HttpServletRequest req) {
        LOG.info("Regla de negocio en {}: {}", req.getRequestURI(), e.getMessage());
        RequestContextUtils.getOutputFlashMap(req).put("error", e.getMessage());
        String origen = req.getHeader("Referer");
        return "redirect:" + (origen == null ? "/" : origen);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public String noEncontrado(Model modelo) {
        modelo.addAttribute("titulo", "No encontramos esta página");
        modelo.addAttribute("detalle", "Revisa la dirección o vuelve al catálogo.");
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String errorInesperado(Exception e, HttpServletRequest req, Model modelo) {
        String referencia = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String usuario = req.getUserPrincipal() == null ? "anonimo" : req.getUserPrincipal().getName();
        LOG.error("Error {} | usuario {} | {} {} | causa: {}", referencia, usuario, req.getMethod(),
                req.getRequestURI(), e.toString(), e);
        modelo.addAttribute("titulo", "Tuvimos un problema al procesar tu solicitud");
        modelo.addAttribute("detalle", "Inténtalo de nuevo en unos minutos. Si el problema sigue, "
                + "comunícate con la tienda e indica el código " + referencia + ".");
        return "error";
    }
}
