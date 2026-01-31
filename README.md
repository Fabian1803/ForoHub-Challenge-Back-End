# ForoHub (Back-end)

Proyecto de ejemplo (Challenge) - API de foro construida con Spring Boot, arquitectura hexagonal, JPA/Hibernate, Flyway y MySQL.

Este README explica la estructura del proyecto, cómo ejecutar la aplicación, las rutas principales (incluido OpenAPI/Swagger) y la autenticación con JWT.

----

## Resumen rápido

- Lenguaje / stack: Java 21, Spring Boot 4 (WebMVC, Data JPA, Security), Flyway, MySQL (Docker), JJWT para tokens JWT.
- Arquitectura: Hexagonal (paquetes `domain`, `adapters.in` / `adapters.rest`, `adapters.out.persistence`).
- Documentación API: OpenAPI (springdoc) en `/v3/api-docs` y Swagger UI en `/swagger-ui/index.html`.

----

## Estructura del proyecto (alto nivel)

- `src/main/java/com/forohub/domain` — Núcleo de dominio
  - `model` — clases del dominio (`Topic`)
  - `port` — puertos/contratos (por ejemplo `TopicRepositoryPort`)
  - `usecase` — puertos de entrada (casos de uso, `TopicUseCase`)
  - `service` — implementación de casos de uso (`TopicService`)
  - `exception` — excepciones de dominio (`NotFoundException`, `DuplicateTitleException`)

- `src/main/java/com/forohub/adapters/out/persistence` — Adaptadores de salida (persistencia)
  - `TopicEntity`, `SpringDataTopicRepository`, `TopicRepositoryAdapter` (convierte entidad <-> dominio)

- `src/main/java/com/forohub/adapters/rest` — Adaptadores de entrada (REST)
  - `TopicController`, DTOs (`CreateTopicRequest`, `UpdateTopicRequest`) y `GlobalExceptionHandler`
  - `SecurityConfig` y utilidades JWT en `adapters.rest.jwt`
  - `AuthController` para login `/auth/login`

- `src/main/resources/db/migration` — Migraciones Flyway (por defecto Spring Boot usa `classpath:db/migration`)
  - `V1__create-table-topicos.sql` — crea la tabla `topicos`.

----

## Cómo ejecutar (desarrollo)

Prerequisitos:
- Java 21 instalado
- Maven wrapper incluido (`./mvnw`)
- Docker (si vas a usar el contenedor MySQL)

1) Levantar la base de datos MySQL con Docker (si usas `docker-compose.yml` provisto):

```bash
# Desde la raíz del proyecto
docker compose up -d
```

El servicio se espera en `localhost:3306` (ver `application.properties`). El contenedor usado en este repo es `mysql:8.0` y las credenciales por defecto usadas son:

- Usuario: `forohub`
- Password: `forohubpass`
- DB: `forohub_db`

2) Construir el proyecto (desde la raíz):

```bash
./mvnw -DskipTests package
```

3) Arrancar la aplicación (jar generado):

```bash
nohup java -jar target/foro-hub-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
# Ver logs:
tail -f app.log
```

También puedes ejecutar con un puerto distinto:

```bash
nohup java -jar target/foro-hub-0.0.1-SNAPSHOT.jar --server.port=9090 > app.log 2>&1 &
```

4) Reiniciar la app después de cambiar `application.properties` para aplicar cambios (credenciales, secret JWT, etc.).

----

## Configuración importante (`src/main/resources/application.properties`)

- `spring.datasource.*` — URL, usuario y contraseña para MySQL.
- `spring.flyway.locations` — por defecto `classpath:db/migration`.
- `spring.security.user.name` / `spring.security.user.password` — credenciales en memoria para desarrollo.
- `jwt.secret` — secreto para firmar JWT (cámbialo por un valor seguro y no lo pongas en VCS en producción).
- `jwt.expiration-ms` — expiración del token en milisegundos.

Ejemplo (dev):
```
spring.security.user.name=admin
spring.security.user.password=adminpass
jwt.secret=changeme-please-change-to-very-secret-key-of-adequate-length
jwt.expiration-ms=3600000
```

Para producción: usa un gestor de secretos y `PasswordEncoder` (BCrypt) y no guardes secretos en texto plano.

----

## API: Endpoints principales

Autenticación
- POST `/auth/login` — recibe JSON `{ "username": "...", "password": "..." }` y devuelve `{ "token": "<JWT>" }`.

Tópicos (Topics)
- POST `/topicos` — crear un tópico. Requiere autenticación (Bearer token) o Basic Auth si está habilitado para compatibilidad.
  - Body: `{ "titulo": "...", "mensaje": "...", "autor": "...", "curso":"..." }`.
  - Respuesta: `201 Created`, body = objeto creado, header `Location: /topicos/{id}`.
- GET `/topicos` — listar tópicos (paginado con `?page=&size=`).
- GET `/topicos/{id}` — obtener detalle (404 si no existe).
- PUT `/topicos/{id}` — actualizar `titulo` y `mensaje`.
- DELETE `/topicos/{id}` — eliminar (204 No Content).

OpenAPI / Swagger
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

> Nota: Swagger puede estar habilitado públicamente en desarrollo; si está protegido, usa un `Authorization: Bearer <token>` o Basic Auth (admin/adminpass).

----

## Ejemplos CURL

Obtener token (login):

```bash
curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"adminpass"}'
# respuesta: { "token": "<JWT>" }
```

Crear un tópico con token:

```bash
TOKEN=<copiar_token>
curl -i -X POST http://localhost:8080/topicos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"titulo":"hola","mensaje":"mensaje","autor":"user","curso":"curso"}'
```

También puedes usar Basic Auth:

```bash
curl -i -u admin:adminpass -X POST http://localhost:8080/topicos -H "Content-Type: application/json" -d '{...}'
```

----

## Manejo de errores y respuestas consistentes

- El proyecto usa `GlobalExceptionHandler` para devolver un JSON consistente (`ErrorResponse`) con campos: `timestamp`, `status`, `error`, `message`, `path` y opcional `fields` en validaciones.
- Se manejan: 400 (validation), 404 (not found), 409 (duplicate title), 500 (internal error).

----

## Buenas prácticas aplicadas

- Arquitectura hexagonal (dominio independiente de frameworks). Adaptadores `in` y `out` para mantener separación de responsabilidades.
- DTOs para entrada/salida en los adaptadores de presentación.
- Repositorio Spring Data JPA detrás de un adaptador que implementa el puerto de salida (port -> adapter).
- Validación con `jakarta.validation` en DTOs y manejo consistente de errores.
- Autenticación JWT para escalabilidad (tokens sin estado).

----

## Tests y validación

- El proyecto incluye configuración para pruebas (dependencias `*-test` en `pom.xml`).
- Recomendado: agregar pruebas unitarias para `TopicService` y tests de integración para los endpoints (con Testcontainers o H2 en memoria).

----

## Siguientes pasos recomendados

- Cambiar `jwt.secret` a un secreto seguro y moverlo a variables de entorno o un gestor de secretos.
- Añadir `PasswordEncoder` y persistir usuarios (registro) para producción.
- Añadir roles/autorities y controles de acceso por recurso.
- Añadir pruebas automatizadas para los flujos de autenticación y CRUD.
- Considerar `refresh tokens` y revocación de tokens si es necesario.

----
