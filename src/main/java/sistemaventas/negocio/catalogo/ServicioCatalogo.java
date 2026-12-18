package sistemaventas.negocio.catalogo;

import MisClases.Categoria;
import MisClases.Producto;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sistemaventas.datos.repositorios.RepositorioCarritos;
import sistemaventas.datos.repositorios.RepositorioCategorias;
import sistemaventas.datos.repositorios.RepositorioProductos;
import sistemaventas.negocio.ErrorNegocio;

@Service
public class ServicioCatalogo {

    private final RepositorioProductos productos;
    private final RepositorioCategorias categorias;
    private final RepositorioCarritos carritos;

    public ServicioCatalogo(RepositorioProductos productos, RepositorioCategorias categorias, RepositorioCarritos carritos) {
        this.productos = productos;
        this.categorias = categorias;
        this.carritos = carritos;
    }

    // listado y búsqueda por nombre o categoría (RF004, RF005)
    public List<Producto> buscar(String texto, Integer idCategoria) {
        String filtro = (texto == null || texto.isBlank()) ? null : "%" + texto.trim().toLowerCase() + "%";
        return productos.buscar(filtro, idCategoria);
    }

    public List<Categoria> categorias() {
        return categorias.findAllByOrderByNombreAsc();
    }

    public List<Producto> todos() {
        return productos.findAllByOrderByNombreAsc();
    }

    public Producto obtener(Long id) {
        return productos.findById(id).orElseThrow(() -> new ErrorNegocio("El producto solicitado no existe."));
    }

    // creación y edición de la ficha de producto (RF003)
    @Transactional
    public Producto guardar(Producto producto) {
        return productos.save(producto);
    }

    @Transactional
    public void eliminar(Long id) {
        Producto p = obtener(id);
        try {
            carritos.quitarProductoDeTodos(id);
            productos.delete(p);
            productos.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ErrorNegocio("No se puede eliminar «" + p.getNombre()
                    + "» porque forma parte de pedidos ya realizados. Si ya no se vende, deja su stock en 0.");
        }
    }
}
