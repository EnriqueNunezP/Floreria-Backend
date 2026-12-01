# Backend Margarita Florería — API REST (Spring Boot)

Backend de la tienda online de la florería (DSY1104 – Evaluación Parcial 3).
Expone una API REST versionada (`/api/v1`), conectada a MySQL/MariaDB,
con autenticación por **JWT** y autorización por **roles** (ADMIN, VENDEDOR, CLIENTE).

## Tecnologías

| Componente | Versión |
|---|---|
| Java | 21 |
| Spring Boot | 4.2.0 (Web MVC, Data JPA, Security, Validation) |
| Base de datos | MySQL / MariaDB (XAMPP) |
| JWT | jjwt 0.12.6 (HMAC-SHA256) |
| Documentación | springdoc-openapi 3.1.1 (Swagger UI) |
| Pruebas | JUnit 5 + Mockito |

## Cómo ejecutar

1. Inicia **MySQL** en XAMPP (puerto 3306, usuario `root` sin contraseña).
   La base `floreria_db` se crea sola (`createDatabaseIfNotExist=true`).
2. Ten **JDK 21** instalado y `JAVA_HOME` configurado.
3. En esta carpeta ejecuta:
   ```
   .\mvnw.cmd spring-boot:run        (Windows)
   ./mvnw spring-boot:run            (Linux / Mac)
   ```
4. Listo cuando aparezca `Tomcat started on port 8080`.

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs
- **Pruebas unitarias:** `.\mvnw.cmd test` (la prueba `contextLoads` necesita MySQL encendido)
- **Colección Postman:** `postman/Floreria_API.postman_collection.json` (Importar en Postman; el login guarda el token automáticamente)

### Usuarios de prueba (se crean al arrancar)

| Rol | Email | Contraseña |
|---|---|---|
| ADMIN | admin@floreria.cl | Admin1234* |
| VENDEDOR | vendedor@floreria.cl | Vendedor1234* |
| CLIENTE | cliente@floreria.cl | Cliente1234* |

También se cargan 3 categorías (Flores, Ofertas, Regalos) y 12 productos de ejemplo. Solo se crean si no existen, así que los cambios hechos desde el panel no se pierden al reiniciar.

## Arquitectura

```
controller/   Endpoints REST (reciben la petición, validan con @Valid, delegan al service)
service/      Lógica de negocio (reglas, cálculos, transacciones)
repository/   Acceso a datos con Spring Data JPA
model/        Entidades JPA = tablas de la BD
dto/          Objetos de entrada/salida (login, registro, compra, etc.)
config/       Seguridad (SecurityConfig, JwtUtil, JwtFilter), Swagger, datos iniciales
exception/    Manejo centralizado de errores en formato JSON
```

### Modelo de datos

```
USUARIO 1 ──── N BOLETA 1 ──── N DETALLE_BOLETA N ──── 1 PRODUCTO N ──── 1 CATEGORIA
```

| Tabla | Campos principales |
|---|---|
| USUARIO | id, nombre, email (único), password (BCrypt), rol |
| CATEGORIA | id, nombre (único), descripcion |
| PRODUCTO | id, nombre, descripcion, precio, stock, imagen, categoria_id |
| BOLETA | id, fecha_emision, total, estado (COMPLETADA / ENVIADA / ANULADA), usuario_id |
| DETALLE_BOLETA | id, cantidad, precio_unitario, subtotal, boleta_id, producto_id |

### Lógica de negocio principal

- **Compra (`BoletaService.crear`)**: valida que cada producto exista y tenga stock, toma el
  **precio desde la BD** (el frontend no puede alterar precios), calcula subtotales y total,
  **descuenta stock** y asocia la boleta al usuario del token. Todo en una transacción.
- **Anular boleta**: devuelve el stock a los productos.
- **Integridad**: no se puede eliminar una categoría con productos, ni un producto que ya aparece
  en boletas (responde 409), ni un usuario con compras.
- **Registro público**: siempre crea usuarios con rol CLIENTE (nadie puede auto-asignarse ADMIN).
- **Validaciones** con Bean Validation (`@NotBlank`, `@Min`, `@Email`…): errores 400 con detalle por campo.

## Seguridad (JWT + roles)

1. `POST /api/v1/auth/login` valida email y contraseña (BCrypt) y devuelve un **JWT firmado** (HS256)
   con el email (`sub`), el rol, emisor y expiración (1 hora, configurable en `jwt.expiration-ms`).
2. El frontend envía `Authorization: Bearer <token>` en cada petición.
3. `JwtFilter` verifica firma, emisor y expiración; si es válido registra el rol como `ROLE_<ROL>`.
4. `SecurityConfig` define qué rol puede usar cada ruta. Sin token → **401**; rol sin permiso → **403**.
5. `POST /api/v1/auth/refresh` renueva un token aún válido (el frontend lo hace automáticamente
   cuando le quedan menos de 10 minutos), tomando el rol actualizado desde la BD.
6. La clave JWT se lee desde `application.properties` o desde la variable de entorno `JWT_SECRET`.
7. API **stateless** (sin sesión de servidor), CORS limitado a `http://localhost:3000`,
   contraseñas nunca se devuelven en el JSON.

## Endpoints (`/api/v1`)

| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| POST | /auth/login | Iniciar sesión, devuelve token | Público |
| POST | /auth/registro | Registrar cliente | Público |
| POST | /auth/refresh | Renovar token | Autenticado |
| GET | /auth/me | Datos del usuario del token | Autenticado |
| GET | /categorias | Listar categorías | Público |
| GET | /categorias/{id} | Obtener categoría | Público |
| POST | /categorias | Crear categoría | ADMIN |
| PUT | /categorias/{id} | Actualizar categoría | ADMIN |
| DELETE | /categorias/{id} | Eliminar categoría | ADMIN |
| GET | /productos?categoriaId= | Listar productos (filtro opcional) | Público |
| GET | /productos/{id} | Detalle de producto | Público |
| POST | /productos | Crear producto | ADMIN |
| PUT | /productos/{id} | Actualizar producto | ADMIN |
| DELETE | /productos/{id} | Eliminar producto | ADMIN |
| POST | /boletas | Comprar (crea boleta) | CLIENTE, ADMIN |
| GET | /boletas/mis-boletas | Compras del usuario | Autenticado |
| GET | /boletas | Listar todas las órdenes | ADMIN, VENDEDOR |
| GET | /boletas/{id} | Detalle de orden | ADMIN, VENDEDOR |
| PUT | /boletas/{id}/estado | Cambiar estado | ADMIN |
| DELETE | /boletas/{id} | Eliminar orden | ADMIN |
| GET | /usuarios | Listar usuarios | ADMIN |
| GET | /usuarios/{id} | Obtener usuario | ADMIN |
| POST | /usuarios | Crear usuario con rol | ADMIN |
| PUT | /usuarios/{id} | Actualizar usuario | ADMIN |
| DELETE | /usuarios/{id} | Eliminar usuario | ADMIN |

### Ejemplos de cuerpo JSON

```json
// POST /productos
{ "nombre": "Ramo de rosas", "descripcion": "12 rosas", "precio": 15990, "stock": 10, "categoria": { "id": 1 } }

// POST /boletas  (precio y total los calcula el backend)
{ "items": [ { "productoId": 1, "cantidad": 2 } ] }

// Formato de error
{ "timestamp": "...", "status": 400, "error": "Datos inválidos", "detalles": { "precio": "El precio debe ser mayor a 0" } }
```
