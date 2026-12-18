package sistemaventas.negocio.pedidos;

import MisClases.Cliente;
import MisClases.HistorialEstado;
import MisClases.Notificacion;
import MisClases.Pedido;
import MisClases.Usuario;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sistemaventas.datos.repositorios.RepositorioNotificaciones;
import sistemaventas.datos.repositorios.RepositorioPedidos;
import sistemaventas.negocio.ErrorNegocio;

// administración de pedidos (RF011, RF012) y consulta con notificaciones (RF013)
@Service
public class ServicioPedidos {

    private static final Logger LOG = LoggerFactory.getLogger(ServicioPedidos.class);

    private final RepositorioPedidos pedidos;
    private final RepositorioNotificaciones notificaciones;

    public ServicioPedidos(RepositorioPedidos pedidos, RepositorioNotificaciones notificaciones) {
        this.pedidos = pedidos;
        this.notificaciones = notificaciones;
    }

    @Transactional(readOnly = true)
    public List<Pedido> todos(String estado) {
        List<Pedido> lista = (estado == null || estado.isBlank())
                ? pedidos.findAllByOrderByFechaDesc() : pedidos.findByEstadoOrderByFechaDesc(estado);
        lista.forEach(p -> p.getDetalles().size());
        return lista;
    }

    @Transactional(readOnly = true)
    public List<Pedido> delCliente(Long idCliente) {
        List<Pedido> lista = pedidos.findByClienteIdUsuarioOrderByFechaDesc(idCliente);
        lista.forEach(p -> p.getDetalles().size());
        return lista;
    }

    @Transactional(readOnly = true)
    public Pedido detalle(Long idPedido) {
        Pedido p = pedidos.findById(idPedido).orElseThrow(() -> new ErrorNegocio("El pedido no existe."));
        p.getDetalles().size();
        p.getHistorial().size();
        return p;
    }

    @Transactional(readOnly = true)
    public Pedido detalleDelCliente(Long idCliente, Long idPedido) {
        Pedido p = detalle(idPedido);
        if (!p.getCliente().getIdUsuario().equals(idCliente)) {
            throw new ErrorNegocio("El pedido no pertenece a tu cuenta.");
        }
        return p;
    }

    @Transactional
    public void cambiarEstado(Long idPedido, String nuevoEstado, Usuario responsable) {
        Pedido p = pedidos.findById(idPedido).orElseThrow(() -> new ErrorNegocio("El pedido no existe."));
        if (!p.estadosSiguientes().contains(nuevoEstado)) {
            throw new ErrorNegocio("Un pedido " + p.getEstado().toLowerCase() + " no puede pasar a "
                    + nuevoEstado.toLowerCase() + ".");
        }
        if (!p.estaPagado() && !Pedido.CANCELADO.equals(nuevoEstado)) {
            throw new ErrorNegocio("El pedido aún no tiene un pago aprobado.");
        }
        p.setEstado(nuevoEstado);
        p.getHistorial().add(new HistorialEstado(p, nuevoEstado, responsable));
        notificar(p.getCliente(), p);
        LOG.info("Pedido {} cambia a {} por {}", idPedido, nuevoEstado, responsable.getCorreo());
    }

    private void notificar(Cliente cliente, Pedido p) {
        String mensaje = switch (p.getEstado()) {
            case Pedido.PROCESADO -> "Tu pedido N° " + p.getIdPedido() + " fue procesado y se está preparando.";
            case Pedido.ENVIADO -> "Tu pedido N° " + p.getIdPedido() + " va en camino a " + p.getDireccionEnvio() + ".";
            case Pedido.ENTREGADO -> "Tu pedido N° " + p.getIdPedido() + " fue entregado. ¡Gracias por tu compra!";
            case Pedido.CANCELADO -> "Tu pedido N° " + p.getIdPedido() + " fue cancelado.";
            default -> "Tu pedido N° " + p.getIdPedido() + " cambió de estado a " + p.getEstado() + ".";
        };
        notificaciones.save(new Notificacion(cliente, p, mensaje));
        LOG.info("Notificación enviada a {}: {}", cliente.getCorreo(), mensaje);
    }

    @Transactional
    public List<Notificacion> notificacionesDe(Long idCliente) {
        List<Notificacion> lista = notificaciones.findByClienteIdUsuarioOrderByFechaDesc(idCliente);
        return lista;
    }

    @Transactional
    public void marcarLeidas(Long idCliente) {
        notificaciones.findByClienteIdUsuarioOrderByFechaDesc(idCliente).forEach(Notificacion::marcarLeida);
    }

    @Transactional(readOnly = true)
    public long noLeidas(Long idCliente) {
        return notificaciones.contarNoLeidas(idCliente);
    }

    @Transactional(readOnly = true)
    public long contarPorEstado(String estado) {
        return pedidos.countByEstado(estado);
    }
}
