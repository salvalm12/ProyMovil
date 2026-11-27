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

## Requerimientos No Funcionales (RNF)
- **RNF1 (Persistencia)**: SQLite mediante Room v2.6+.
- **RNF2 (Navegación Adaptable)**: Material 3 NavigationSuiteScaffold (NavigationBar / NavigationRail / PermanentNavigationDrawer).
- **RNF3 (Internacionalización)**: Recursos en español e inglés sin cadenas "hardcoded".
- **RNF4 (Rendimiento)**: Respuestas UI inmediatas en memoria/Room.
- **RNF5 (Seguridad)**: Comunicación HTTPS obligatoria con TLS.
- **RNF6 (Arquitectura)**: Patrón MVI/MVVM con `ViewModel` y `StateFlow`.
- **RNF7 (Inyección de Dependencias)**: Inyección manual con `AppContainer`.

## Diagramas de Arquitectura
- **Base de Datos (ER)**: [docs/er.puml](file:///C:/Users/salva/StudioProjects/ProyMovil/docs/er.puml)
- **Despliegue**: [docs/deployment.puml](file:///C:/Users/salva/StudioProjects/ProyMovil/docs/deployment.puml)
- **Paquetes UML**: [docs/packages.puml](file:///C:/Users/salva/StudioProjects/ProyMovil/docs/packages.puml)
- **Componentes UML**: [docs/components.puml](file:///C:/Users/salva/StudioProjects/ProyMovil/docs/components.puml)
