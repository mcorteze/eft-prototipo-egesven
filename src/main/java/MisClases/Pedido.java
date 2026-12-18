package MisClases;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "PEDIDO")
public class Pedido {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String PROCESADO = "PROCESADO";
    public static final String ENVIADO = "ENVIADO";
    public static final String ENTREGADO = "ENTREGADO";
    public static final String CANCELADO = "CANCELADO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido")
    private Long idPedido;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Cliente cliente;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "impuesto", nullable = false, precision = 12, scale = 2)
    private BigDecimal impuesto;

    @Column(name = "costo_envio", nullable = false, precision = 12, scale = 2)
    private BigDecimal costoEnvio;

    @Column(name = "total", nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Column(name = "direccion_envio", nullable = false, length = 150)
    private String direccionEnvio;

    @Column(name = "estado", nullable = false, length = 15)
    private String estado;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetallePedido> detalles = new ArrayList<>();

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL)
    @OrderBy("fecha ASC")
    private List<HistorialEstado> historial = new ArrayList<>();

    @OneToOne(mappedBy = "pedido")
    private Pago pago;

    protected Pedido() {
    }

    public Pedido(Cliente cliente, String direccionEnvio) {
        this.cliente = cliente;
        this.direccionEnvio = direccionEnvio;
        this.fecha = LocalDateTime.now();
        this.estado = PENDIENTE;
    }

    // estados a los que puede pasar el pedido desde su estado actual (RF012)
    public List<String> estadosSiguientes() {
        return switch (estado) {
            case PENDIENTE -> List.of(PROCESADO, CANCELADO);
            case PROCESADO -> List.of(ENVIADO, CANCELADO);
            case ENVIADO -> List.of(ENTREGADO);
            default -> List.of();
        };
    }

    public boolean estaPagado() {
        return pago != null && Pago.APROBADO.equals(pago.getEstado());
    }

    public void asignarMontos(BigDecimal subtotal, BigDecimal impuesto, BigDecimal costoEnvio, BigDecimal total) {
        this.subtotal = subtotal;
        this.impuesto = impuesto;
        this.costoEnvio = costoEnvio;
        this.total = total;
    }

    public Long getIdPedido() {
        return idPedido;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getImpuesto() {
        return impuesto;
    }

    public BigDecimal getCostoEnvio() {
        return costoEnvio;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getDireccionEnvio() {
        return direccionEnvio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public List<DetallePedido> getDetalles() {
        return detalles;
    }

    public List<HistorialEstado> getHistorial() {
        return historial;
    }

    public Pago getPago() {
        return pago;
    }
}
