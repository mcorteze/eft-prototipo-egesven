package sistemaventas.negocio.seguridad;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

// autenticación con contraseña cifrada, segundo factor y acceso por perfil (RNF001, RNF002)
@Configuration
public class ConfiguracionSeguridad {

    private static final Logger LOG = LoggerFactory.getLogger(ConfiguracionSeguridad.class);

    @Bean
    public PasswordEncoder cifrador() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityContextRepository repositorioContexto() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http, SecurityContextRepository repositorio,
                                       DobleFactor dobleFactor, ServicioUsuarios servicioUsuarios,
                                       ControlIntentos intentos) throws Exception {
        http
            .securityContext(c -> c.securityContextRepository(repositorio))
            .authorizeHttpRequests(a -> a
                .requestMatchers("/", "/catalogo", "/producto/**", "/registro", "/ingresar", "/verificar/**",
                        "/webjars/**", "/css/**", "/img/**", "/error", "/acceso-denegado").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/cliente/**").hasRole("CLIENTE")
                .anyRequest().authenticated())
            .formLogin(f -> f
                .loginPage("/ingresar")
                .usernameParameter("correo")
                .passwordParameter("contrasena")
                .successHandler((req, res, autenticacion) -> {
                    // la contraseña es correcta: falta el segundo factor
                    SecurityContextHolder.clearContext();
                    repositorio.saveContext(SecurityContextHolder.createEmptyContext(), req, res);
                    if (intentos.estaBloqueado(autenticacion.getName())) {
                        res.sendRedirect("/ingresar?bloqueado");
                        return;
                    }
                    intentos.limpiar(autenticacion.getName());
                    dobleFactor.iniciar(req.getSession(), autenticacion);
                    res.sendRedirect("/verificar");
                })
                .failureHandler((req, res, error) -> {
                    String correo = req.getParameter("correo");
                    if (!servicioUsuarios.existeCorreo(correo)) {
                        res.sendRedirect("/ingresar?noRegistrado");
                    } else {
                        LOG.warn("Contraseña incorrecta para {}", correo);
                        intentos.registrarFallo(correo);
                        res.sendRedirect(intentos.estaBloqueado(correo) ? "/ingresar?bloqueado" : "/ingresar?error");
                    }
                }))
            .logout(l -> l.logoutUrl("/salir").logoutSuccessUrl("/?salida"))
            .exceptionHandling(e -> e.accessDeniedHandler((req, res, error) -> {
                registrarIntento(req);
                res.sendRedirect("/acceso-denegado");
            }));
        return http.build();
    }

    private void registrarIntento(HttpServletRequest req) {
        String usuario = req.getUserPrincipal() == null ? "anonimo" : req.getUserPrincipal().getName();
        MDC.put("usuario", usuario);
        LOG.warn("Acceso denegado: {} intentó entrar a {}", usuario, req.getRequestURI());
    }
}
