package sistemaventas.negocio.pagos;

import MisClases.Carrito;
import MisClases.DetallePedido;
import MisClases.HistorialEstado;
import MisClases.Pago;
import MisClases.Pedido;
import MisClases.Recibo;
import java.time.Year;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sistemaventas.datos.repositorios.RepositorioPagos;
import sistemaventas.datos.repositorios.RepositorioPedidos;
import sistemaventas.datos.repositorios.RepositorioRecibos;
import sistemaventas.integracion.pasarela.PasarelaPago;
import sistemaventas.integracion.pasarela.RespuestaPasarela;
import sistemaventas.negocio.ErrorNegocio;
import sistemaventas.negocio.compra.ServicioCarrito;

// pago con la pasarela elegida (RF009) y emisión del recibo (RF010)
@Service
public class ServicioPagos {

    private static final Logger LOG = LoggerFactory.getLogger(ServicioPagos.class);

    private final List<PasarelaPago> pasarelas;
    private final RepositorioPedidos pedidos;
    private final RepositorioPagos pagos;
    private final RepositorioRecibos recibos;
    private final ServicioCarrito servicioCarrito;

    public ServicioPagos(List<PasarelaPago> pasarelas, RepositorioPedidos pedidos, RepositorioPagos pagos,
                         RepositorioRecibos recibos, ServicioCarrito servicioCarrito) {
        this.pasarelas = pasarelas;
        this.pedidos = pedidos;
        this.pagos = pagos;
        this.recibos = recibos;
        this.servicioCarrito = servicioCarrito;
    }

    public PasarelaPago pasarela(String medio) {
        return pasarelas.stream().filter(p -> p.medio().equals(medio)).findFirst()
                .orElseThrow(() -> new ErrorNegocio("Selecciona un medio de pago válido: Transbank o PayPal."));
    }

    @Transactional
    public RespuestaPasarela pagar(Long idCliente, Long idPedido, String medio, boolean clienteConfirma) {
        Pedido pedido = pedidos.findById(idPedido).orElseThrow(() -> new ErrorNegocio("El pedido no existe."));
        if (!pedido.getCliente().getIdUsuario().equals(idCliente)) {
            throw new ErrorNegocio("El pedido no pertenece a tu cuenta.");
        }
        if (pagos.findByPedidoIdPedido(idPedido).isPresent()) {
            throw new ErrorNegocio("Este pedido ya tiene un pago registrado.");
        }
        PasarelaPago pasarela = pasarela(medio);
        RespuestaPasarela respuesta = pasarela.autorizar(idPedido, pedido.getTotal(), clienteConfirma);
        if (!respuesta.aprobada()) {
            pagos.save(new Pago(pedido, medio, Pago.RECHAZADO));
            pedido.setEstado(Pedido.CANCELADO);
            pedido.getHistorial().add(new HistorialEstado(pedido, Pedido.CANCELADO, pedido.getCliente()));
            LOG.warn("Pago rechazado: pedido {}, cliente {}, medio {}, causa: {}", idPedido,
                    pedido.getCliente().getCorreo(), medio, respuesta.mensaje());
            return respuesta;
        }
        // descuenta el stock, registra el pago, emite el recibo y vacía el carrito
        for (DetallePedido d : pedido.getDetalles()) {
            d.getProducto().descontarStock(d.getCantidad());
        }
        Pago pago = pagos.save(new Pago(pedido, medio, Pago.APROBADO));
        String numero = "EGV-" + Year.now().getValue() + "-" + String.format("%06d", pago.getIdPago());
        recibos.save(new Recibo(pago, numero));
        Carrito carrito = servicioCarrito.carritoDe(idCliente);
        carrito.getItems().clear();
        LOG.info("Pago aprobado: pedido {}, medio {}, autorización {}, recibo {}", idPedido, medio,
                respuesta.codigoAutorizacion(), numero);
        return respuesta;
    }

    @Transactional(readOnly = true)
    public Recibo recibo(Long idCliente, Long idPedido) {
        Recibo r = recibos.findByPagoPedidoIdPedido(idPedido)
                .orElseThrow(() -> new ErrorNegocio("Este pedido no tiene recibo porque la compra no se concretó."));
        if (!r.getPago().getPedido().getCliente().getIdUsuario().equals(idCliente)) {
            throw new ErrorNegocio("El recibo no pertenece a tu cuenta.");
        }
        r.getPago().getPedido().getDetalles().size();
        return r;
    }
}
