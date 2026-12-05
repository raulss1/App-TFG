# DataTicket - Frontend Móvil

<div align="center">

[![ULPGC](https://img.shields.io/badge/ULPGC-TFG%202025--2026-004B97)](https://www.ulpgc.es/)
[![Kotlin](https://img.shields.io/badge/Mobile-Kotlin%20%2F%20Compose-7F52FF?logo=kotlin)](https://kotlinlang.org/)
[![Docker](https://img.shields.io/badge/Docker-Supported-2496ED?logo=docker)](https://www.docker.com/)
[![CI](https://github.com/raulss1/App-TFG/actions/workflows/ci.yml/badge.svg)](https://github.com/raulss1/App-TFG/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**DataTicket** es una plataforma integral para la digitalización y auditoría de gastos, combinando el procesamiento de lenguaje natural y visión artificial (LayoutLMv3) para la extracción automática de datos a partir de tickets y facturas.

</div>

---

## Trabajo de Fin de Grado (TFG)

Este repositorio contiene el código fuente del siguiente **Trabajo de Fin de Grado (TFG)**:

> **Sistema de digitalización y gestión automatizada de tickets mediante Inteligencia Artificial**

| | |
|---|---|
| **Universidad** | [Universidad de Las Palmas de Gran Canaria (ULPGC)](https://www.ulpgc.es/) |
| **Titulación** | Grado en Ingeniería Informática |
| **Escuela** | Escuela de Ingeniería Informática (EII) |
| **Curso académico** | 2025–2026 |

### Autor

| Nombre | GitHub |
|------|--------|
| Raúl Sánchez | https://github.com/raulss1 |

### Tutores

| Nombre |
|------|
| Nelson Monzón López |
| Ilie Cordero |

---

Aplicación móvil nativa diseñada para la digitalización ágil y el reporte inmediato de gastos en movilidad. Este repositorio contiene el desarrollo del cliente Android, enfocado en optimizar el flujo de captura fotográfica en campo, permitiendo a los empleados registrar comprobantes físicos en tiempo real y sincronizarlos con el ecosistema DataTicket mediante el consumo eficiente de la API RESTful.

## Descripción General

**DataTicket Móvil** prioriza la portabilidad y la inmediatez. Está diseñada como una herramienta nativa reactiva que aprovecha las capacidades de hardware del dispositivo móvil para simplificar la primera fase del flujo de gestión de gastos.

### Demostración del Ecosistema

[![Ver demostración en YouTube](https://img.youtube.com/vi/SsOZV9E0LG0/maxresdefault.jpg)](https://www.youtube.com/watch?v=SsOZV9E0LG0)

- **Capacidades Principales:**
  - **Captura Fotográfica Optimizada:** Integración con la cámara del dispositivo y la galería nativa para la adquisición limpia de imágenes de tickets y facturas.
  - **Sincronización Asíncrona:** Envío eficiente de payloads multimedia (`multipart/form-data`) hacia la API e interpretación del JSON estructurado devuelto por el módulo de IA.
  - **Arquitectura UI Reactiva:** Interfaz moderna desarrollada con Jetpack Compose en modo oscuro nativo, adaptada a la visualización móvil de indicadores económicos e históricos.
- **Especificaciones de Entrada/Salida:**
  - **Entradas:** Capturas de cámara, archivos de imagen locales, credenciales de autenticación y parámetros de filtrado.
  - **Salidas:** Estructuras de datos mapeadas del ticket (datos del emisor, fechas e importes), representaciones analíticas portátiles y estado de validación de los registros.

## Requisitos del Sistema y Entorno

Para el desarrollo, depuración y ejecución del cliente móvil, se definen las siguientes especificaciones:

- **Entorno de Desarrollo (Hardware/Software):**
  - **Memoria RAM:** Mínimo 8 GB (16 GB estrictamente recomendados para la ejecución fluida del emulador de Android).
  - **IDE:** Android Studio Ladybug (2024.2.1) o superior.
  - **Ecosistema:** Kotlin 1.9.0+ / JDK 17.
- **Compatibilidad del Cliente (Dispositivo):**
  - **API Mínima:** API 29 (Android 10.0), garantizando una cobertura de mercado óptima.
  - **Target SDK:** API 34 (Android 14.0).

## Estructura del Repositorio

El diseño de la aplicación móvil implementa el patrón arquitectónico **MVVM (Model-View-ViewModel)** recomendado por Google, asegurando una separación estricta de responsabilidades:

```text
App_tickets/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/app_tickets/
│   │   │   │   ├── Client/         # Clientes de red (Configuración de Retrofit e interceptores)
│   │   │   │   ├── Model/          # Clases de datos (POJOs), modelos y repositorios de persistencia
│   │   │   │   ├── ViewModel/      # Gestores de estado y lógica de negocio intermedia (MVVM)
│   │   │   │   ├── View/           # Pantallas y componentes de interfaz declarativa (Jetpack Compose)
│   │   │   │   ├── Navigation/     # Grafo de navegación y definición de rutas seguras
│   │   │   │   └── UI/             # Configuración del tema (Colores, Tipografías de la app)
│   │   │   └── res/                # Recursos estáticos nativos (Strings localizados, drawables)
│   │   ├── build.gradle.kts        # Script de construcción y dependencias del módulo app
├── gradle/                         # Binarios y archivos del sistema Gradle Wrapper
├── build.gradle.kts                # Configuración de dependencias a nivel de proyecto raíz
└── README.md                       # Documentación principal de la aplicación móvil
```

## Instalación y Configuración
1. **Clonar el repositorio:**
```bash
   git clone 
   cd App_tickets
```

2. **Configurar Endpoints:** Localiza el archivo `RetrofitClient.kt` y ajusta 
   la URL base según tu entorno:
   
    - **Emulador Android:**  http://10.0.2.2:8000
    - **Dispositivo físico en red local:**  http://<ip-local-de-tu-máquina>:8000
      > Sustituye `<ip-local-de-tu-máquina>` por la IP de la máquina donde 
      > corre el backend, visible desde la red local.
   
3. **Sincronizar Gradle:** Abre el proyecto en Android Studio y realiza un "Sync Project with Gradle Files".
4. **Ejecución:** Conecta un dispositivo físico o inicia un emulador con API 29+ y presiona "Run".

## Información de Deploy
Para realizar un despliegue de producción:
1. Cambiar las URLs de `http://10.0.2.2` a las URLs de producción con HTTPS en `RetrofitClient.kt`.
2. Configurar `minifyEnabled true` en `build.gradle.kts` para ofuscación de código.
3. Generar un Signed APK/Bundle desde `Build > Generate Signed Bundle / APK`.
4. Asegurar que el backend Django tenga configurados correctamente los `ALLOWED_HOSTS` y el middleware de `CORS`.

## Licencia

Este proyecto se distribuye bajo la licencia [MIT](LICENSE).
