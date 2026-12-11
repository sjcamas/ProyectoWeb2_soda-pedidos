# Sistema de pedidos para un pequeno negocio

Proyecto programado - TPA-4002 Programacion Web Back-End

## Requisitos
- JDK 21
- MySQL en localhost:3306

## Configuracion

Crear la base de datos vacia:

    CREATE DATABASE sodadb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

Definir la contrasena de MySQL como variable de entorno:

    setx DB_PWD "la_clave"

## Ejecutar

    .\mvnw.cmd spring-boot:run

Disponible en http://localhost:8080

## Usuarios de prueba

| Usuario | Contrasena | Perfil |
|---------|------------|--------|
| admin   | admin123   | Administrador |
| cajero  | cajero123  | Cajero |