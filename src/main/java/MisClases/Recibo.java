package MisClases;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "RECIBO")
public class Recibo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_recibo")
    private Long idRecibo;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_pago", nullable = false, unique = true)
    private Pago pago;

    @Column(name = "numero", nullable = false, unique = true, length = 20)
    private String numero;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDateTime fechaEmision;

    protected Recibo() {
    }

    public Recibo(Pago pago, String numero) {
        this.pago = pago;
        this.numero = numero;
        this.fechaEmision = LocalDateTime.now();
    }

    public Long getIdRecibo() {
        return idRecibo;
    }

    public Pago getPago() {
        return pago;
    }

    public String getNumero() {
        return numero;
    }

    public LocalDateTime getFechaEmision() {
        return fechaEmision;
    }
}
