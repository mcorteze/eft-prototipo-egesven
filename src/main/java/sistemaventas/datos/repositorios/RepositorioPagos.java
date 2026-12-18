package sistemaventas.datos.repositorios;

import MisClases.Pago;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioPagos extends JpaRepository<Pago, Long> {

    Optional<Pago> findByPedidoIdPedido(Long idPedido);
}
