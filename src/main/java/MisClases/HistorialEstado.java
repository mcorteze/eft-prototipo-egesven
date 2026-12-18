package MisClases;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// registra cada cambio de estado del pedido con su fecha (RF012)
@Entity
@Table(name = "HISTORIAL_ESTADO_PEDIDO")
public class HistorialEstado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial")
    private Long idHistorial;

    @ManyToOne
    @JoinColumn(name = "id_pedido", nullable = false)
    private Pedido pedido;

    @Column(name = "estado", nullable = false, length = 15)
    private String estado;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_responsable")
    private Usuario responsable;

    protected HistorialEstado() {
    }

    public HistorialEstado(Pedido pedido, String estado, Usuario responsable) {
        this.pedido = pedido;
        this.estado = estado;
        this.responsable = responsable;
        this.fecha = LocalDateTime.now();
    }

    public Long getIdHistorial() {
        return idHistorial;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public String getEstado() {
        return estado;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public Usuario getResponsable() {
        return responsable;
    }
}
