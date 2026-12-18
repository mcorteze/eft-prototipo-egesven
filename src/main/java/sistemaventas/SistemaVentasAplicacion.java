package sistemaventas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan(basePackages = "MisClases")
public class SistemaVentasAplicacion {

    public static void main(String[] args) {
        SpringApplication.run(SistemaVentasAplicacion.class, args);
    }
}
