# App Tickets

App Tickets es una solución integral para la gestión, digitalización y control de gastos mediante el escaneo de tickets y facturas. Utiliza Inteligencia Artificial para la extracción automática de datos, simplificando la contabilidad personal y empresarial.

## Descripción General
¿Qué hace? 
La aplicación permite a los usuarios capturar imágenes de sus tickets físicos, enviarlas a un servicio de IA que extrae campos clave (empresa, CIF, fecha, importe, impuestos) y almacenar esta información de forma estructurada. Además, ofrece herramientas de visualización de gastos por meses y categorías, gestión de perfiles y sistemas de supervisión de grupos.

- **Entradas:** Imágenes de tickets/facturas (Cámara o Galería), datos de autenticación de usuario, filtros de búsqueda y fechas.
- **Salidas:** Información detallada del ticket (JSON procesado), gráficos estadísticos de gastos, historial exportable y notificaciones de estado.
- **Caso de uso:** Empleados que necesitan reportar gastos de viaje de forma rápida y supervisores que requieren validar y monitorizar el presupuesto de su equipo en tiempo real.

## Requisitos del Sistema
Para ejecutar y desarrollar este proyecto, se recomiendan las siguientes especificaciones:

- **Hardware:**
  - RAM: 8 GB mínimo (16 GB recomendado para el emulador de Android).
  - Espacio en disco: 10 GB para SDKs y herramientas.
- **Software:**
  - Android Studio Ladybug (2024.2.1) o superior.
  - Android SDK 34 (UpsideDownCake) o superior.
  - Conexión a backend Django (Puerto 8000) y servicio IA (Puerto 8002).
- **Versiones Estables:**
  - Java/Kotlin: Kotlin 1.9.0+ / JDK 17.
  - Android: API 29 (Android 10) como mínimo funcional.

## Estructura del Repositorio
```text
App_tickets/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/app_tickets/
│   │   │   │   ├── Client/         # Configuración de Retrofit y Clientes API
│   │   │   │   ├── Model/          # Modelos de datos (Data Classes) y Repositorios
│   │   │   │   ├── ViewModel/      # Lógica de negocio y gestión de estado (MVVM)
│   │   │   │   ├── View/           # UI Components en Jetpack Compose
│   │   │   │   ├── Navigation/     # Definición de rutas y grafos de navegación
│   │   │   │   └── UI/             # Temas y componentes globales
│   │   │   └── res/                # Recursos (Strings, XML, Drawables)
│   ├── build.gradle.kts            # Dependencias del módulo app
├── gradle/                         # Configuración de Gradle Wrapper
├── build.gradle.kts                # Configuración de proyecto raíz
└── README.md                       # Documentación principal
```

## Instalación y Configuración
1. **Clonar el repositorio.**
2. **Configurar Endpoints:** Localiza el archivo `RetrofitClient.kt` y asegúrate de que las IPs coincidan con tu servidor backend (por defecto `10.0.2.2` para emuladores).
3. **Sincronizar Gradle:** Abre el proyecto en Android Studio y realiza un "Sync Project with Gradle Files".
4. **Ejecución:** Conecta un dispositivo físico o inicia un emulador con API 29+ y presiona "Run".

## Información de Deploy
Para realizar un despliegue de producción:
1. Cambiar las URLs de `http://10.0.2.2` a las URLs de producción con HTTPS en `RetrofitClient.kt`.
2. Configurar `minifyEnabled true` en `build.gradle.kts` para ofuscación de código.
3. Generar un Signed APK/Bundle desde `Build > Generate Signed Bundle / APK`.
4. Asegurar que el backend Django tenga configurados correctamente los `ALLOWED_HOSTS` y el middleware de `CORS`.
