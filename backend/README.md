# Servidor Backend REST — TurnoFácil

API REST propia para la sincronización remota de servicios y citas de TurnoFácil sobre HTTPS.

## Instalación y Ejecución

```bash
cd backend
npm install
npm start
```

El servidor escucha por defecto en el puerto `3000`.

## Endpoints Implementados

1. `GET /services`: Lista servicios activos.
2. `POST /services`: Crea un nuevo servicio.
3. `PUT /services/:id`: Edita un servicio.
4. `DELETE /services/:id`: Marca baja lógica (`active: false`).
5. `GET /appointments?date=yyyy-MM-dd`: Filtra citas por fecha.
6. `GET /appointments/:id`: Consulta una cita específica.
7. `POST /appointments`: Registra cita (devuelve 409 si el horario está ocupado).
8. `PUT /appointments/:id`: Reprograma cita (devuelve 409 si el horario objetivo está ocupado).
9. `PATCH /appointments/:id/status`: Cambia estado (`CONFIRMED`, `CANCELED`).
10. `GET /sync?since=epochMs`: Devuelve los deltas y `server_time`.
