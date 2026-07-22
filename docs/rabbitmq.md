# Mensajería con RabbitMQ

## Objetivo

Cuando el estatus de un pago cambia exitosamente (`PATCH /api/v1/payment/{id}`), la aplicación publica un evento a RabbitMQ. El evento puede ser consumido por múltiples tareas independientes, sin acoplar el flujo HTTP a lo que cada una haga.

## Exchange

| Propiedad | Valor |
|---|---|
| Nombre | `payment.events` |
| Tipo | `topic` |
| Durable | sí |

Se eligió un exchange de tipo **topic** (en vez de fanout) porque, aunque hoy todos los consumers reciben el mismo evento, permite en el futuro que un consumer se suscriba solo a un subconjunto de eventos (ej. `payment.status.paid`) sin tener que cambiar el publisher ni la infraestructura existente — solo agregar un binding con un patrón más específico.

## Routing key

`payment.status.changed`

## Colas y bindings

| Cola | Binding (routing key) | Consumer | Tarea |
|---|---|---|---|
| `payment.notification.queue` | `payment.status.changed` | `NotificationConsumer` | Simula el envío de una notificación al destinatario del pago |
| `payment.audit.queue` | `payment.status.changed` | `AuditConsumer` | Simula el registro de un log de auditoría del cambio de estatus |

Ambas colas están bindeadas a la misma routing key sobre el mismo exchange, así que cada una recibe **su propia copia** del mensaje — son consumers completamente independientes entre sí; si uno falla, no afecta al otro.

## Formato del mensaje

El publisher serializa el pago actualizado (forma de `PaymentResponse`) como JSON. Ejemplo:

```json
{
  "id": "6a5f0ce5adf88cd803641317",
  "concept": "Servicio de consultoria",
  "description": "Pago mensual",
  "quantity": 1,
  "totalAmount": 150.00,
  "origin": "Sergio",
  "destinatary": "Proveedor X",
  "paymentStatus": "PROCESSING",
  "created": "2026-07-20T23:08:37.164"
}
```

## Cuándo se publica

El mensaje se publica **después** de que el nuevo estatus ya fue guardado exitosamente en MongoDB (no antes) — RabbitMQ se usa como un mecanismo de notificación de un hecho que ya ocurrió, no como el mecanismo que ejecuta el cambio. Si el guardado falla (ej. por conflicto de concurrencia, ver `@Version` en `Payment`), no se publica ningún mensaje.

## Configuración

El exchange, la routing key y los nombres de las colas están externalizados en `application.yaml` bajo el prefijo `rabbitmq`, cada uno sobreescribible por variable de entorno (`RABBITMQ_EXCHANGE`, `RABBITMQ_ROUTING_KEY`, `RABBITMQ_NOTIFICATION_QUEUE`, `RABBITMQ_AUDIT_QUEUE`) — ver `RabbitMqProperties`.

## Diagrama de flujo

```
PATCH /payment/{id}
        │
        ▼
  PaymentService.updatePayment()
        │
        ├─► guarda nuevo estatus en MongoDB
        │
        └─► publica evento ─► exchange "payment.events" (topic)
                                       │  routing key: payment.status.changed
                     ┌─────────────────┴─────────────────┐
                     ▼                                    ▼
        payment.notification.queue              payment.audit.queue
                     │                                    │
                     ▼                                    ▼
        NotificationConsumer                      AuditConsumer
        (simula notificación)                     (simula auditoría)
```
