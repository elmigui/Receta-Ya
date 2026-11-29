# RecetaYa

Proyecto Java multiservicios para la gestión de recetas médicas de una cadena de farmacias.
El médico emite una receta, el stock se reserva de forma asíncrona y el farmacéutico realiza la dispensación.

## Arquitectura

```
Cliente (Postman) -> API Gateway (Nginx :8080)
                        |-- auth          (usuarios, roles, login JWT)
                        |-- recetas       (recetas, pacientes, sucursales, reservas)
                        |-- inventario    (medicamentos, inventario, reservas)
                        |-- dispensacion  (dispensaciones)
                        \-- PostgreSQL    (base de datos compartida)
```

- Spring Boot 4 + Java 21, Maven.
- Persistencia con JPA/Hibernate sobre PostgreSQL.
- Seguridad con JWT: `ADMIN`, `MEDICO`, `FARMACEUTICO`.
- La reserva de stock se procesa cada 10 segundos con un `@Scheduled` que simula
  Amazon SQS + AWS Lambda en un entorno local (sin AWS real).
- Flujo: receta `PENDIENTE_RESERVA` -> reserva `PENDIENTE` -> `RESERVADA` -> dispensación -> receta `DISPENSADA`.

## Requisitos

- Docker Desktop iniciado.
- Postman o Bruno.
- Java 21 con `JAVA_HOME` configurado, solo si se quiere compilar con Maven fuera de Docker
  (el wrapper viene incluido; sin Java se puede usar la alternativa con Docker de más abajo).

## Levantar el proyecto

1. Copiar el archivo de variables de entorno:

   ```powershell
   copy .env.example .env
   ```

   Editar `.env` si se desea cambiar la contraseña de PostgreSQL o el secreto JWT.

2. Construir y levantar los 6 contenedores (PostgreSQL, 4 microservicios y gateway):

   ```powershell
   docker compose up -d --build
   docker compose ps
   ```

3. Verificar el gateway:

   ```powershell
   curl http://localhost:8080/
   ```

   Debe responder `RecetaYa API Gateway`.

La primera construcción descarga dependencias de Maven y puede tardar varios minutos.

## Puertos

| Componente | Desde el host |
|---|---|
| API Gateway (Nginx) | `http://localhost:8080` |
| PostgreSQL | `localhost:5433` (base `recetaya`) |

Los microservicios no están expuestos directamente; todo el tráfico entra por el gateway.
Solo al ejecutar un servicio con Maven en el equipo (sin Docker) usan `8081`, `8083`, `8084` y `8085`.

## Credenciales de laboratorio

| Uso | Usuario | Contraseña |
|---|---|---|
| Login API (`POST /auth/login`) | `admin` | `1234` (`DEMO_PASSWORD`) |
| PostgreSQL | `recetaya` | `RecetaYa123!` (`POSTGRES_PASSWORD`) |

`admin` tiene el rol `ADMIN`. Los usuarios `MEDICO` y `FARMACEUTICO` se crean con
`POST /api/v1/usuarios` y luego se autentican con `POST /auth/login`.

## Endpoints principales

Todos los endpoints se invocan sobre `http://localhost:8080`.

| Método | Ruta | Rol requerido |
|---|---|---|
| POST | `/auth/login` | público |
| GET | `/api/publico/estado` | público |
| GET/POST | `/api/v1/usuarios` | ADMIN |
| GET/PUT/DELETE | `/api/v1/usuarios/{id}` | ADMIN |
| GET | `/api/v1/roles` | autenticado |
| GET | `/api/v1/recetas`, `/api/v1/recetas/{id}` | autenticado |
| POST/PUT/DELETE | `/api/v1/recetas` | MEDICO o ADMIN |
| CRUD | `/api/v1/pacientes` | lectura autenticado, escritura MEDICO/ADMIN |
| CRUD | `/api/v1/sucursales` | lectura autenticado, escritura MEDICO/ADMIN |
| GET | `/api/v1/medicamentos`, `/api/v1/inventarios` | autenticado |
| POST/PUT/DELETE | `/api/v1/medicamentos`, `/api/v1/inventarios` | FARMACEUTICO o ADMIN |
| GET | `/api/v1/reservas`, `/pendientes`, `/procesadas`, `/fallidas` | autenticado |
| GET/POST/PUT | `/api/v1/dispensaciones` | FARMACEUTICO o ADMIN |
| DELETE | `/api/v1/dispensaciones/{id}` | ADMIN |

Códigos de respuesta usados: `200` OK, `201` creado, `204` eliminado,
`400` datos inválidos, `401` sin token o token inválido, `403` sin rol,
`404` no existe, `409` conflicto (duplicado o estado incompatible).

