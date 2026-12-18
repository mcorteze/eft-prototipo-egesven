package MisClases;

import jakarta.persistence.*;

@Entity
@Table(name = "REGION")
public class Region {

    @Id
    @Column(name = "id_region")
    private Integer idRegion;

    @Column(name = "nombre", nullable = false, length = 60)
    private String nombre;

    public Integer getIdRegion() {
        return idRegion;
    }

    public String getNombre() {
        return nombre;
    }
}
