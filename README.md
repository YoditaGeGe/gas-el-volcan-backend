# Distribuidora de Gas El Volcán — Backend API

API REST desarrollada con **Java** y **Spring Boot** para centralizar la gestión de clientes, pedidos, pagos y control de stock de la **Distribuidora de Gas El Volcán**.

## Características principales
- **Arquitectura en capas:** Controladores REST, servicios con lógica de negocio y repositorios con **Spring Data JPA**.
- **Persistencia:** Base de datos relacional **MySQL** con control de versiones de esquema mediante **Flyway**.
- **Seguridad y documentación:** Autenticación y autorización basada en **Spring Security** y **JWT** (roles `ADMIN` y `CLIENTE`), CORS configurado para el frontend y documentación interactiva con **Springdoc / OpenAPI (Swagger)**.
