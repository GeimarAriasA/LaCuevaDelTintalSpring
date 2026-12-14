# La Cueva del Tintal - Modulo de Productos con Spring Boot

Evidencia **GA7-220501096-AA3-EV01** - Codificacion de modulos del software Stand-alone, web y movil.
SENA - Tecnologo en Analisis y Desarrollo de Software. Proyecto: *Sistema de Informacion para Bar y Servicios de Licor La Cueva del Tintal*.

Aprendiz: Natty Geimar Arias. Grupo 4 (John Alexander Toro Ramirez, Natty Geimar Arias, Juliana Restrepo Patino).

Aplicacion web del modulo de **productos, categorias e inventario** construida con el framework **Spring Boot**.
Es la evolucion de las evidencias anteriores:

| Evidencia | Tecnologia | Repositorio |
|-----------|-----------|-------------|
| AA2-EV01 | Java Swing + JDBC (DAO) | [LaCuevaDelTintal](https://github.com/GeimarAriasA/LaCuevaDelTintal) |
| AA2-EV02 | Servlets + JSP + JDBC | [LaCuevaDelTintalWeb](https://github.com/GeimarAriasA/LaCuevaDelTintalWeb) |
| **AA3-EV01** | **Spring Boot + Spring MVC + Spring Data JPA (Hibernate) + Thymeleaf** | este repositorio |
| **AA5-EV03** | **API REST de todos los modulos del proyecto + Swagger (OpenAPI 3)** | este repositorio |

## Servicios web del proyecto (AA5-EV03)

La API REST cubre las 18 historias de usuario: productos, inventario, compras, ventas, clientes,
proveedores, reportes, usuarios, roles y permisos.

- Documentacion de cada servicio: [DOCUMENTACION_API.md](DOCUMENTACION_API.md)
- Documentacion interactiva: `http://localhost:8080/swagger-ui.html`
- Pruebas en Postman: `postman/LaCuevaDelTintal_ServiciosWeb.postman_collection.json` (26 peticiones, 48 validaciones)
- Usuario inicial: `admin@cuevatintal.com` / `Admin2026`

## Frameworks utilizados

| Framework | Uso en el proyecto |
|-----------|--------------------|
| Spring Boot 3.5 | Configuracion automatica, servidor Tomcat embebido, inyeccion de dependencias |
| Spring MVC | Controladores `@Controller` / `@RestController` con `@GetMapping` y `@PostMapping` |
| Spring Data JPA + Hibernate | Entidades `@Entity` y repositorios `JpaRepository` que reemplazan el DAO JDBC manual |
| Bean Validation | Validaciones `@NotBlank`, `@NotNull`, `@Min`, `@DecimalMin` en el formulario |
| Thymeleaf | Plantillas HTML con fragmentos reutilizables (`th:replace`, `th:each`, `th:field`) |
| JUnit 5 + Mockito | Pruebas unitarias de las reglas de negocio |

## Arquitectura (MVC por capas)

```
src/main/java/com/cuevadeltintal/
├── LaCuevaDelTintalApplication.java   Clase principal (@SpringBootApplication)
├── modelo/        Entidades JPA: Categoria, Producto, Inventario
├── repositorio/   CategoriaRepository, ProductoRepository (Spring Data JPA)
├── servicio/      CategoriaService, ProductoService (reglas de negocio, @Transactional)
├── dto/           ProductoFormulario (datos del formulario + validaciones)
├── controlador/   InicioController, ProductoController, CategoriaController,
│                  ProductoRestController (API JSON), ManejadorErrores (@ControllerAdvice)
└── excepcion/     ReglaNegocioException, RecursoNoEncontradoException
src/main/resources/
├── application.properties             Conexion a MySQL y configuracion de JPA
├── templates/                         Vistas Thymeleaf (index, productos, categorias, error)
└── static/css/estilos.css
src/test/java/.../ProductoServiceTest.java
database/cueva_tintal.sql              Script de la base de datos (13 tablas)
```

Relaciones mapeadas con JPA: `Categoria 1:N Producto` (`@ManyToOne`) y `Producto 1:1 Inventario` (`@OneToOne` con cascada).

## Funcionalidades

- Registrar, consultar, buscar por nombre, actualizar y eliminar productos junto con su inventario.
- Registrar, consultar, actualizar y eliminar categorias.
- Reglas de negocio: nombre de categoria unico, no eliminar categorias con productos, alerta de stock bajo.
- Tablero de inicio con indicadores y productos por reabastecer.
- API REST (usada por el frontend React de la AA4-EV03): `GET/POST /api/productos`, `GET/PUT/DELETE /api/productos/{id}`, `GET/POST /api/productos/{id}/movimientos`, `GET /api/categorias`. Errores en JSON (400 validación, 404 no existe, 409 regla de negocio).

## Rutas web

| Metodo | URL | Accion |
|--------|-----|--------|
| GET | `/` | Tablero de inicio |
| GET | `/productos?buscar=texto` | Lista y busqueda de productos |
| GET | `/productos/nuevo` | Formulario de registro |
| GET | `/productos/{id}/editar` | Formulario de edicion |
| POST | `/productos/guardar` | Inserta o actualiza |
| POST | `/productos/{id}/eliminar` | Elimina |
| GET/POST | `/categorias/...` | Mismas operaciones para categorias |

## Estandares de codificacion

- **Paquetes:** minusculas con dominio invertido (`com.cuevadeltintal.servicio`).
- **Clases:** PascalCase con sufijo segun su rol (`ProductoController`, `ProductoService`, `ProductoRepository`).
- **Metodos y variables:** camelCase; los metodos inician con verbo (`listarProductos`, `guardarCategoria`).
- **Constantes:** MAYUSCULAS con guion bajo (`VISTA_FORMULARIO`).
- **Comentarios:** Javadoc en todas las clases y metodos publicos, y comentarios en las plantillas y configuracion.
- **Inyeccion por constructor** con atributos `final`.

## Como ejecutar

1. Ejecute `database/cueva_tintal.sql` en MySQL Workbench (si ya lo hizo en evidencias anteriores no hace falta).
2. En `src/main/resources/application.properties` reemplace `TU_CONTRASENA` por la contrasena de `root`
   (o defina la variable de entorno `DB_PASSWORD`). No suba su contrasena al repositorio.
3. En NetBeans: **File > Open Project**, seleccione la carpeta `LaCuevaDelTintalSpring` y espere a que Maven descargue las dependencias.
4. Clic derecho en el proyecto > **Run** (o ejecute `LaCuevaDelTintalApplication.java`). No necesita instalar Tomcat: Spring Boot lo trae embebido.
5. Abra `http://localhost:8080/` en el navegador.

Pruebas unitarias: clic derecho > **Test** o `mvn test`.

## Validaciones y pruebas (GA7-220501096-AA3-EV02)

Las validaciones se ejecutan en el servidor con Bean Validation y se muestran debajo de cada campo:

| Tipo | Regla |
|------|-------|
| Textos | Nombre obligatorio, sin solo espacios |
| Longitudes | Nombre entre 3 y 100 caracteres; descripcion maximo 255 |
| Caracteres especiales | Nombre: solo letras (con tildes y n), numeros, espacios y `. , - ' & ( ) / %`; descripcion sin `< > { } $ # @ *` |
| Numeros | Precio mayor que cero con maximo 8 enteros y 2 decimales; cantidad entera entre 0 y 99999; stock minimo entre 0 y 9999; letras en campos numericos son rechazadas |
| Fechas | La fecha de actualizacion del inventario la registra MySQL automaticamente al crear o modificar y se muestra en formato `dd/MM/yyyy HH:mm` |
| Reglas de negocio | Productos y categorias sin nombres repetidos; las salidas de inventario no pueden superar las existencias; no se elimina una categoria con productos; registros inexistentes devuelven 404 |

### Entradas y salidas de inventario (HU-006)

Desde el boton **Movimientos** de cada producto se registran entradas (compras o devoluciones) y salidas (ventas o consumo). Cada movimiento actualiza las existencias y queda guardado en la tabla `movimiento_inventario`, que la aplicacion crea automaticamente al iniciar (`schema.sql`).

Pruebas automatizadas (33): `ValidacionFormularioTest` (validaciones), `ProductoServiceTest` y `MovimientoInventarioServiceTest` (reglas de negocio). Se ejecutan con `mvn test`.
