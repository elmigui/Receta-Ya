# RecetaYa

Proyecto Java multiservicios para la gestión de recetas médicas de una cadena de farmacias.
El médico emite una receta, el stock se reserva de forma asíncrona (SQS + Lambda) y el
farmacéutico realiza la dispensación.

## Arquitectura

```
Cliente / Postman
      |
      v
Amazon API Gateway (HTTP API, HTTPS)
      |
      v
API Gateway Nginx en EC2 :8080
      |-- auth          (usuarios, roles, login JWT)
      |-- recetas       (recetas, pacientes, sucursales) --publica--> Amazon SQS
      |-- inventario    (medicamentos, stock, reservas) <--Lambda---- SQS
      |-- dispensacion  (dispensaciones)
      \-- PostgreSQL    (base compartida)
```

- Spring Boot 4 + Java 21, Maven.
- Persistencia JPA/Hibernate sobre PostgreSQL.
- Seguridad JWT con roles `ADMIN`, `MEDICO`, `FARMACEUTICO`.
- Reserva asíncrona real: **Recetas → SQS → Lambda Java → Inventario**.
- El `@Scheduled` de Inventario queda como respaldo local si SQS no está configurado.
- Docker Swarm con nodos manager y worker; imágenes publicadas en GHCR.
- CI/CD con GitHub Actions: build, test, push de imágenes, provisión de SQS y despliegue.

## Estructura

```
Receta-Ya/
├── .github/workflows/ci-cd.yml   # Pipeline (debe estar en la raíz del repo)
└── EVAL3/
    ├── microservicios/
    │   ├── auth/            # Autenticación y usuarios
    │   ├── recetas/         # Recetas + productor SQS
    │   ├── inventario/      # Stock + consumidor interno
    │   └── dispensacion/    # Dispensación
    ├── lambda/reserva-consumer/   # Función serverless Java (SQS -> Inventario)
    ├── gateway/nginx.conf         # API Gateway interno
    ├── scripts/                   # Swarm, AWS, Lambda y pruebas
    ├── docker-compose.yml         # Ejecución local
    └── docker-stack.yml           # Despliegue en Docker Swarm
```

## Requisitos

- Docker Desktop (local) o Docker en EC2.
- Postman o curl.
- Cuenta AWS Academy (us-east-1) para SQS, Lambda y API Gateway.
- GitHub con el repositorio `elmigui/Receta-Ya`.

## 1. Ejecución local con Docker Compose

1. Copiar variables de entorno:

   ```powershell
   copy .env.example .env
   ```

2. Editar `.env` y definir al menos `POSTGRES_PASSWORD` y `JWT_SECRET`.

3. Construir y levantar:

   ```powershell
   docker compose up -d --build
   docker compose ps
   ```

4. Verificar:

   ```powershell
   curl http://localhost:8080/
   curl http://localhost:8080/actuator/health
   ```

   El primer `curl` responde `RecetaYa API Gateway`; el segundo `{"status":"UP"}`.

Los microservicios **no** se exponen directamente; todo entra por el gateway Nginx en `8080`.
PostgreSQL se publica en `localhost:5433` solo para administración.

### Credenciales de laboratorio

| Uso | Usuario | Contraseña |
|---|---|---|
| Login API (`POST /auth/login`) | `admin` | `1234` (`DEMO_PASSWORD`) |
| PostgreSQL | `recetaya` | `RecetaYa123!` (`POSTGRES_PASSWORD`) |

`admin` tiene rol `ADMIN`. Los usuarios `MEDICO` y `FARMACEUTICO` se crean con
`POST /api/v1/usuarios` y luego se autentican con `POST /auth/login`.

## 2. Endpoints principales

Todos se invocan sobre el gateway (`http://localhost:8080` o la URL de API Gateway).

