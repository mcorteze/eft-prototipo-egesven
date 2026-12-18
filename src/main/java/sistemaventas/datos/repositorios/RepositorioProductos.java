package sistemaventas.datos.repositorios;

import MisClases.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RepositorioProductos extends JpaRepository<Producto, Long> {

    @Query("select p from Producto p where (:categoria is null or p.categoria.idCategoria = :categoria) "
            + "and (:texto is null or lower(p.nombre) like :texto or lower(p.descripcion) like :texto) "
            + "order by p.nombre")
    List<Producto> buscar(@Param("texto") String texto, @Param("categoria") Integer categoria);

    List<Producto> findAllByOrderByNombreAsc();
}
