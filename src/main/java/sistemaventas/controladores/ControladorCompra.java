package sistemaventas.controladores;

import MisClases.Carrito;
import MisClases.Pedido;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sistemaventas.integracion.pasarela.RespuestaPasarela;
import sistemaventas.negocio.compra.ServicioCarrito;
import sistemaventas.negocio.compra.ServicioCompra;
import sistemaventas.negocio.pagos.ServicioPagos;
import sistemaventas.negocio.pedidos.ServicioPedidos;
import sistemaventas.negocio.seguridad.ServicioUsuarios;
import sistemaventas.negocio.seguridad.UsuarioSesion;

// pedido (RF007), dirección y medio de pago (RF009) y recibo (RF010)
@Controller
@RequestMapping("/cliente")
public class ControladorCompra {

    private final ServicioCarrito carrito;
    private final ServicioCompra compra;
    private final ServicioPagos pagos;
    private final ServicioPedidos pedidos;
    private final ServicioUsuarios usuarios;

    public ControladorCompra(ServicioCarrito carrito, ServicioCompra compra, ServicioPagos pagos,
                             ServicioPedidos pedidos, ServicioUsuarios usuarios) {
        this.carrito = carrito;
        this.compra = compra;
        this.pagos = pagos;
        this.pedidos = pedidos;
        this.usuarios = usuarios;
    }

    @GetMapping("/compra")
    public String resumen(@AuthenticationPrincipal UsuarioSesion u, Model modelo, RedirectAttributes redir) {
        Carrito c = carrito.carritoDe(u.getIdUsuario());
        if (c.estaVacio()) {
            redir.addFlashAttribute("error", "Tu carrito está vacío (total $0). Agrega productos para comprar.");
            return "redirect:/cliente/carrito";
        }
        var cliente = usuarios.obtener(u.getIdUsuario());
        modelo.addAttribute("carrito", c);
        modelo.addAttribute("resumen", carrito.resumen(c));
        modelo.addAttribute("direccion", cliente.getDireccion() + ", " + cliente.getComuna().getNombre());
        return "cliente/compra";
    }

    @PostMapping("/compra")
    public String confirmar(@AuthenticationPrincipal UsuarioSesion u, @RequestParam String direccionEnvio,
                            @RequestParam(required = false) String medioPago, RedirectAttributes redir) {
        if (medioPago == null) {
            redir.addFlashAttribute("error", "Selecciona un medio de pago: Transbank o PayPal.");
            return "redirect:/cliente/compra";
        }
        pagos.pasarela(medioPago);
        Pedido p = compra.generarPedido(u.getIdUsuario(), direccionEnvio);
        return "redirect:/cliente/pago/" + p.getIdPedido() + "?medio=" + medioPago;
    }

    @GetMapping("/pago/{idPedido}")
    public String pasarela(@AuthenticationPrincipal UsuarioSesion u, @PathVariable Long idPedido,
                           @RequestParam String medio, Model modelo) {
        modelo.addAttribute("pedido", pedidos.detalleDelCliente(u.getIdUsuario(), idPedido));
        modelo.addAttribute("pasarela", pagos.pasarela(medio));
        return "cliente/pasarela";
    }

    @PostMapping("/pago/{idPedido}")
    public String pagar(@AuthenticationPrincipal UsuarioSesion u, @PathVariable Long idPedido,
                        @RequestParam String medio, @RequestParam String accion, RedirectAttributes redir) {
        RespuestaPasarela r = pagos.pagar(u.getIdUsuario(), idPedido, medio, "autorizar".equals(accion));
        if (!r.aprobada()) {
            redir.addFlashAttribute("error", "Compra cancelada. " + r.mensaje()
                    + " Tus productos siguen en el carrito por si quieres intentarlo de nuevo.");
            return "redirect:/cliente/carrito";
        }
        redir.addFlashAttribute("exito", "¡Compra realizada! " + r.mensaje() + " Código de autorización: "
                + r.codigoAutorizacion() + ".");
        return "redirect:/cliente/recibo/" + idPedido;
    }

    @GetMapping("/recibo/{idPedido}")
    public String recibo(@AuthenticationPrincipal UsuarioSesion u, @PathVariable Long idPedido, Model modelo) {
        modelo.addAttribute("recibo", pagos.recibo(u.getIdUsuario(), idPedido));
        modelo.addAttribute("pedido", pedidos.detalleDelCliente(u.getIdUsuario(), idPedido));
        return "cliente/recibo";
    }
}
