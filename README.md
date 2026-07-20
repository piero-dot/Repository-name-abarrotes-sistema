# Sistema de Gestión de Inventario y Ventas

Aplicación web para Abarrotes El Ahorro desarrollada con Java 21, Spring Boot, Maven, Thymeleaf, Spring Data JPA y MySQL.

## Funcionalidades

- Inicio de sesión con BCrypt y cierre por inactividad.
- Roles de administrador y empleado.
- Registro, edición, búsqueda y baja lógica de productos.
- Carga inicial de 25 productos en cinco categorías.
- Alertas de stock mínimo y productos sin stock.
- Venta con uno o varios productos en una sola transacción.
- Asociación de cada venta al usuario autenticado.
- Historial y reportes filtrados por fechas.
- Inventario valorizado y productos más vendidos.
- Exportación real a PDF.
- Gestión de usuarios.
- Logs con rotación y endpoint de salud.
- Pruebas automatizadas, descarga de backup SQL y scripts de backup.

## Requisitos

- JDK 21
- MySQL 8
- IntelliJ IDEA

## Base de datos

Ejecutar `database/crear_base.sql`. La aplicación crea y actualiza las tablas mediante JPA.

La conexión acepta variables de entorno:

- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`
- `SERVER_PORT`

Los valores predeterminados usan `localhost`, base `abarrotes_db`, usuario `root`, contraseña `123456` y puerto `8080`.

## Usuarios iniciales

- Administrador: `admin` / `Admin123*`
- Empleado: `empleado` / `Empleado123*`

## Ejecución

En Windows:

```text
mvnw.cmd clean test
mvnw.cmd spring-boot:run
```

En Linux o macOS:

```text
./mvnw clean test
./mvnw spring-boot:run
```

Abrir `http://localhost:8080`.

## Empaquetado

```text
mvnw.cmd clean package
java -jar target/abarrotes-sistema-1.0.0.jar
```

## Monitoreo

- Aplicación: `logs/abarrotes.log`
- Salud: `http://localhost:8080/actuator/health`

## Backup

El administrador puede descargar una copia SQL desde el módulo Usuarios.

- Windows: `scripts/backup_mysql.bat`
- Linux o macOS: `scripts/backup_mysql.sh`
