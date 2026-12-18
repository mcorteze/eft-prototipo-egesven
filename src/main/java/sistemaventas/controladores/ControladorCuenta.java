package sistemaventas.controladores;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sistemaventas.datos.repositorios.RepositorioComunas;
import sistemaventas.negocio.ErrorNegocio;
import sistemaventas.negocio.seguridad.DobleFactor;
import sistemaventas.negocio.seguridad.FormularioRegistro;
import sistemaventas.negocio.seguridad.ServicioUsuarios;
import sistemaventas.negocio.seguridad.UsuarioSesion;

// registro (RF001) e inicio de sesión con segundo factor (RF002)
@Controller
public class ControladorCuenta {

    private final ServicioUsuarios servicioUsuarios;
    private final RepositorioComunas comunas;
    private final DobleFactor dobleFactor;
    private final SecurityContextRepository repositorio;

    public ControladorCuenta(ServicioUsuarios servicioUsuarios, RepositorioComunas comunas,
                             DobleFactor dobleFactor, SecurityContextRepository repositorio) {
        this.servicioUsuarios = servicioUsuarios;
        this.comunas = comunas;
        this.dobleFactor = dobleFactor;
        this.repositorio = repositorio;
    }

    @GetMapping("/registro")
    public String registro(Model modelo) {
        modelo.addAttribute("formulario", new FormularioRegistro());
        modelo.addAttribute("comunas", comunas.findAllByOrderByNombreAsc());
        return "cuenta/registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("formulario") FormularioRegistro formulario, BindingResult errores,
                            Model modelo, RedirectAttributes redir) {
        modelo.addAttribute("comunas", comunas.findAllByOrderByNombreAsc());
        if (errores.hasErrors()) {
            return "cuenta/registro";
        }
        try {
            servicioUsuarios.registrar(formulario);
        } catch (ErrorNegocio e) {
            if ("CORREO_REGISTRADO".equals(e.getMessage())) {
                modelo.addAttribute("correoRegistrado", true);
            } else {
                modelo.addAttribute("error", e.getMessage());
            }
            return "cuenta/registro";
        }
        redir.addFlashAttribute("exito", "Tu cuenta fue creada. Ya puedes ingresar con tu correo y contraseña.");
        redir.addFlashAttribute("correo", formulario.getCorreo());
        return "redirect:/ingresar";
    }

    @GetMapping("/ingresar")
    public String ingresar() {
        return "cuenta/ingresar";
    }

    @GetMapping("/verificar")
    public String verificar(HttpSession sesion, Model modelo) {
        Authentication a = dobleFactor.pendiente(sesion);
        if (a == null) {
            return "redirect:/ingresar";
        }
        modelo.addAttribute("correo", ocultar(a.getName()));
        modelo.addAttribute("codigoSimulado", dobleFactor.codigoEnviado(sesion));
        modelo.addAttribute("segundos", dobleFactor.segundosRestantes(sesion));
        return "cuenta/verificar";
    }

    @PostMapping("/verificar")
    public String validar(@RequestParam(required = false) String codigo, HttpServletRequest req,
                          HttpServletResponse res, RedirectAttributes redir) {
        HttpSession sesion = req.getSession();
        String problema = dobleFactor.validar(sesion, codigo);
        if (problema != null) {
            redir.addFlashAttribute("error", problema);
            return dobleFactor.pendiente(sesion) == null ? "redirect:/ingresar" : "redirect:/verificar";
        }
        Authentication a = dobleFactor.pendiente(sesion);
        dobleFactor.limpiar(sesion);
        req.changeSessionId();
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(a);
        SecurityContextHolder.setContext(contexto);
        repositorio.saveContext(contexto, req, res);
        UsuarioSesion u = (UsuarioSesion) a.getPrincipal();
        return u.esAdministrador() ? "redirect:/admin" : "redirect:/catalogo?bienvenida";
    }

    @PostMapping("/verificar/reenviar")
    public String reenviar(HttpSession sesion, RedirectAttributes redir) {
        if (dobleFactor.pendiente(sesion) == null) {
            return "redirect:/ingresar";
        }
        dobleFactor.nuevoCodigo(sesion);
        redir.addFlashAttribute("exito", "Te enviamos un código nuevo.");
        return "redirect:/verificar";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";
    }

    private String ocultar(String correo) {
        int arroba = correo.indexOf('@');
        return arroba <= 1 ? correo : correo.charAt(0) + "*****" + correo.substring(arroba);
    }
}
