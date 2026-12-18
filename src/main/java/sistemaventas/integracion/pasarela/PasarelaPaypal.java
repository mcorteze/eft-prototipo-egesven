package sistemaventas.integracion.pasarela;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

// en el prototipo se simula el ambiente sandbox de PayPal
@Component
public class PasarelaPaypal implements PasarelaPago {

    @Override
    public String medio() {
        return "PAYPAL";
    }

    @Override
    public String nombreVisible() {
        return "PayPal";
    }

    @Override
    public RespuestaPasarela autorizar(Long idPedido, BigDecimal monto, boolean clienteConfirma) {
        if (!clienteConfirma) {
            return new RespuestaPasarela(false, null, "El pago fue rechazado o cancelado en PayPal.");
        }
        String codigo = "PP-" + Long.toString(idPedido * 104729, 36).toUpperCase();
        return new RespuestaPasarela(true, codigo, "Pago autorizado por PayPal.");
    }
}
