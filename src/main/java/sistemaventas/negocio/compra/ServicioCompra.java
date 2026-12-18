package sistemaventas.negocio.compra;

import MisClases.Carrito;
import MisClases.DetallePedido;
import MisClases.HistorialEstado;
import MisClases.ItemCarrito;
import MisClases.Pedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sistemaventas.datos.repositorios.RepositorioPedidos;
import sistemaventas.negocio.ErrorNegocio;

// generación del pedido desde el carrito (RF007) con el total calculado (RF008)
@Service
public class ServicioCompra {

    private static final Logger LOG = LoggerFactory.getLogger(ServicioCompra.class);

    private final ServicioCarrito servicioCarrito;
    private final RepositorioPedidos pedidos;

    public ServicioCompra(ServicioCarrito servicioCarrito, RepositorioPedidos pedidos) {
        this.servicioCarrito = servicioCarrito;
        this.pedidos = pedidos;
    }

    @Transactional
    public Pedido generarPedido(Long idCliente, String direccionEnvio) {
        Carrito carrito = servicioCarrito.carritoDe(idCliente);
        if (carrito.estaVacio()) {
            throw new ErrorNegocio("Tu carrito está vacío. Agrega productos antes de comprar.");
        }
        if (direccionEnvio == null || direccionEnvio.isBlank()) {
            throw new ErrorNegocio("Indica la dirección donde quieres recibir tu pedido.");
        }
        for (ItemCarrito i : carrito.getItems()) {
            if (i.getCantidad() > i.getProducto().getStock()) {
                throw new ErrorNegocio("Ya no hay stock suficiente de " + i.getProducto().getNombre()
                        + ". Ajusta la cantidad en tu carrito.");
            }
        }
        ResumenCompra r = servicioCarrito.resumen(carrito);
        Pedido pedido = new Pedido(carrito.getCliente(), direccionEnvio.trim());
        pedido.asignarMontos(r.subtotal(), r.impuesto(), r.costoEnvio(), r.total());
        pedido = pedidos.save(pedido);
        for (ItemCarrito i : carrito.getItems()) {
            pedido.getDetalles().add(new DetallePedido(pedido, i.getProducto(), i.getCantidad()));
        }
        pedido.getHistorial().add(new HistorialEstado(pedido, Pedido.PENDIENTE, carrito.getCliente()));
        LOG.info("Pedido {} generado por {} con total {}", pedido.getIdPedido(), carrito.getCliente().getCorreo(), r.total());
        return pedido;
    }
}
