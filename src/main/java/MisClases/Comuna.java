package MisClases;

import jakarta.persistence.*;

@Entity
@Table(name = "COMUNA")
public class Comuna {

    @Id
    @Column(name = "id_comuna")
    private Integer idComuna;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_region", nullable = false)
    private Region region;

    @Column(name = "nombre", nullable = false, length = 60)
    private String nombre;

    public Integer getIdComuna() {
        return idComuna;
    }

    public Region getRegion() {
        return region;
    }

    public String getNombre() {
        return nombre;
    }
}
