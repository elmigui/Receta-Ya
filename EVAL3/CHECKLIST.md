# Checklist de entrega EP3 (hoy)

## 0. Subir el repositorio (primero)

El repositorio queda con `.github/` en la raíz y el proyecto dentro de `EVAL3/`.

Ejecutar en `C:\Users\migui\Desktop\JAVA-RESP\RecetaYa`:

```powershell
git init
git remote add origin https://github.com/elmigui/Receta-Ya.git
git add .
git commit -m "EP3: Docker, Swarm, CI/CD, SQS y Lambda"
git branch -M main
git push -u origin main
```

Verificar que `.env` **no** se subió (está en `.gitignore`).

## 1. Secrets en GitHub

Settings → Secrets and variables → Actions:

- `POSTGRES_PASSWORD` = `RecetaYa123!`
- `JWT_SECRET` = el valor de tu `.env`
- `DEMO_PASSWORD` = `1234`
- `SQS_QUEUE_URL` = (se llena después del paso 4; opcional)

## 2. EC2 manager (t3.large)

Conectarse por EC2 Instance Connect y ejecutar:

```bash
sudo dnf install -y git docker
sudo systemctl enable --now docker
sudo usermod -aG docker ec2-user
sudo install -d -m 0755 /usr/local/lib/docker/cli-plugins
sudo curl -fsSL https://github.com/docker/compose/releases/latest/download/docker-compose-linux-x86_64 \
  -o /usr/local/lib/docker/cli-plugins/docker-compose
sudo chmod 0755 /usr/local/lib/docker/cli-plugins/docker-compose
exit
```

Reconectar y verificar:

```bash
docker --version
docker compose version
git clone https://github.com/elmigui/Receta-Ya.git
cd Receta-Ya/EVAL3
cp .env.example .env
nano .env
./scripts/swarm-init.sh
```

Guardar el comando `docker swarm join` que imprime el script.

## 3. EC2 worker (t3.micro)

Mismo Security Group y misma VPC. Instalar Docker igual que el manager y luego:

```bash
cd Receta-Ya/EVAL3
./scripts/swarm-join.sh <IP_PRIVADA_MANAGER> "<TOKEN_WORKER>"
```

En el manager:

```bash
docker node ls
```

Deben aparecer 2 nodos: `Leader` y `Ready`.

## 4. Security Group

Entre las dos EC2 (origen = Security Group):

- `2377/tcp`
- `7946/tcp`
- `7946/udp`
- `4789/udp`

Público: `8080/tcp` (y `22/tcp`).

## 5. SQS, Lambda y API Gateway

En el manager, dentro del repo:

```bash
chmod +x scripts/*.sh
./scripts/provision-aws.sh
```

Copiar `SQS_QUEUE_URL` al `.env` y al secret de GitHub.

```bash
INVENTARIO_URL=http://IP_PUBLICA_MANAGER:8080 ./scripts/deploy-lambda.sh
./scripts/create-api-gateway.sh IP_PUBLICA_MANAGER
```

Guardar la `INVOKE_URL` para el video y Postman.

## 6. Runner self-hosted

GitHub → Settings → Actions → Runners → New self-hosted runner → Linux x64.
En el manager, ejecutar los comandos de GitHub y registrar con etiqueta `recetaya`:

```bash
./config.sh --url https://github.com/elmigui/Receta-Ya \
  --token TOKEN_TEMPORAL --name recetaya-manager --labels recetaya
sudo ./svc.sh install ec2-user
sudo ./svc.sh start
```

## 7. Desplegar

```bash
cd ~/Receta-Ya/EVAL3
./scripts/deploy-stack.sh
docker service ls
curl http://localhost:8080/
```

O hacer un `git push` y ver el pipeline en Actions. El job `deploy` hace el stack deploy.

## 8. Escalar para el video

```bash
docker service scale recetaya_recetas=3 recetaya_inventario=2
docker service ls
docker service ps recetaya_recetas
```

## 9. Probar E2E

1. `curl http://localhost:8080/`
2. Login en `/auth/login` con `admin` / `1234`.
3. Crear/emitir receta.
4. Ver mensaje en SQS y log de Lambda en CloudWatch.
5. Ver receta en estado `RESERVADA`.
6. Dispensar con usuario `FARMACEUTICO`.
7. Ver stock actualizado.

## 10. Video (6–8 min)

Seguir el guion de la sección 8 del `README.md`. Grabar en este orden:
Compose local → Swarm → escalado → pipeline → SQS/Lambda → API Gateway → E2E.

## Si algo falla

- **GHCR privado:** Packages → imagen → Change visibility → Public.
- **Pipeline en cola:** EC2 encendida y runner `Idle`.
- **API Gateway AccessDenied:** usar Nginx y documentar; continuar con el resto.
- **Lambda AccessDenied:** revisar `LabRole` o usar la consola; documentar.
- **Swarm sin worker:** continuar con 1 nodo y escalar; perderás parte de IE7.
