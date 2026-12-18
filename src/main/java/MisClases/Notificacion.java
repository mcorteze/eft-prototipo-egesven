package MisClases;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// aviso al cliente por cada cambio de estado de su pedido (RF013)
@Entity
@Table(name = "NOTIFICACION")
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_notificacion")
    private Long idNotificacion;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_pedido", nullable = false)
    private Pedido pedido;

    @Column(name = "mensaje", nullable = false, length = 300)
    private String mensaje;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "leida", nullable = false, length = 1)
    private String leida;

    protected Notificacion() {
    }

    public Notificacion(Cliente cliente, Pedido pedido, String mensaje) {
        this.cliente = cliente;
        this.pedido = pedido;
        this.mensaje = mensaje;
        this.fecha = LocalDateTime.now();
        this.leida = "N";
    }

    public boolean isLeida() {
        return "S".equals(leida);
    }

    public void marcarLeida() {
        this.leida = "S";
    }

    public Long getIdNotificacion() {
        return idNotificacion;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public String getMensaje() {
        return mensaje;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
