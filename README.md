# Sistema de ventas eGESVEN

Prototipo funcional del sistema de gestión de ventas en línea eGESVEN.

Java 21 · Spring Boot 3.5 · Spring Security · Spring Data JPA · Thymeleaf · Bootstrap 5 · Oracle Database 21c XE

## Cómo ejecutarlo

Requisitos: Java 21 o superior, Maven 3.9 y Oracle Database 21c XE con el servicio `XEPDB1` en el puerto 1521.

1. Conectado como `SYSTEM` a `XEPDB1`, ejecutar `sql/00_crear_usuario.sql`.
2. Conectado como `EGESVEN` (clave `Egesven2026`), ejecutar en orden `sql/01_modelo_egesven.sql` y `sql/02_cambios_prototipo.sql`.
3. Compilar e iniciar:
   ```
   mvn package
   java -jar target/sistema-ventas.jar
   ```
4. Abrir http://localhost:8090

La conexión se puede cambiar con las variables de entorno `EGESVEN_DB_USUARIO` y `EGESVEN_DB_CLAVE`.

## Cuentas de prueba

| Perfil | Correo | Contraseña |
|---|---|---|
| Administrador | admin@egesven.cl | Admin2026 |
| Cliente | juan.perez@correo.cl | Cliente2026 |

El código del segundo factor se muestra en la bandeja de mensajes de prueba de la pantalla de verificación. Las pasarelas Transbank y PayPal están simuladas.