| Método | Ruta | Rol |
|---|---|---|
| POST | `/auth/login` | público |
| GET | `/api/publico/estado` | público |
| GET/POST | `/api/v1/usuarios` | ADMIN |
| GET/PUT/DELETE | `/api/v1/usuarios/{id}` | ADMIN |
| GET | `/api/v1/roles` | autenticado |
| GET | `/api/v1/recetas`, `/api/v1/recetas/{id}` | autenticado |
| POST/PUT/DELETE | `/api/v1/recetas` | MEDICO o ADMIN |
| CRUD | `/api/v1/pacientes` | lectura autenticado; escritura MEDICO/ADMIN |
| CRUD | `/api/v1/sucursales` | lectura autenticado; escritura MEDICO/ADMIN |
| GET | `/api/v1/medicamentos`, `/api/v1/inventarios` | autenticado |
| POST/PUT/DELETE | `/api/v1/medicamentos`, `/api/v1/inventarios` | FARMACEUTICO o ADMIN |
| GET | `/api/v1/reservas`, `/pendientes`, `/procesadas`, `/fallidas` | autenticado |
| POST | `/api/v1/reservas/procesar` | interno (Lambda) |
| GET/POST/PUT | `/api/v1/dispensaciones` | FARMACEUTICO o ADMIN |
| DELETE | `/api/v1/dispensaciones/{id}` | ADMIN |

Flujo: receta `PENDIENTE_RESERVA` → reserva `PENDIENTE` → SQS → Lambda → reserva
`PROCESADA` y receta `RESERVADA` → dispensación → receta `DISPENSADA`.

## 3. Prueba E2E local

1. Importar `postman/RecetaYa.postman_collection.json` y
   `postman/RecetaYa.postman_environment.json`.
2. Seleccionar el environment `RecetaYa - API Gateway (8080)`.
3. Ejecutar la carpeta **0. Preparacion y estado**.
4. Ejecutar **1. Auth y Usuarios**, **2. Recetas**, **3. Inventario** y **4. Dispensacion**.
5. Ejecutar **5. Flujo E2E (ordenado)** con el Collection Runner.

Si SQS no está configurado, la solicitud "Esperar 12s" permite que el `@Scheduled`
de Inventario procese la reserva. Si SQS está configurado, la Lambda la procesa antes.

## 4. Docker Swarm

### 4.1 Crear el cluster

En la EC2 manager:

```bash
chmod +x scripts/*.sh
./scripts/swarm-init.sh
```

El script imprime el comando `docker swarm join` con el token. En la EC2 worker:

```bash
./scripts/swarm-join.sh <IP_PRIVADA_MANAGER> <TOKEN_WORKER>
```

Verificar desde el manager:

```bash
docker node ls
```

Deben aparecer un nodo `Leader` y un nodo `Ready`.

### 4.2 Puertos del Security Group

Entre las dos EC2 (origen = Security Group, no `0.0.0.0/0`):

- `2377/tcp`
- `7946/tcp` y `7946/udp`
- `4789/udp`

Público: `8080/tcp` para el gateway (y `22/tcp` para administración).

### 4.3 Publicar imágenes en GHCR

El pipeline lo hace automáticamente. Para hacerlo a mano desde el manager:

```bash
echo "$GHCR_TOKEN" | docker login ghcr.io -u elmigui --password-stdin

for s in auth recetas inventario dispensacion; do
  docker build -t ghcr.io/elmigui/receta-ya-$s:latest ./microservicios/$s
  docker push ghcr.io/elmigui/receta-ya-$s:latest
done
```

En GitHub: **Packages** → cada imagen → **Package settings** → **Change visibility** → **Public**.
Así los nodos pueden descargarlas sin credenciales.

### 4.4 Desplegar

```bash
cp .env.example .env   # definir POSTGRES_PASSWORD, JWT_SECRET, SQS_QUEUE_URL
./scripts/deploy-stack.sh
docker service ls
```

El stack fija PostgreSQL en el manager para conservar el volumen. Los demás servicios
pueden ejecutarse en manager o worker.

El pipeline despliega con `IMAGE_TAG=<SHA del commit>` para forzar la descarga de la
imagen exacta. Manualmente puedes usar `export IMAGE_TAG=latest` o dejar el valor por
defecto `latest`.

### 4.5 Escalar réplicas

```bash
./scripts/scale-demo.sh 3 2
```

Equivale a:

```bash
docker service scale recetaya_recetas=3 recetaya_inventario=2
docker service ls
docker service ps recetaya_recetas
```

## 5. CI/CD con GitHub Actions

Archivo: `.github/workflows/ci-cd.yml`.

### Etapas

1. **test**: matrix de los 4 microservicios con PostgreSQL de servicio; ejecuta
   `./mvnw verify`.
2. **images**: construye y publica las 4 imágenes en GHCR (`latest` y SHA del commit).
3. **provision**: en el runner self-hosted de la EC2 ejecuta `scripts/provision-aws.sh`
   y crea/obtiene la cola SQS.
