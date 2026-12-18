package MisClases;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "PAGO")
public class Pago {

    public static final String APROBADO = "APROBADO";
    public static final String RECHAZADO = "RECHAZADO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago")
    private Long idPago;

    @OneToOne
    @JoinColumn(name = "id_pedido", nullable = false, unique = true)
    private Pedido pedido;

    @Column(name = "monto", nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @Column(name = "medio_pago", nullable = false, length = 15)
    private String medioPago;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "estado", nullable = false, length = 15)
    private String estado;

    protected Pago() {
    }

    public Pago(Pedido pedido, String medioPago, String estado) {
        this.pedido = pedido;
        this.monto = pedido.getTotal();
        this.medioPago = medioPago;
        this.estado = estado;
        this.fecha = LocalDateTime.now();
    }

    public Long getIdPago() {
        return idPago;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getMedioPago() {
        return medioPago;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getEstado() {
        return estado;
    }
}
