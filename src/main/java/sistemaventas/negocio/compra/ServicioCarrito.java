package sistemaventas.negocio.compra;

import MisClases.Carrito;
import MisClases.Cliente;
import MisClases.ItemCarrito;
import MisClases.Producto;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sistemaventas.datos.repositorios.RepositorioCarritos;
import sistemaventas.datos.repositorios.RepositorioClientes;
import sistemaventas.datos.repositorios.RepositorioProductos;
import sistemaventas.negocio.ErrorNegocio;

// carrito de compras del cliente (RF006)
@Service
public class ServicioCarrito {

    private final RepositorioCarritos carritos;
    private final RepositorioClientes clientes;
    private final RepositorioProductos productos;
    private final CalculadoraTotal calculadora;

    public ServicioCarrito(RepositorioCarritos carritos, RepositorioClientes clientes,
                           RepositorioProductos productos, CalculadoraTotal calculadora) {
        this.carritos = carritos;
        this.clientes = clientes;
        this.productos = productos;
        this.calculadora = calculadora;
    }

    @Transactional
    public Carrito carritoDe(Long idCliente) {
        return carritos.findByClienteIdUsuario(idCliente).orElseGet(() -> {
            Cliente c = clientes.findById(idCliente).orElseThrow();
            return carritos.save(new Carrito(c));
        });
    }

    @Transactional(readOnly = true)
    public int cantidadEnCarrito(Long idCliente) {
        return carritos.findByClienteIdUsuario(idCliente).map(Carrito::cantidadTotal).orElse(0);
    }

    @Transactional
    public void agregar(Long idCliente, Long idProducto, int cantidad) {
        if (cantidad < 1) {
            throw new ErrorNegocio("La cantidad debe ser al menos 1.");
        }
        Producto p = productos.findById(idProducto).orElseThrow(() -> new ErrorNegocio("El producto no existe."));
        Carrito carrito = carritoDe(idCliente);
        ItemCarrito item = carrito.buscarItem(idProducto);
        int nueva = (item == null ? 0 : item.getCantidad()) + cantidad;
        if (nueva > p.getStock()) {
            throw new ErrorNegocio("Solo quedan " + p.getStock() + " unidades de " + p.getNombre() + ".");
        }
        if (item == null) {
            carrito.getItems().add(new ItemCarrito(carrito, p, cantidad));
        } else {
            item.setCantidad(nueva);
        }
    }

    @Transactional
    public void cambiarCantidad(Long idCliente, Long idProducto, int cantidad) {
        Carrito carrito = carritoDe(idCliente);
        ItemCarrito item = carrito.buscarItem(idProducto);
        if (item == null) {
            return;
        }
        if (cantidad <= 0) {
            carrito.getItems().remove(item);
            return;
        }
        if (cantidad > item.getProducto().getStock()) {
            throw new ErrorNegocio("Solo quedan " + item.getProducto().getStock() + " unidades de "
                    + item.getProducto().getNombre() + ".");
        }
        item.setCantidad(cantidad);
    }

    @Transactional
    public void quitar(Long idCliente, Long idProducto) {
        Carrito carrito = carritoDe(idCliente);
        ItemCarrito item = carrito.buscarItem(idProducto);
        if (item != null) {
            carrito.getItems().remove(item);
        }
    }

    @Transactional
    public void vaciar(Long idCliente) {
        carritoDe(idCliente).getItems().clear();
    }

    public ResumenCompra resumen(Carrito carrito) {
        List<BigDecimal> subtotales = new ArrayList<>();
        for (ItemCarrito i : carrito.getItems()) {
            subtotales.add(i.subtotal());
        }
        return calculadora.calcular(subtotales);
    }
}
