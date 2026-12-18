package sistemaventas.negocio;

// error esperado de una regla de negocio, con un mensaje que se puede mostrar al usuario (RNF004)
public class ErrorNegocio extends RuntimeException {

    public ErrorNegocio(String mensaje) {
        super(mensaje);
    }
}
