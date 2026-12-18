package sistemaventas.integracion.pasarela;

import java.math.BigDecimal;

// adaptador común: cada pasarela vive en su propia clase, así un cambio en su API no afecta al resto
public interface PasarelaPago {

    String medio();

    String nombreVisible();

    RespuestaPasarela autorizar(Long idPedido, BigDecimal monto, boolean clienteConfirma);
}
