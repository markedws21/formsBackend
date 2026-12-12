# LuckyRQ - Backend

Proyecto del curso Open Source Software (IS303) - Grupo 1.

LuckyRQ es un sistema para que el area de sistemas de Grupo Lucky registre y haga seguimiento de los requerimientos (RQ) e incidencias. En este repo esta el backend, el frontend en Angular esta en otro repositorio.

Usamos Spring Boot 4 con Java 17, PostgreSQL para la base de datos, Flyway para las migraciones y JWT para el login.

## Que se necesita

- JDK 17 o mas
- Docker Desktop
- IntelliJ (nosotros lo corremos desde ahi, pero tambien funciona por consola)

No hay que instalar PostgreSQL ni Maven.

## Como levantarlo

1. Levantar la base de datos y el Mailpit con Docker:

```
docker compose up -d
```

2. Correr la API desde IntelliJ (clase `FormsbackendApplication`) o con `./mvnw spring-boot:run` (en Windows `mvnw.cmd spring-boot:run`).

Cuando arranca por primera vez se crean las tablas y los datos solos con Flyway.

La API queda en http://localhost:8080 y el Swagger en http://localhost:8080/swagger-ui.html

Los correos que manda el sistema no llegan a correos reales, se ven en Mailpit: http://localhost:8025

Si quieren borrar todo y empezar de cero: `docker compose down -v` y volver a correr la API.

## Usuarios

Todos tienen la clave `Lucky2026!`

| Correo | Rol |
|---|---|
| coordinador@luckyrq.test | Coordinador |
| analista1@luckyrq.test | Analista |
| analista2@luckyrq.test | Analista |
| dev1@luckyrq.test | Desarrollador |
| dev2@luckyrq.test | Desarrollador |
| dev3@luckyrq.test | Analista desactivado (para probar que no deja entrar) |

Para probar en Swagger primero hay que hacer login en `/api/auth/login`, copiar el token y ponerlo en Authorize.

## Pruebas

```
./mvnw test
```

No necesitan Docker porque usan H2. Los casos de prueba del informe (CP01 al CP12) estan en `ApiIntegracionTest`. Con `./mvnw verify` sale el reporte de cobertura en `target/site/jacoco/index.html`.

## Como funciona

- Los requerimientos tienen codigo correlativo, RQ-0001 o INC-0001 si es incidencia.
- Los estados son Pendiente, En proceso, Validacion, Terminado y Cancelado. Si el analista observa algo en Validacion regresa a En proceso.
- El coordinador asigna el responsable, la prioridad y las fechas. Para que pase a En proceso tiene que tener responsable.
- Los pendientes se atienden en cola segun prioridad y fecha de registro.
- El analista solo ve sus RQ y el desarrollador solo puede mover los que tiene asignados.
- Cada vez que se asigna, cambia de estado o se comenta un RQ se avisa por la campana y por correo. Si el correo falla se reintenta cada 5 minutos (maximo 3 veces).
- Se pueden adjuntar pdf, xlsx, docx, png y jpg de maximo 10 MB.

## Carpetas

- `api`: controladores
- `servicio`: logica de negocio
- `modelo`: entidades
- `repositorio`: acceso a la base de datos
- `seguridad`: login con JWT
- `src/main/resources/db`: scripts de Flyway
