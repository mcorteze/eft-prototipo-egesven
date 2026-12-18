package sistemaventas.datos.repositorios;

import MisClases.Cliente;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioClientes extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByCorreoIgnoreCase(String correo);
}
