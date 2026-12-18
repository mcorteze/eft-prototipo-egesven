package sistemaventas.datos.repositorios;

import MisClases.Recibo;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioRecibos extends JpaRepository<Recibo, Long> {

    Optional<Recibo> findByPagoPedidoIdPedido(Long idPedido);
}
