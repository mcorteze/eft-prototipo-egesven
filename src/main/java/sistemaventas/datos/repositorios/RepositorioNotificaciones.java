package sistemaventas.datos.repositorios;

import MisClases.Notificacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RepositorioNotificaciones extends JpaRepository<Notificacion, Long> {

    List<Notificacion> findByClienteIdUsuarioOrderByFechaDesc(Long idUsuario);

    @Query("select count(n) from Notificacion n where n.cliente.idUsuario = :id and n.leida = 'N'")
    long contarNoLeidas(@Param("id") Long idUsuario);
}
