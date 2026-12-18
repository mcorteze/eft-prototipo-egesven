package sistemaventas.transversal;

import MisClases.Administrador;
import MisClases.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sistemaventas.datos.repositorios.RepositorioComunas;
import sistemaventas.datos.repositorios.RepositorioUsuarios;

// crea las cuentas de demostración la primera vez que se ejecuta el prototipo
@Component
public class InicializadorDatos implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(InicializadorDatos.class);
    private static final String CORREO_ADMIN = "admin@egesven.cl";
    private static final String CORREO_CLIENTE = "juan.perez@correo.cl";

    private final RepositorioUsuarios usuarios;
    private final RepositorioComunas comunas;
    private final PasswordEncoder cifrador;

    public InicializadorDatos(RepositorioUsuarios usuarios, RepositorioComunas comunas, PasswordEncoder cifrador) {
        this.usuarios = usuarios;
        this.comunas = comunas;
        this.cifrador = cifrador;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarios.existsByCorreoIgnoreCase(CORREO_ADMIN)) {
            return;
        }
        Administrador admin = new Administrador();
        admin.setNombre("María González");
        admin.setRut("15555555-6");
        admin.setCorreo(CORREO_ADMIN);
        admin.setContrasenaCifrada(cifrador.encode("Admin2026"));
        admin.setDireccion("Av. Apoquindo 3000");
        admin.setTelefono("+56922223333");
        admin.setComuna(comunas.findById(13123).orElseThrow());
        usuarios.save(admin);

        Usuario juan = usuarios.findByCorreoIgnoreCase(CORREO_CLIENTE).orElse(null);
        if (juan != null) {
            juan.setContrasenaCifrada(cifrador.encode("Cliente2026"));
        }
        LOG.info("Cuentas de demostración creadas");
    }
}
