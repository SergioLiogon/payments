# Payments API

API REST para dar de alta pagos, consultar su estatus y cambiarlo, notificando cada cambio a RabbitMQ para que tareas independientes (notificación, auditoría) reaccionen de forma desacoplada.

## Stack

- Java 17
- Spring Boot 4.1.0
- MongoDB
- RabbitMQ
- JUnit 5 + Mockito + MockMvc
- Docker / Docker Compose

## Cómo levantar todo con Docker (recomendado)

Levanta la app junto con Mongo y RabbitMQ, todo en contenedores:

```bash
docker compose -f docker-compose.deploy.yml up --build
```

- API: http://localhost:8080
- RabbitMQ management: http://localhost:15672 (usuario `myuser`, password `secret`)
- MongoDB: `localhost:27017` (usuario `root`, password `secret`, base `payments`)

Para bajar todo:

```bash
docker compose -f docker-compose.deploy.yml down
```

## Cómo correr en modo desarrollo (sin Docker para la app)

Requiere Docker solo para las dependencias (Mongo/RabbitMQ) — la app corre directo con Gradle y se conecta a los contenedores automáticamente.

```bash
./gradlew bootRun
```

Este modo usa `compose.yaml` (distinto del `docker-compose.deploy.yml` de despliegue) a través de `spring-boot-docker-compose`, que levanta y detecta los contenedores de Mongo/RabbitMQ solo.

## Tests

```bash
./gradlew test
```

## Endpoints

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/api/v1/payment` | Crear un pago |
| `GET` | `/api/v1/payment?page=0&size=10` | Listar pagos (paginado) |
| `GET` | `/api/v1/payment/{id}` | Consultar un pago por id |
| `PATCH` | `/api/v1/payment/{id}` | Cambiar el estatus de un pago |

## Documentación adicional

- [`docs/payment-schema.json`](docs/payment-schema.json) — JSON Schema del documento `Payment` en MongoDB.
- [`docs/rabbitmq.md`](docs/rabbitmq.md) — Diseño de exchange, colas, routing key y formato del mensaje de RabbitMQ.
- [`docs/Payment.postman_collection.json`](docs/Payment.postman_collection.json) — Colección de Postman con los 4 endpoints, ejemplos de éxito/error, y variables (`API_URL`, `paymentId`) para correr la colección completa de un jalón.

## Configuración

La conexión a Mongo/RabbitMQ y los nombres de exchange/colas están externalizados en `application.yaml`, sobreescribibles por variable de entorno:

| Variable | Default | Descripción |
|---|---|---|
| `MONGO_URI` | `mongodb://root:secret@localhost:27017/payments?authSource=admin` | Conexión completa a MongoDB |
| `RABBITMQ_HOST` | `localhost` | Host de RabbitMQ |
| `RABBITMQ_PORT` | `5672` | Puerto de RabbitMQ |
| `RABBITMQ_USERNAME` | `myuser` | Usuario de RabbitMQ |
| `RABBITMQ_PASSWORD` | `secret` | Password de RabbitMQ |
| `RABBITMQ_EXCHANGE` | `payment.events` | Exchange de eventos de pago |
| `RABBITMQ_ROUTING_KEY` | `payment.status.changed` | Routing key del evento de cambio de estatus |
| `RABBITMQ_NOTIFICATION_QUEUE` | `payment.notification.queue` | Cola del consumer de notificaciones |
| `RABBITMQ_AUDIT_QUEUE` | `payment.audit.queue` | Cola del consumer de auditoría |
