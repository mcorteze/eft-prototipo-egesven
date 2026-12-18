package sistemaventas.negocio.seguridad;

import MisClases.Cliente;
import MisClases.Comuna;
import MisClases.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sistemaventas.datos.repositorios.RepositorioComunas;
import sistemaventas.datos.repositorios.RepositorioUsuarios;
import sistemaventas.negocio.ErrorNegocio;
import sistemaventas.transversal.ValidadorRut;

// registro de clientes (RF001) y carga del usuario para el inicio de sesión (RF002)
@Service
public class ServicioUsuarios implements UserDetailsService {

    private static final Logger LOG = LoggerFactory.getLogger(ServicioUsuarios.class);

    private final RepositorioUsuarios usuarios;
    private final RepositorioComunas comunas;
    private final PasswordEncoder cifrador;

    public ServicioUsuarios(RepositorioUsuarios usuarios, RepositorioComunas comunas, PasswordEncoder cifrador) {
        this.usuarios = usuarios;
        this.comunas = comunas;
        this.cifrador = cifrador;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario u = usuarios.findByCorreoIgnoreCase(correo.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no registrado"));
        return new UsuarioSesion(u);
    }

    public boolean existeCorreo(String correo) {
        return correo != null && usuarios.existsByCorreoIgnoreCase(correo.trim());
    }

    @Transactional
    public Cliente registrar(FormularioRegistro f) {
        if (existeCorreo(f.getCorreo())) {
            throw new ErrorNegocio("CORREO_REGISTRADO");
        }
        String rut = f.getRut().trim().toUpperCase();
        if (!ValidadorRut.esValido(rut)) {
            throw new ErrorNegocio("El RUT ingresado no es válido. Revisa el dígito verificador.");
        }
        if (usuarios.existsByRut(rut)) {
            throw new ErrorNegocio("Ya existe una cuenta con ese RUT.");
        }
        Comuna comuna = comunas.findById(f.getIdComuna())
                .orElseThrow(() -> new ErrorNegocio("Selecciona una comuna de la lista."));
        Cliente c = new Cliente();
        c.setNombre(f.getNombre().trim());
        c.setRut(rut);
        c.setCorreo(f.getCorreo().trim().toLowerCase());
        c.setContrasenaCifrada(cifrador.encode(f.getContrasena()));
        c.setDireccion(f.getDireccion().trim());
        c.setTelefono(f.getTelefono().trim());
        c.setComuna(comuna);
        c = usuarios.save(c);
        LOG.info("Cliente registrado: {}", c.getCorreo());
        return c;
    }

    @Transactional(readOnly = true)
    public Usuario obtener(Long id) {
        return usuarios.findById(id).orElseThrow();
    }
}
