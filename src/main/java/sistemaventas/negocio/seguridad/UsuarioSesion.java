package sistemaventas.negocio.seguridad;

import MisClases.Usuario;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

// datos del usuario que inició sesión
public class UsuarioSesion implements UserDetails {

    private final Long idUsuario;
    private final String nombre;
    private final String correo;
    private final String contrasena;
    private final String perfil;

    public UsuarioSesion(Usuario u) {
        this.idUsuario = u.getIdUsuario();
        this.nombre = u.getNombre();
        this.correo = u.getCorreo();
        this.contrasena = u.getContrasenaCifrada();
        this.perfil = u.getPerfil();
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPrimerNombre() {
        return nombre.split(" ")[0];
    }

    public String getPerfil() {
        return perfil;
    }

    public boolean esAdministrador() {
        return "ADMINISTRADOR".equals(perfil);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + perfil));
    }

    @Override
    public String getPassword() {
        return contrasena;
    }

    @Override
    public String getUsername() {
        return correo;
    }
}
