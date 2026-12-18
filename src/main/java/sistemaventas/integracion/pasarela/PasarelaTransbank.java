package sistemaventas.integracion.pasarela;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

// en el prototipo se simula el ambiente de integración de Transbank Webpay
@Component
public class PasarelaTransbank implements PasarelaPago {

    @Override
    public String medio() {
        return "TRANSBANK";
    }

    @Override
    public String nombreVisible() {
        return "Transbank Webpay";
    }

    @Override
    public RespuestaPasarela autorizar(Long idPedido, BigDecimal monto, boolean clienteConfirma) {
        if (!clienteConfirma) {
            return new RespuestaPasarela(false, null, "El pago fue rechazado o cancelado en Transbank.");
        }
        String codigo = "TBK" + String.format("%06d", idPedido * 7919 % 1000000);
        return new RespuestaPasarela(true, codigo, "Pago autorizado por Transbank.");
    }
}
