package sistemaventas.negocio.seguridad;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class FormularioRegistro {

    @NotBlank(message = "Ingresa tu nombre completo")
    @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
    private String nombre;

    @NotBlank(message = "Ingresa tu RUT")
    @Pattern(regexp = "^\\d{7,8}-[\\dkK]$", message = "Escribe el RUT sin puntos y con guion, por ejemplo 12345678-5")
    private String rut;

    @NotBlank(message = "Ingresa tu correo electrónico")
    @Email(message = "El correo no tiene un formato válido")
    private String correo;

    @NotBlank(message = "Crea una contraseña")
    @Size(min = 8, max = 60, message = "La contraseña debe tener al menos 8 caracteres")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "La contraseña debe combinar letras y números")
    private String contrasena;

    @NotBlank(message = "Ingresa tu dirección")
    @Size(max = 150, message = "La dirección admite hasta 150 caracteres")
    private String direccion;

    @NotNull(message = "Selecciona tu comuna")
    private Integer idComuna;

    @NotBlank(message = "Ingresa tu teléfono de contacto")
    @Pattern(regexp = "^\\+?\\d{8,12}$", message = "Escribe el teléfono solo con números, por ejemplo +56912345678")
    private String telefono;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public Integer getIdComuna() {
        return idComuna;
    }

    public void setIdComuna(Integer idComuna) {
        this.idComuna = idComuna;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}