## Probar con Postman

1. Importar `postman/RecetaYa.postman_collection.json`.
2. Importar `postman/RecetaYa.postman_environment.json`.
3. Seleccionar el environment **RecetaYa - API Gateway (8080)**.
4. Ejecutar la carpeta **0. Preparacion y estado** para inicializar variables y verificar los servicios.
5. Ejecutar las carpetas **1. Auth y Usuarios**, **2. Recetas**, **3. Inventario** y **4. Dispensacion**.
6. Ejecutar **5. Flujo E2E (ordenado)** con el Collection Runner. La solicitud
   "Esperar 12s" es necesaria porque la reserva se procesa de forma asíncrona.

Si se ejecuta la colección completa, el login guarda el token automáticamente y las
siguientes solicitudes lo reutilizan.

## Probar con Bruno

La colección de Bruno está en la carpeta `bruno/`:

1. Abrir Bruno y usar **Open Collection** sobre `bruno/RecetaYa`.
2. Elegir el environment **API Gateway (8080)**.
3. Ejecutar las carpetas en orden: **0. Preparacion y estado**, **1. Auth y Usuarios**,
   **2. Recetas**, **3. Inventario**, **4. Dispensacion** y **5. Flujo E2E (ordenado)**.

Las rutas son las mismas que las de Postman y también pasan por `http://localhost:8080`.

## Compilar con Maven

Cada microservicio es un proyecto Maven independiente con su propio wrapper.

Requiere Java 21 instalado y `JAVA_HOME` configurado. Sin Java, usar la alternativa con Docker.

```powershell
cd microservicios\auth
.\mvnw.cmd clean package
```

El comando compila, ejecuta los tests y genera el JAR en `target\`:

| Servicio | JAR generado |
|---|---|
| `auth` | `target\RecetaYa.jar` |
| `recetas` | `target\recetas.jar` |
| `inventario` | `target\inventario.jar` |
| `dispensacion` | `target\dispensacion.jar` |

Solo `auth` incluye un test automático (`contextLoads`) y necesita PostgreSQL disponible en
`localhost:5433`. Levantar antes `docker compose up -d`; si la base no está arriba, usar
`.\mvnw.cmd clean package -DskipTests`.

Para los demás servicios cambiar la carpeta (`recetas`, `inventario`, `dispensacion`).

### Alternativa sin Java instalado

Compila dentro de un contenedor Maven y deja el JAR en el `target\` del proyecto. Con la base
levantada, también ejecuta los tests:

```powershell
docker run --rm --network recetaya_default -e DB_URL=jdbc:postgresql://postgres:5432/recetaya -e DB_USER=recetaya -e DB_PASSWORD=RecetaYa123! -v "${PWD}:/app" -v "$env:USERPROFILE\.m2:/root/.m2" -w /app maven:3.9-eclipse-temurin-21 mvn -B clean package
```

Si la base no está levantada, agregar `-DskipTests` al final.

## Base de datos

Las tablas son creadas por Hibernate (`spring.jpa.hibernate.ddl-auto=update`) al iniciar
los servicios. Todos comparten la misma base `recetaya`.

Inspeccionar desde terminal:

```powershell
docker exec -it recetaya-postgres psql -U recetaya -d recetaya -c "\dt"
docker exec -it recetaya-postgres psql -U recetaya -d recetaya -c "select id, estado, codigo from recetas;"
```

También se puede usar DBeaver: host `localhost`, puerto `5433`, base `recetaya`,
usuario `recetaya`, contraseña `RecetaYa123!`.

## Detener

```powershell
docker compose down
```

El volumen conserva los datos. Para borrar también la base:

```powershell
docker compose down -v
```

## Problemas frecuentes

- **Falta `.env`**: Docker Compose falla porque `POSTGRES_PASSWORD` es obligatoria.
- **Puerto 8080 ocupado**: detener el proceso o contenedor que lo use.
- **401**: falta el token o expiró (dura 1 hora); volver a hacer login.
- **403**: el usuario no tiene el rol necesario para esa operación.
- **La receta sigue `PENDIENTE_RESERVA`**: esperar hasta 10 segundos al procesador de reservas.
- **`mvn clean package` falla en tests**: PostgreSQL no está levantado en `localhost:5433`.
- **`java` o `JAVA_HOME` no reconocido**: instalar JDK 21 o compilar con la alternativa Docker
  del apartado "Compilar con Maven".
- **`docker exec -it ... psql` falla**: la terminal no es interactiva; usar la misma orden en
  PowerShell o quitar `-it`.
