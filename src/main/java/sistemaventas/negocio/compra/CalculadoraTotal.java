package sistemaventas.negocio.compra;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

// cálculo del monto total del pedido: subtotal, impuesto y costo de envío (RF008, RNF010)
@Component
public class CalculadoraTotal {

    private final BigDecimal tasaImpuesto;
    private final BigDecimal costoEnvio;
    private final BigDecimal envioGratisDesde;

    public CalculadoraTotal(@Value("${egesven.impuesto}") BigDecimal tasaImpuesto,
                            @Value("${egesven.envio.costo}") BigDecimal costoEnvio,
                            @Value("${egesven.envio.gratis-desde}") BigDecimal envioGratisDesde) {
        this.tasaImpuesto = tasaImpuesto;
        this.costoEnvio = costoEnvio;
        this.envioGratisDesde = envioGratisDesde;
    }

    public ResumenCompra calcular(List<BigDecimal> subtotalesPorProducto) {
        if (subtotalesPorProducto == null || subtotalesPorProducto.isEmpty()) {
            return ResumenCompra.vacio();
        }
        BigDecimal subtotal = BigDecimal.ZERO;
        for (BigDecimal s : subtotalesPorProducto) {
            subtotal = subtotal.add(s);
        }
        BigDecimal impuesto = subtotal.multiply(tasaImpuesto).setScale(0, RoundingMode.HALF_UP);
        BigDecimal envio = subtotal.compareTo(envioGratisDesde) >= 0 ? BigDecimal.ZERO : costoEnvio;
        BigDecimal total = subtotal.add(impuesto).add(envio);
        return new ResumenCompra(subtotal.setScale(0, RoundingMode.HALF_UP), impuesto, envio, total.setScale(0, RoundingMode.HALF_UP));
    }
}
