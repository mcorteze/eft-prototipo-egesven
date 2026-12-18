package sistemaventas.negocio.compra;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

// casos de prueba con montos conocidos para el cálculo del total (RNF010)
class CalculadoraTotalTest {

    private final CalculadoraTotal calculadora = new CalculadoraTotal(
            new BigDecimal("0.19"), new BigDecimal("3990"), new BigDecimal("50000"));

    private static BigDecimal m(long valor) {
        return BigDecimal.valueOf(valor);
    }

    @Test
    void carritoVacioTieneTotalCero() {
        ResumenCompra r = calculadora.calcular(List.of());
        assertEquals(0, r.total().compareTo(BigDecimal.ZERO));
    }

    @Test
    void compraBajoElMinimoPagaDespacho() {
        // 29.990 + 14.990 = 44.980; IVA 8.546; despacho 3.990
        ResumenCompra r = calculadora.calcular(List.of(m(29990), m(14990)));
        assertEquals(m(44980), r.subtotal());
        assertEquals(m(8546), r.impuesto());
        assertEquals(m(3990), r.costoEnvio());
        assertEquals(m(57516), r.total());
    }

    @Test
    void compraDesdeElMinimoTieneDespachoGratis() {
        // dos audífonos (59.980) y un parlante (45.990) = 105.970; IVA 20.134
        ResumenCompra r = calculadora.calcular(List.of(m(59980), m(45990)));
        assertEquals(m(105970), r.subtotal());
        assertEquals(m(20134), r.impuesto());
        assertEquals(0, r.costoEnvio().signum());
        assertEquals(m(126104), r.total());
    }

    @Test
    void justoEnElMinimoNoPagaDespacho() {
        ResumenCompra r = calculadora.calcular(List.of(m(50000)));
        assertEquals(m(9500), r.impuesto());
        assertEquals(m(59500), r.total());
    }

    @Test
    void tresProductosConRedondeoDelImpuesto() {
        // 39.990 + 12.990 + 6.990 = 59.970; 19 % = 11.394,3 se redondea a 11.394
        ResumenCompra r = calculadora.calcular(List.of(m(39990), m(12990), m(6990)));
        assertEquals(m(11394), r.impuesto());
        assertEquals(m(71364), r.total());
    }
}
