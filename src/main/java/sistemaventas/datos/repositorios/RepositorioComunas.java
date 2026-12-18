package sistemaventas.datos.repositorios;

import MisClases.Comuna;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioComunas extends JpaRepository<Comuna, Integer> {

    List<Comuna> findAllByOrderByNombreAsc();
}
