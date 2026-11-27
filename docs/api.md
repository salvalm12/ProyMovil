# Especificación de la API REST — TurnoFácil

La API REST utiliza formato JSON con nombres de clave en `snake_case` e intercambio seguro sobre HTTPS.

## Endpoints

| Método | Ruta | Descripción | Código de Respuesta |
| :--- | :--- | :--- | :--- |
| `GET` | `/services` | Obtiene el catálogo de servicios activos | `200 OK` |
| `POST` | `/services` | Crea un nuevo servicio | `201 Created` |
| `PUT` | `/services/{id}` | Actualiza un servicio | `200 OK`, `404 Not Found` |
| `DELETE` | `/services/{id}` | Baja lógica del servicio (`active: false`) | `204 No Content` |
| `GET` | `/appointments?date=yyyy-MM-dd` | Lista citas por fecha | `200 OK` |
| `GET` | `/appointments/{id}` | Obtiene el detalle de una cita | `200 OK`, `404 Not Found` |
| `POST` | `/appointments` | Agenda cita (valida conflicto de horario) | `201 Created`, `409 Conflict` |
| `PUT` | `/appointments/{id}` | Reprograma una cita | `200 OK`, `409 Conflict` |
| `PATCH` | `/appointments/{id}/status` | Actualiza estado (`CONFIRMED`, `CANCELED`) | `200 OK` |
| `GET` | `/sync?since={epochMs}` | Obtiene cambios remotos desde `epochMs` y `server_time` | `200 OK` |
