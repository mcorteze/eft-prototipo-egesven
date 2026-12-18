package sistemaventas.controladores;

import MisClases.Carrito;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sistemaventas.negocio.catalogo.ServicioCatalogo;
import sistemaventas.negocio.compra.ServicioCarrito;
import sistemaventas.negocio.seguridad.UsuarioSesion;

// carrito de compras (RF006) con el total calculado (RF008)
@Controller
@RequestMapping("/cliente/carrito")
public class ControladorCarrito {

    private final ServicioCarrito servicio;
    private final ServicioCatalogo catalogo;

    public ControladorCarrito(ServicioCarrito servicio, ServicioCatalogo catalogo) {
        this.servicio = servicio;
        this.catalogo = catalogo;
    }

    @GetMapping
    public String ver(@AuthenticationPrincipal UsuarioSesion u, Model modelo) {
        Carrito carrito = servicio.carritoDe(u.getIdUsuario());
        modelo.addAttribute("carrito", carrito);
        modelo.addAttribute("resumen", servicio.resumen(carrito));
        return "cliente/carrito";
    }

    @PostMapping("/agregar")
    public String agregar(@AuthenticationPrincipal UsuarioSesion u, @RequestParam Long idProducto,
                          @RequestParam(defaultValue = "1") int cantidad,
                          @RequestHeader(value = "Referer", required = false) String origen, RedirectAttributes redir) {
        servicio.agregar(u.getIdUsuario(), idProducto, cantidad);
        redir.addFlashAttribute("exito", catalogo.obtener(idProducto).getNombre() + " se agregó a tu carrito.");
        return "redirect:" + (origen == null ? "/catalogo" : origen);
    }

    @PostMapping("/cantidad")
    public String cantidad(@AuthenticationPrincipal UsuarioSesion u, @RequestParam Long idProducto,
                           @RequestParam int cantidad) {
        servicio.cambiarCantidad(u.getIdUsuario(), idProducto, cantidad);
        return "redirect:/cliente/carrito";
    }

    @PostMapping("/quitar")
    public String quitar(@AuthenticationPrincipal UsuarioSesion u, @RequestParam Long idProducto) {
        servicio.quitar(u.getIdUsuario(), idProducto);
        return "redirect:/cliente/carrito";
    }

    @PostMapping("/vaciar")
    public String vaciar(@AuthenticationPrincipal UsuarioSesion u, RedirectAttributes redir) {
        servicio.vaciar(u.getIdUsuario());
        redir.addFlashAttribute("exito", "Vaciaste tu carrito.");
        return "redirect:/cliente/carrito";
    }
}
