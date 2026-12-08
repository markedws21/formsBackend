# LuckyRQ – Backend

API REST de **LuckyRQ**, el sistema de gestión de requerimientos e incidencias de Grupo Lucky
(curso IS303 – Open Source Software). Spring Boot 4 · Java 17 · PostgreSQL · Flyway · JWT.

El documento del proyecto está en [`docs/`](docs/).

## Requisitos

| Herramienta | Para qué |
|---|---|
| JDK 17 o superior | Compilar y ejecutar la API |
| [Docker Desktop](https://www.docker.com/products/docker-desktop/) | Levantar PostgreSQL y Mailpit (y opcionalmente la API) |

No hace falta instalar Maven (se usa `mvnw`) ni PostgreSQL.

## Puesta en marcha

```bash
# 1. Base de datos y servidor de correo de pruebas
docker compose up -d

# 2. API (Windows: mvnw.cmd spring-boot:run)
./mvnw spring-boot:run
```

Al arrancar, **Flyway crea todas las tablas y carga los datos iniciales**: no hay que ejecutar
ningún script a mano. Cada integrante tiene su propia BD local con los mismos datos.

| Servicio | URL |
|---|---|
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Mailpit (correos enviados) | http://localhost:8025 |
| PostgreSQL | `localhost:5432`, BD `luckyrq`, usuario/clave `luckyrq` |

Para levantar **todo en contenedores**, incluida la API:

```bash
docker compose --profile api up -d --build
```

Para borrar la BD y empezar de cero: `docker compose down -v`.

### Usuarios demo

Contraseña de todos: **`Lucky2026!`**

| Correo | Nombre | Rol |
|---|---|---|
| coordinador@luckyrq.test | Mark Edward Espinoza Rojas | COORDINADOR |
| analista1@luckyrq.test | Mark Analista | ANALISTA |
| analista2@luckyrq.test | Joseph Villena | ANALISTA |
| dev1@luckyrq.test | Julian Desarrollador | DESARROLLADOR |
| dev2@luckyrq.test | Roberto Reginaldo | DESARROLLADOR |
| dev3@luckyrq.test | pruebaxdxdx Inactiva | ANALISTA desactivado (para probar HU02 CA3) |

La BD arranca sin RQ: el primero que se registre será `RQ-0001` / `INC-0001`.
Las pruebas automáticas usan los RQ de ejemplo de `V100` (aplican Flyway solo hasta esa versión).

En Swagger: `POST /api/auth/login` → copiar `token` → botón **Authorize**.

### Usar otra base de datos (por ejemplo Azure)

La conexión se configura con variables de entorno, sin tocar el código:

```bash
DB_URL=jdbc:postgresql://<servidor>.postgres.database.azure.com:5432/luckyrq?sslmode=require
DB_USER=<usuario>
DB_PASSWORD=<contraseña>
```

Ver todas las variables en [`.env.example`](.env.example). En producción definir además `JWT_SECRET`,
`FLYWAY_LOCATIONS=classpath:db/migration` (sin datos demo) y `SWAGGER_HABILITADO=false`.

## Pruebas

```bash
./mvnw test      # pruebas unitarias + integración (usan H2 en memoria, no requieren Docker)
./mvnw verify    # además genera el reporte de cobertura en target/site/jacoco/index.html
```

`ApiIntegracionTest` recorre por HTTP los casos de prueba del documento (CP01–CP12).

## Estructura

```
src/main/java/com/proyecto/formsbackend
├── api/            Controladores REST y GlobalExceptionHandler
│   └── dto/        Records de entrada/salida (nunca se exponen entidades)
├── config/         OpenAPI, propiedades (app.*), async/scheduling
├── seguridad/      Spring Security + JWT (filtro, servicio, configuración)
├── excepcion/      Excepciones del negocio → 400 / 401 / 403 / 404 / 409 / 413
├── modelo/         Entidades JPA y enums (estados, prioridad, roles...)
├── repositorio/    Spring Data JPA + Specification para filtros
└── servicio/       Reglas de negocio
src/main/resources
├── db/migration/   Esquema y datos base (Flyway)
├── db/demo/        Usuarios y RQ de ejemplo
└── templates/      Plantillas HTML de correo (Thymeleaf)
```

## Endpoints principales

| Método | Ruta | Rol | HU |
|---|---|---|---|
| POST | `/api/auth/login` | Público | HU01 |
| GET | `/api/auth/me` | Todos | HU01 |
| GET / POST / PUT / PATCH | `/api/usuarios`, `/{id}`, `/{id}/estado` | Coordinador | HU02 |
| POST (multipart) | `/api/requerimientos` | Analista | HU03, HU04 |
| GET | `/api/requerimientos/mis-rq` | Analista | HU05, HU06, HU07 |
| GET | `/api/requerimientos/mis-rq/exportar` | Analista | HU07 |
| GET | `/api/requerimientos` (paginado, filtros, `sinAsignar`) | Coord. / Dev. | HU09 |
| GET | `/api/requerimientos/resumen` (cantidades por estado) | Coord. / Dev. | HU09 |
| GET | `/api/requerimientos/{id}` | Todos (según permisos) | HU08 |
| PUT | `/api/requerimientos/{id}/asignacion` | Coordinador | HU10 |
| PATCH | `/api/requerimientos/{id}/estado` | Coord. / Dev. | HU11, HU12 |
| POST / GET | `/api/requerimientos/{id}/adjuntos[/{adjuntoId}]` | Todos (según permisos) | HU04 |
| GET / POST | `/api/requerimientos/{id}/comentarios` | Todos (según permisos) | HU13 |
| GET | `/api/reportes/indicadores` | Coordinador | HU14 |
| GET / POST / PUT | `/api/catalogos/{paises\|direcciones\|gerentes\|cuentas\|canales}` | GET todos; resto Coordinador | HU15 |
| GET / PATCH | `/api/notificaciones`, `/no-leidas/contador`, `/{id}/leida`, `/leidas` | Todos | HU16 |

## Reglas de negocio implementadas

- **Código correlativo** por tipo: `RQ-0001`, `INC-0001` (fila bloqueada para evitar duplicados).
- **Máquina de estados**: `PENDIENTE → EN_PROCESO → VALIDACION → TERMINADO`; `VALIDACION → EN_PROCESO`
  si el analista observa; cualquier estado no final → `CANCELADO`. Terminado y Cancelado son finales.
  Para salir de Pendiente (salvo cancelar) el RQ debe tener responsable.
- **Asignación**: guarda responsable, prioridad, días y fechas; **no cambia el estado** salvo que se
  envíe `estado`. Así el RQ sigue en la cola con su prioridad hasta que el equipo empiece a trabajarlo.
- **Cola**: RQ pendientes ordenados por prioridad (Alta, Media, Baja, sin prioridad) y fecha de registro.
- **Permisos**: el analista solo ve sus RQ; el desarrollador solo cambia el estado de los RQ asignados a él.
- **Correos**: se guardan en `NOTIFICACION` y se envían en segundo plano después del commit. Si el SMTP
  falla, la operación se guarda igual y el correo se reintenta cada 5 minutos (máx. 3 intentos).
- **Adjuntos**: pdf, xlsx, docx, png, jpg; máx. 10 MB c/u (413 si se excede). Se guardan en disco
  (`ARCHIVOS_DIR`) con nombre aleatorio; en la BD solo los metadatos.
