package sistemaventas.datos.repositorios;

import MisClases.Pedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioPedidos extends JpaRepository<Pedido, Long> {

    List<Pedido> findByClienteIdUsuarioOrderByFechaDesc(Long idUsuario);

    List<Pedido> findAllByOrderByFechaDesc();

    List<Pedido> findByEstadoOrderByFechaDesc(String estado);

    long countByEstado(String estado);
}