4. **deploy**: en el runner self-hosted ejecuta `docker stack deploy` y valida el gateway.

### Secrets del repositorio

Configurar en **Settings → Secrets and variables → Actions**:

| Secret | Ejemplo |
|---|---|
| `POSTGRES_PASSWORD` | `RecetaYa123!` |
| `JWT_SECRET` | Base64 de 32 bytes |
| `DEMO_PASSWORD` | `1234` |
| `SQS_QUEUE_URL` | opcional, fallback si `provision` falla |

### Runner self-hosted en la EC2 manager

1. GitHub → **Settings → Actions → Runners → New self-hosted runner** (Linux x64).
2. Ejecutar los comandos que entrega GitHub en la EC2.
3. Registrar con la etiqueta **`recetaya`**:

   ```bash
   ./config.sh --url https://github.com/elmigui/Receta-Ya \
     --token TOKEN_TEMPORAL --name recetaya-manager --labels recetaya
   sudo ./svc.sh install ec2-user
   sudo ./svc.sh start
   ```

4. Verificar que el runner aparezca `Idle`.
5. Hacer `git push` a `main` y revisar la pestaña **Actions**.

La EC2 debe tener Docker, Docker Compose, AWS CLI y permisos de instancia para SQS
(`LabRole` o `LabInstanceProfile`).

## 6. SQS + Lambda Java + CloudWatch

### 6.1 Crear la cola

```bash
chmod +x scripts/provision-aws.sh
./scripts/provision-aws.sh
```

Salida esperada:

```
SQS_QUEUE_URL=https://sqs.us-east-1.amazonaws.com/079258868268/recetaya-reservas
SQS_QUEUE_ARN=arn:aws:sqs:us-east-1:079258868268:recetaya-reservas
```

Guardar `SQS_QUEUE_URL` en `.env` del manager y en el secret `SQS_QUEUE_URL`.

### 6.2 Desplegar la Lambda

```bash
INVENTARIO_URL=http://IP_PUBLICA_EC2:8080 ./scripts/deploy-lambda.sh
```

El script:

- compila `lambda/reserva-consumer` con Maven;
- crea o actualiza la función `recetaya-reserva-consumer` (runtime `java21`);
- usa `LabRole` por defecto;
- configura `INVENTARIO_URL`;
- crea el trigger SQS con batch size 1.

### 6.3 Probar el flujo

1. Emitir una receta por el gateway:

   ```bash
   curl -X POST http://localhost:8080/api/v1/recetas \
     -H "Authorization: Bearer $TOKEN" \
     -H "Content-Type: application/json" \
     -d '{"idPaciente":1,"idSucursal":1,"idMedico":1,"observacion":"prueba","detalles":[{"medicamentoId":1,"cantidad":1}]}'
   ```

2. Ver el mensaje en SQS (consola o CLI).
3. Ver el log de Lambda en CloudWatch:

   ```bash
   aws logs tail /aws/lambda/recetaya-reserva-consumer --since 10m --follow
   ```

   Debe aparecer `SQS->Inventario messageId=... recetaId=... status=200`.

4. Verificar que la receta quedó `RESERVADA`:

   ```bash
   curl -s http://localhost:8080/api/v1/recetas/1 -H "Authorization: Bearer $TOKEN"
   ```

### 6.4 Respaldo local

Si `SQS_QUEUE_URL` está vacío o AWS no está disponible, Recetas guarda la receta y el
`@Scheduled` de Inventario procesa la reserva cada 10 segundos. El flujo no se rompe.

## 7. Amazon API Gateway

Con la EC2 y el gateway Nginx funcionando:

```bash
chmod +x scripts/create-api-gateway.sh
./scripts/create-api-gateway.sh IP_PUBLICA_EC2
```

Salida:

```
API_ID=xxxxxxxx
INVOKE_URL=https://xxxxxxxx.execute-api.us-east-1.amazonaws.com
```

Rutas creadas:

- `ANY /{proxy+}` → `http://IP_EC2:8080/{proxy}` (login, usuarios, recetas, etc.)
- `ANY /` → `http://IP_EC2:8080/`

Probar:

```bash
curl -i https://xxxxxxxx.execute-api.us-east-1.amazonaws.com/
curl -X POST https://xxxxxxxx.execute-api.us-east-1.amazonaws.com/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"1234"}'
```

