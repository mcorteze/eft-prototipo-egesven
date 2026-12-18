-- Sistema de gestión de ventas eGESVEN
-- Creación del usuario (esquema) EGESVEN en la base de datos XEPDB1
-- Ejecutar una sola vez con el usuario SYSTEM, conectado a XEPDB1

CREATE USER egesven IDENTIFIED BY Egesven2026
    DEFAULT TABLESPACE users
    QUOTA UNLIMITED ON users;

GRANT CONNECT, RESOURCE TO egesven;
GRANT CREATE VIEW TO egesven;
