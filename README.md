# Pirry API · CRUD de categorías, productos y proveedores

API REST con **Spring Boot 4.2 + Spring JDBC (`JdbcTemplate`) + MySQL/MariaDB**, hecha con la misma arquitectura
en capas de `Api-Java`: `controller → service → repository`, respuestas `ApiResponse`, paginación `PageResponse`,
manejo global de errores y logs en archivo.

## Cómo ejecutarla

1. **Base de datos** (XAMPP): inicia *Apache* y *MySQL* → abre `http://localhost/phpmyadmin` →
   crea una base de datos llamada **`usuarios`** (cotejamiento `utf8mb4_unicode_ci`) → pestaña *Importar* →
   selecciona `pirry_usuarios_completa.sql`.
2. **Credenciales**: están en `src/main/resources/application.properties`
   (`root` sin contraseña por defecto en XAMPP).
3. **Java 21** instalado (`java -version`).
4. Desde la carpeta del proyecto:
   - Windows: `.\mvnw.cmd spring-boot:run`
   - Mac/Linux: `./mvnw spring-boot:run`
5. Abre **http://localhost:8080** (panel visual) o prueba con `requests.http`.

## Endpoints

| Recurso | Base | Métodos |
|---|---|---|
| Categorías | `/api/categorias` | `GET` (paginado), `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| Productos | `/api/productos` | igual + filtro opcional `?estado=activo\|inactivo` |
| Proveedores | `/api/proveedores` | igual + filtro opcional `?estado=activo\|inactivo` |

Paginación: `?page=0&size=10` (`size` máximo 100).

## Reglas de negocio

- **Categorías**: nombre obligatorio y único. No se elimina si tiene productos (409).
- **Productos**: `nombre`, `precio >= 0` e `idCategoria` existente son obligatorios. `DELETE` es **borrado lógico**
  (`estado='inactivo'` + `fecha_eliminacion`), porque `detalle_pedido` referencia productos. Al volver a `activo` se limpian esos campos.
- **Proveedores**: `nombre`, `identificacion` y `email` obligatorios; identificación y email únicos (409); email con formato válido.
  `created_at` / `updated_at` se llenan automáticamente.

## Códigos de respuesta

`200` OK · `201` creado · `400` datos inválidos · `404` no existe · `409` duplicado o con registros relacionados · `500` error interno.

## Estructura

```
src/main/java/com/pirry/api/
├── ApiApplication.java
├── config/CorsConfig.java
├── controller/   Categoria / Producto / Proveedor Controller
├── dto/          ApiResponse, PageResponse
├── exception/    BadRequest, ResourceNotFound, Conflict, GlobalExceptionHandler
├── model/        Categoria, Producto, Proveedor
├── repository/   interfaz + Impl (JdbcTemplate) por tabla
└── service/      interfaz + Impl por tabla, Validador
src/main/resources/static/index.html   ← panel de prueba
```
