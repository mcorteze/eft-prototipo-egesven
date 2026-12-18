package sistemaventas.controladores;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import sistemaventas.negocio.compra.ServicioCarrito;
import sistemaventas.negocio.pedidos.ServicioPedidos;
import sistemaventas.negocio.seguridad.UsuarioSesion;

// datos que usan todas las pantallas: usuario, ícono del carrito y avisos sin leer
@ControllerAdvice(basePackages = "sistemaventas.controladores")
public class DatosComunes {

    private final ServicioCarrito carrito;
    private final ServicioPedidos pedidos;

    public DatosComunes(ServicioCarrito carrito, ServicioPedidos pedidos) {
        this.carrito = carrito;
        this.pedidos = pedidos;
    }

    @ModelAttribute
    public void agregar(Model modelo) {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a != null && a.getPrincipal() instanceof UsuarioSesion u) {
            modelo.addAttribute("usuario", u);
            if (!u.esAdministrador()) {
                modelo.addAttribute("cantidadCarrito", carrito.cantidadEnCarrito(u.getIdUsuario()));
                modelo.addAttribute("avisosSinLeer", pedidos.noLeidas(u.getIdUsuario()));
            }
        }
    }
}
