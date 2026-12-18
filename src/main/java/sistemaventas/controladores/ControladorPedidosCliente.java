package sistemaventas.controladores;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import sistemaventas.negocio.pedidos.ServicioPedidos;
import sistemaventas.negocio.seguridad.UsuarioSesion;

// consulta del estado de los pedidos y notificaciones del cliente (RF013)
@Controller
@RequestMapping("/cliente")
public class ControladorPedidosCliente {

    private final ServicioPedidos pedidos;

    public ControladorPedidosCliente(ServicioPedidos pedidos) {
        this.pedidos = pedidos;
    }

    @GetMapping("/pedidos")
    public String lista(@AuthenticationPrincipal UsuarioSesion u, Model modelo) {
        modelo.addAttribute("pedidos", pedidos.delCliente(u.getIdUsuario()));
        return "cliente/pedidos";
    }

    @GetMapping("/pedidos/{id}")
    public String detalle(@AuthenticationPrincipal UsuarioSesion u, @PathVariable Long id, Model modelo) {
        modelo.addAttribute("pedido", pedidos.detalleDelCliente(u.getIdUsuario(), id));
        return "cliente/pedido";
    }

    @GetMapping("/notificaciones")
    public String notificaciones(@AuthenticationPrincipal UsuarioSesion u, Model modelo) {
        modelo.addAttribute("notificaciones", pedidos.notificacionesDe(u.getIdUsuario()));
        pedidos.marcarLeidas(u.getIdUsuario());
        modelo.addAttribute("avisosSinLeer", 0L);
        return "cliente/notificaciones";
    }
}
