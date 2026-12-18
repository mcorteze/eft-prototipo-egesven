package sistemaventas.datos.repositorios;

import MisClases.Carrito;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RepositorioCarritos extends JpaRepository<Carrito, Long> {

    Optional<Carrito> findByClienteIdUsuario(Long idUsuario);

    @Modifying
    @Query(value = "delete from ITEM_CARRITO where id_producto = :idProducto", nativeQuery = true)
    void quitarProductoDeTodos(@Param("idProducto") Long idProducto);
}
