package sistemaventas.controladores;

import MisClases.Pedido;
import MisClases.Producto;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sistemaventas.negocio.catalogo.ServicioCatalogo;
import sistemaventas.negocio.pedidos.ServicioPedidos;
import sistemaventas.negocio.seguridad.ServicioUsuarios;
import sistemaventas.negocio.seguridad.UsuarioSesion;

// gestión de productos (RF003) y administración de pedidos (RF011, RF012)
@Controller
@RequestMapping("/admin")
public class ControladorAdministracion {

    private final ServicioCatalogo catalogo;
    private final ServicioPedidos pedidos;
    private final ServicioUsuarios usuarios;

    public ControladorAdministracion(ServicioCatalogo catalogo, ServicioPedidos pedidos, ServicioUsuarios usuarios) {
        this.catalogo = catalogo;
        this.pedidos = pedidos;
        this.usuarios = usuarios;
    }

    @GetMapping
    public String panel(Model modelo) {
        modelo.addAttribute("productos", catalogo.todos().size());
        modelo.addAttribute("sinStock", catalogo.todos().stream().filter(p -> !p.isDisponible()).count());
        modelo.addAttribute("pendientes", pedidos.contarPorEstado(Pedido.PENDIENTE));
        modelo.addAttribute("procesados", pedidos.contarPorEstado(Pedido.PROCESADO));
        modelo.addAttribute("enviados", pedidos.contarPorEstado(Pedido.ENVIADO));
        modelo.addAttribute("entregados", pedidos.contarPorEstado(Pedido.ENTREGADO));
        return "admin/panel";
    }

    @GetMapping("/productos")
    public String productos(Model modelo) {
        modelo.addAttribute("productos", catalogo.todos());
        return "admin/productos";
    }

    @GetMapping("/productos/nuevo")
    public String nuevo(Model modelo) {
        modelo.addAttribute("producto", new Producto());
        modelo.addAttribute("categorias", catalogo.categorias());
        return "admin/producto-form";
    }

    @GetMapping("/productos/{id}")
    public String editar(@PathVariable Long id, Model modelo) {
        modelo.addAttribute("producto", catalogo.obtener(id));
        modelo.addAttribute("categorias", catalogo.categorias());
        return "admin/producto-form";
    }

    @PostMapping("/productos")
    public String guardar(@Valid @ModelAttribute("producto") Producto producto, BindingResult errores,
                          @RequestParam(required = false) Long idProducto, Model modelo, RedirectAttributes redir) {
        if (errores.hasErrors()) {
            modelo.addAttribute("categorias", catalogo.categorias());
            modelo.addAttribute("idProducto", idProducto);
            return "admin/producto-form";
        }
        Producto destino = idProducto == null ? producto : catalogo.obtener(idProducto);
        if (idProducto != null) {
            destino.setNombre(producto.getNombre());
            destino.setDescripcion(producto.getDescripcion());
            destino.setPrecio(producto.getPrecio());
            destino.setStock(producto.getStock());
            destino.setCategoria(producto.getCategoria());
        }
        catalogo.guardar(destino);
        redir.addFlashAttribute("exito", "Se guardó la ficha de «" + destino.getNombre() + "».");
        return "redirect:/admin/productos";
    }

    @PostMapping("/productos/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redir) {
        String nombre = catalogo.obtener(id).getNombre();
        catalogo.eliminar(id);
        redir.addFlashAttribute("exito", "Se eliminó «" + nombre + "» del catálogo.");
        return "redirect:/admin/productos";
    }

    @GetMapping("/pedidos")
    public String listaPedidos(@RequestParam(required = false) String estado, Model modelo) {
        modelo.addAttribute("pedidos", pedidos.todos(estado));
        modelo.addAttribute("estadoActual", estado);
        return "admin/pedidos";
    }

    @GetMapping("/pedidos/{id}")
    public String detallePedido(@PathVariable Long id, Model modelo) {
        modelo.addAttribute("pedido", pedidos.detalle(id));
        return "admin/pedido";
    }

    @PostMapping("/pedidos/{id}/estado")
    public String cambiarEstado(@AuthenticationPrincipal UsuarioSesion u, @PathVariable Long id,
                                @RequestParam String estado, RedirectAttributes redir) {
        pedidos.cambiarEstado(id, estado, usuarios.obtener(u.getIdUsuario()));
        redir.addFlashAttribute("exito", "El pedido N° " + id + " quedó " + estado.toLowerCase()
                + " y se notificó al cliente.");
        return "redirect:/admin/pedidos/" + id;
    }
}
