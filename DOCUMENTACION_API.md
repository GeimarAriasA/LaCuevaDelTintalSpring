# Documentacion de servicios web - La Cueva del Tintal (AA5-EV03)

API REST del Sistema de Informacion para Bar y Servicios de Licor La Cueva del Tintal.
Desarrollada con Java 21, Spring Boot 3.5, Spring Data JPA y MySQL (`cueva_tintal`).

- **URL base:** `http://localhost:8080`
- **Formato:** JSON en peticiones y respuestas (`Content-Type: application/json`).
- **Documentacion interactiva (Swagger UI):** `http://localhost:8080/swagger-ui.html`
- **Especificacion OpenAPI 3:** `http://localhost:8080/v3/api-docs`
- **Pruebas:** `postman/LaCuevaDelTintal_ServiciosWeb.postman_collection.json` (26 peticiones con pruebas automaticas).
- **Usuario inicial:** `admin@cuevatintal.com` / `Admin2026` (rol Administrador).

## Codigos de respuesta

| Codigo | Significado |
|---|---|
| 200 | Consulta o actualizacion correcta |
| 201 | Registro creado |
| 204 | Registro eliminado |
| 400 | Datos invalidos; la respuesta trae `mensaje` y `errores` por campo |
| 401 | Credenciales incorrectas o cuenta desactivada |
| 404 | El registro no existe |
| 409 | Regla de negocio incumplida (duplicado, sin existencias, producto inactivo...) |

Ejemplo de error: `{"mensaje": "Revise los datos del formulario", "errores": {"nombre": "El nombre es obligatorio"}}`

## 1. Productos (HU-001 a HU-004, HU-006)

| Metodo | Ruta | Descripcion |
|---|---|---|
| GET | `/api/productos?buscar=` | Lista productos; filtro opcional por nombre o categoria |
| GET | `/api/productos/{id}` | Consulta un producto |
| POST | `/api/productos` | Registra un producto con su inventario |
| PUT | `/api/productos/{id}` | Actualiza un producto (tambien activa/desactiva con `estado`) |
| DELETE | `/api/productos/{id}` | Elimina un producto |
| GET | `/api/productos/{id}/movimientos` | Historial de entradas y salidas |
| POST | `/api/productos/{id}/movimientos` | Registra una entrada o salida: `{"tipo":"ENTRADA","cantidad":5,"observacion":"..."}` |
| GET | `/api/categorias` | Lista las categorias |

## 2. Inventario y reportes (HU-005, HU-007, HU-015, HU-016)

| Metodo | Ruta | Descripcion |
|---|---|---|
| GET | `/api/inventario` | Existencias, stock minimo y estado de cada producto |
| GET | `/api/inventario/alertas` | Productos activos con stock bajo |
| GET | `/api/reportes/ventas?desde=2026-12-01&hasta=2026-12-31` | Cantidad de ventas, total de ingresos y unidades por producto |
| GET | `/api/reportes/inventario` | Totales de productos y unidades, productos con stock bajo y valor del inventario |

## 3. Compras (HU-008, HU-009)

| Metodo | Ruta | Descripcion |
|---|---|---|
| POST | `/api/compras` | Registra la compra, calcula el total y suma las unidades al inventario |
| GET | `/api/compras?desde=&hasta=&idProveedor=` | Historial de compras con filtros opcionales |
| GET | `/api/compras/{id}` | Consulta una compra con sus productos |

Cuerpo de `POST /api/compras`:
```json
{ "idProveedor": 1, "idUsuario": 1,
  "productos": [ { "idProducto": 2, "cantidad": 24, "precioUnitario": 3200 } ] }
```

## 4. Ventas (HU-010 a HU-012)

| Metodo | Ruta | Descripcion |
|---|---|---|
| POST | `/api/ventas` | Registra la venta: valida existencias y productos activos, calcula subtotales y total, y descuenta el inventario |
| GET | `/api/ventas?desde=&hasta=` | Consulta ventas por rango de fechas |
| GET | `/api/ventas/{id}` | Detalle de la venta: productos, cantidades, precios y total |

Cuerpo de `POST /api/ventas` (`idCliente` es opcional):
```json
{ "idCliente": 1, "idUsuario": 2,
  "productos": [ { "idProducto": 2, "cantidad": 3 }, { "idProducto": 4, "cantidad": 1 } ] }
```
Respuesta 201: `{"idVenta": 1, "fecha": "...", "cliente": "Carlos Ruiz", "vendedor": "Laura Gomez", "total": 21000, "productos": [...]}`

## 5. Clientes y proveedores (HU-013, HU-014)

| Metodo | Ruta | Descripcion |
|---|---|---|
| GET / POST | `/api/clientes` | Lista / registra clientes (identificacion unica) |
| GET / PUT / DELETE | `/api/clientes/{id}` | Consulta / actualiza / elimina (no se elimina si tiene ventas) |
| GET / POST | `/api/proveedores` | Lista / registra proveedores (identificacion unica) |
| GET / PUT / DELETE | `/api/proveedores/{id}` | Consulta / actualiza / elimina (no se elimina si tiene compras) |

Cliente: `{"nombre":"Carlos Ruiz","identificacion":"1012345678","telefono":"3001234567","correo":"carlos@correo.com"}`
Proveedor: `{"nombre":"Licores del Sur","identificacion":"900123456","telefono":"601 555 1234","correo":"ventas@sur.com","direccion":"Calle 10 # 5-20"}`

## 6. Usuarios, roles y permisos (HU-017, HU-018)

| Metodo | Ruta | Descripcion |
|---|---|---|
| GET / POST | `/api/usuarios` | Lista / crea usuarios (contrasena cifrada con BCrypt) |
| GET / PUT | `/api/usuarios/{id}` | Consulta / actualiza (la contrasena es opcional al actualizar) |
| PATCH | `/api/usuarios/{id}/estado?activo=false` | Activa o desactiva una cuenta |
| POST | `/api/usuarios/login` | Valida credenciales y devuelve el rol y los permisos |
| GET | `/api/roles` | Roles con sus permisos |
| GET | `/api/permisos` | Permisos disponibles (uno por modulo) |
| PUT | `/api/roles/{id}/permisos` | Asigna permisos a un rol: `{"permisos":[4,5]}` |

Login correcto (200):
```json
{ "exito": true, "mensaje": "Autenticacion satisfactoria",
  "usuario": { "idUsuario": 1, "nombre": "Administrador", "rol": "Administrador",
               "activo": true, "permisos": ["PRODUCTOS", "INVENTARIO", "COMPRAS", "VENTAS", "..."] } }
```
Login incorrecto (401): `{"exito": false, "mensaje": "Error en la autenticacion: correo o contrasena incorrectos"}`

El frontend usa la lista `permisos` del login para mostrar solo los modulos permitidos a cada rol.