Para la demo, usar la `INVOKE_URL` como `baseUrl` en Postman. Así el cliente externo
solo conoce Amazon API Gateway y no la IP de la EC2.

## 8. Evidencia para la evaluación

| IE | Dónde se evidencia |
|---|---|
| IE1 | Dockerfiles multi-stage, usuario no root, sin secretos embebidos, JVM opts |
| IE2 | `docker compose up -d --build` y endpoints por `localhost:8080` |
| IE3 | `docker-stack.yml` desplegado con `docker stack deploy` |
| IE4/IE6 | `.github/workflows/ci-cd.yml` (test, images, deploy) |
| IE5 | Job `provision` + `scripts/provision-aws.sh` (SQS) |
| IE7 | `swarm-init.sh`, `swarm-join.sh`, `docker node ls` |
| IE8 | `docker service scale recetaya_recetas=3` y `docker service ps` |
| IE9 | Decisiones: réplicas, `start-first`, límites de recursos, Postgres fijo en manager, imágenes inmutables por SHA |
| IE10/IE13 | `lambda/reserva-consumer` + `scripts/deploy-lambda.sh` |
| IE11/IE14 | Cola `recetaya-reservas`, productor en Recetas y consumidor Lambda; logs con `messageId` |
| IE12 | `scripts/create-api-gateway.sh` y pruebas por `INVOKE_URL` |
| IE15 | Flujo E2E completo por API Gateway |
| IE16/IE17 | Guion del video, orden y audio |

### Guion sugerido del video (6–8 min)

1. **0:00–0:40** Presentación del caso y arquitectura.
2. **0:40–1:40** `docker compose up`, contenedores y endpoints (IE2).
3. **1:40–2:40** `docker node ls`, `docker stack deploy`, servicios (IE3, IE7).
4. **2:40–3:30** `docker service scale`, réplicas y justificación (IE8, IE9).
5. **3:30–4:30** Pipeline en Actions: commit, test, imágenes, deploy (IE4, IE5, IE6).
6. **4:30–5:30** SQS: mensaje, trigger y log de Lambda en CloudWatch (IE10, IE11, IE13, IE14).
7. **5:30–6:30** API Gateway: `INVOKE_URL`, login y receta (IE12).
8. **6:30–7:30** E2E: receta → reserva → dispensación → stock actualizado (IE15).
9. **7:30–8:00** Cierre técnico.

## 9. Compilar sin Docker

Cada microservicio tiene su wrapper:

```powershell
cd microservicios\auth
.\mvnw.cmd clean package
```

Los tests de `auth` necesitan PostgreSQL en `localhost:5433`. Si no está levantado:

```powershell
.\mvnw.cmd clean package -DskipTests
```

Para los demás cambiar la carpeta (`recetas`, `inventario`, `dispensacion`); el JAR
generado se llama igual que cada servicio.

La Lambda se compila con el wrapper de Recetas:

```powershell
microservicios\recetas\mvnw.cmd -f lambda\reserva-consumer\pom.xml clean package
```

## 10. Problemas frecuentes

- **Falta `.env`**: Docker Compose falla porque `POSTGRES_PASSWORD` es obligatoria.
- **Puerto 8080 ocupado**: detener el proceso o contenedor que lo use.
- **401**: falta el token o expiró (1 hora); volver a hacer login.
- **403**: el usuario no tiene el rol necesario.
- **La receta sigue `PENDIENTE_RESERVA`**: revisar SQS/Lambda o esperar hasta 10 segundos
  al procesador de respaldo.
- **Swarm no descarga imágenes**: verificar que los paquetes GHCR sean públicos o hacer
  `docker login ghcr.io` y desplegar con `--with-registry-auth`.
- **Pipeline en cola**: revisar que la EC2 esté encendida y el runner `Idle`.
- **`create-api-gateway.sh` con AccessDenied**: el laboratorio no permite API Gateway;
  documentar Nginx como gateway y continuar con el resto.
- **`mvn clean package` falla en tests**: PostgreSQL no está levantado en `localhost:5433`.
- **Recetas no publica en SQS desde el contenedor**: verificar que la EC2 tenga un
  instance profile con permisos SQS y que el contenedor alcance el metadata de EC2.
  Como alternativa de laboratorio, exportar `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`
  y `AWS_SESSION_TOKEN` antes de `docker stack deploy`.
