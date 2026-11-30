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

## Despliegue en la nube (Render, plan gratuito)

1. Sube el repositorio a GitHub (ya incluye `backend/render.yaml`).
2. En [render.com](https://render.com) entra con tu cuenta de GitHub y elige **New > Blueprint**; selecciona el repositorio. Render lee `render.yaml`, instala dependencias (`npm install`) y arranca `npm start`.
3. Cuando termine, Render te da una URL como `https://turnofacil-api.onrender.com`. Ábrela en el navegador: `GET /` debe responder `{"status":"ok"}`.
4. En el proyecto Android, edita `gradle.properties` y pon esa URL (con `/` al final):
   `turnofacil.apiUrl=https://turnofacil-api.onrender.com/`
5. Sincroniza Gradle y vuelve a ejecutar la app. En Configuración pulsa **Sincronizar ahora**.

Notas:
- En el plan gratuito el servicio se "duerme" tras 15 min sin uso; la primera petición tarda ~30-50 s. WorkManager reintenta solo.
- El disco del plan gratuito no es persistente: `database.json` se reinicia en cada despliegue. Para conservarlo hace falta un disco persistente (plan de pago de Render) y definir la variable `DATA_DIR=/var/data`. Para la entrega no es indispensable, porque la app usa Room como fuente de verdad.
