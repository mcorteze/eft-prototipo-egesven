package sistemaventas.controladores;

import MisClases.Categoria;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import sistemaventas.datos.repositorios.RepositorioCategorias;

// convierte el id elegido en el formulario de producto en su categoría
@Component
public class ConvertidorCategoria implements Converter<String, Categoria> {

    private final RepositorioCategorias categorias;

    public ConvertidorCategoria(RepositorioCategorias categorias) {
        this.categorias = categorias;
    }

    @Override
    public Categoria convert(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        return categorias.findById(Integer.valueOf(id)).orElse(null);
    }
}
