# Consolidado de Requerimientos y Arquitectura — TurnoFácil

## Requerimientos Funcionales (RF)
- **RF1 (Servicios)**: Visualización de servicios activos, precios y duración.
- **RF2 (Agendar cita)**: Elección de servicio, adicionales, tipo de atención (local/domicilio), fecha y hora en horario comercial.
- **RF3 (Validación de disponibilidad)**: Rechazo de citas con horario traslapado (`SLOT_TAKEN`).
- **RF4 (Agenda del día)**: Lista ordenada por hora con filtro de estado (Pendiente, Confirmada, Cancelada) e indicador de sincronización.
- **RF5 (Detalle de cita)**: Confirmar, cancelar (liberando horario) o reprogramar con date/time picker.
- **RF6 (Administración de servicios)**: Alta, edición y baja lógica (`active = false`).
- **RF7 (Configuración)**: Idioma (Español/Inglés), horario de atención del negocio y estado de sincronización.
- **RF8 (Offline-First)**: Fuente de verdad en Room; escrituras locales inmediatas y sincronización remota diferida.
- **RF9 (Sincronización en Nube)**: Retrofit + WorkManager respaldan cambios en la API REST.
- **RF10 (Notificaciones)**: Registro de notificaciones locales.
- **RF11 (Multimedia)**: Soporte para adjuntar archivos multimedia.
- **RF12 (Autenticación)**: Inicio de sesión con correo y contraseña, registro de clientes y cierre de sesión. Contraseñas con hash PBKDF2 + salt; la sesión guarda solo el id del usuario.
- **RF13 (Roles y permisos)**: Cada usuario tiene un rol y solo ve las pantallas y acciones permitidas. La protección se aplica en el menú, en las rutas (pantalla "Sin permiso") y en los repositorios (`AppError.SIN_PERMISO`).

| Permiso | ADMIN | EMPLEADO | CLIENTE |
| --- | :-: | :-: | :-: |
| Ver servicios | ✓ | ✓ | ✓ |
| Agendar cita | ✓ | ✓ | ✓ (a su nombre) |
| Ver agenda completa | ✓ | ✓ | — |
| Ver "Mis citas" | — | — | ✓ |
| Confirmar cita | ✓ | ✓ | — |
| Cancelar cita | ✓ | ✓ | ✓ (solo las suyas) |
| Reprogramar cita | ✓ | ✓ | — |
| Administrar servicios | ✓ | — | — |
| Administrar usuarios | ✓ | — | — |
| Horario y sincronización | ✓ | — | — |

## Requerimientos No Funcionales (RNF)
- **RNF1 (Persistencia)**: SQLite mediante Room v2.6+.
- **RNF2 (Navegación Adaptable)**: NavigationBar (< 600 dp), NavigationRail (600–839 dp) y PermanentNavigationDrawer (≥ 840 dp), implementados en `AdaptiveNavigation.kt`.
- **RNF3 (Internacionalización)**: Recursos en español e inglés sin cadenas "hardcoded".
- **RNF4 (Rendimiento)**: Respuestas UI inmediatas en memoria/Room.
- **RNF5 (Seguridad)**: Comunicación HTTPS obligatoria con TLS.
- **RNF6 (Arquitectura)**: Patrón MVI/MVVM con `ViewModel` y `StateFlow`.
- **RNF7 (Inyección de Dependencias)**: Inyección manual con `AppContainer`.

## Diagramas de Arquitectura
- **Base de Datos (ER)**: [docs/er.puml](er.puml)
- **Despliegue**: [docs/deployment.puml](deployment.puml)
- **Paquetes UML**: [docs/packages.puml](packages.puml)
- **Componentes UML**: [docs/components.puml](components.puml)
