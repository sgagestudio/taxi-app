# TaxiCaja Android App

TaxiCaja es una aplicación Android pensada para taxistas y dueños de taxis que necesitan registrar ingresos, gastos y mantenimiento de manera rápida y sin conexión permanente.

## Características principales

- Registro de ingresos, gastos y pagos de alquiler en menos de 30 segundos.
- Resumen automático diario, semanal y mensual con separación de bolsillos para impuestos, mantenimiento y ahorro.
- Control de alquileres y recordatorios de mantenimiento por fecha o kilometraje.
- Funcionamiento offline respaldado por Room y sincronización lista para extenderse.
- Configuración de roles (conductor/dueño) y porcentajes de bolsillos desde la app.

## Requisitos

- Android Studio Iguana o superior.
- Android SDK 34.
- Kotlin 1.9.24.

## Cómo compilar

1. Clona este repositorio y ábrelo con Android Studio.
2. Si es necesario, genera el wrapper de Gradle ejecutando `gradle wrapper` desde Android Studio o tu terminal.
3. Sincroniza el proyecto (`Sync Project with Gradle Files`).
4. Compila y ejecuta la aplicación en un dispositivo o emulador con Android 9 (API 28) o superior.

## Estructura del proyecto

```
app/
 ├── src/main/java/com/taxicaja/app
 │   ├── data/                # Capa de datos (Room + DataStore)
 │   ├── ui/                  # Pantallas Compose y navegación
 │   └── TaxiApplication.kt   # Punto de entrada a la capa de datos
 ├── src/main/res             # Recursos de la aplicación
 └── build.gradle.kts         # Configuración del módulo
```

## Próximos pasos sugeridos

- Implementar sincronización en la nube (Firebase/Supabase).
- Añadir generación y exportación de reportes PDF/Excel.
- Integrar comandos de voz y escáner de tickets.
- Incorporar notificaciones programadas usando WorkManager.

## Licencia

MIT
