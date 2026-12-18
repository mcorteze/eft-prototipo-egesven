package sistemaventas.negocio.compra;

import java.math.BigDecimal;

public record ResumenCompra(BigDecimal subtotal, BigDecimal impuesto, BigDecimal costoEnvio, BigDecimal total) {

    public static ResumenCompra vacio() {
        return new ResumenCompra(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
