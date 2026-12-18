package sistemaventas.controladores;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import sistemaventas.negocio.catalogo.ServicioCatalogo;

// listado (RF004) y búsqueda de productos (RF005)
@Controller
public class ControladorCatalogo {

    private final ServicioCatalogo catalogo;

    public ControladorCatalogo(ServicioCatalogo catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/catalogo";
    }

    @GetMapping("/catalogo")
    public String catalogo(@RequestParam(required = false) String q,
                           @RequestParam(required = false) Integer categoria, Model modelo) {
        modelo.addAttribute("productos", catalogo.buscar(q, categoria));
        modelo.addAttribute("categorias", catalogo.categorias());
        modelo.addAttribute("q", q);
        modelo.addAttribute("categoriaActual", categoria);
        return "catalogo";
    }

    @GetMapping("/producto/{id}")
    public String producto(@PathVariable Long id, Model modelo) {
        modelo.addAttribute("producto", catalogo.obtener(id));
        return "producto";
    }
}
