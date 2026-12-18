package sistemaventas.datos.repositorios;

import MisClases.Categoria;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioCategorias extends JpaRepository<Categoria, Integer> {

    List<Categoria> findAllByOrderByNombreAsc();
}
