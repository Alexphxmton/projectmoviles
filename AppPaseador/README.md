# App Paseador - Aplicación Android

Aplicación Android para paseadores de mascotas desarrollada con Jetpack Compose, ViewModels, Navigation y Retrofit.

## Características Principales

### Autenticación
- **Login**: Inicio de sesión con email y contraseña
- **Registro**: Crear cuenta con email, nombre completo y contraseña
- **Persistencia de sesión**: El token se guarda localmente usando DataStore

### Pantalla de Inicio
- **Switch de disponibilidad**: Activar/desactivar disponibilidad para paseos
- **Actualización de ubicación**: Envío automático de ubicación cada 3 minutos cuando está disponible
- **Navegación**: Acceso a "Mis Paseos" y "Mis Reviews"

### Gestión de Paseos
La pantalla de paseos cuenta con tres tabs:

1. **Solicitudes Pendientes**
   - Lista de solicitudes pendientes para cualquier fecha
   - Botones para aceptar o rechazar cada solicitud
   - Vista de datos de la mascota con foto

2. **Paseos Aceptados**
   - Lista de mascotas aceptadas con horarios y fechas
   - Opción para iniciar paseo (solo para paseos de hoy)
   - Estado del paseo visible

3. **Historial**
   - Lista de paseos anteriores completados

### Detalle de Paseo
- **Información de la mascota**: Foto, nombre, raza, edad
- **Datos del paseo**: Fecha, hora, estado
- **Acciones disponibles**:
  - Iniciar paseo (solo para paseos aceptados del día actual)
  - Subir foto durante el paseo
  - Finalizar paseo
- **Galería**: Visualización de fotos subidas durante el paseo

### Reviews
- **Lista de reviews**: Ordenadas por fecha
- **Detalle de review**: Puntuación, comentario y fecha
- **Enlace al paseo**: Acceso directo al paseo relacionado

## Arquitectura

### Tecnologías Utilizadas
- **Jetpack Compose**: UI moderna y declarativa
- **ViewModels**: Gestión de estado y lógica de negocio
- **Navigation Compose**: Navegación entre pantallas
- **Retrofit**: Comunicación con la API REST
- **Coil**: Carga de imágenes
- **DataStore**: Almacenamiento persistente del token
- **Google Play Services Location**: Servicios de ubicación

### Estructura del Proyecto

```
app/src/main/java/com/example/apppaseador/
├── data/
│   ├── api/
│   │   ├── ApiService.kt          # Definición de endpoints
│   │   └── RetrofitClient.kt      # Configuración Retrofit (Singleton)
│   ├── model/
│   │   ├── User.kt                # Modelos de usuario y autenticación
│   │   ├── Walk.kt                # Modelos de paseos
│   │   ├── Review.kt              # Modelos de reviews
│   │   └── Location.kt            # Modelos de ubicación
│   └── repository/
│       ├── AuthRepository.kt      # Gestión del token
│       ├── WalkerRepository.kt    # Operaciones del paseador
│       ├── WalkRepository.kt      # Operaciones de paseos
│       └── ReviewRepository.kt    # Operaciones de reviews
├── ui/
│   ├── navigation/
│   │   ├── Navigation.kt          # Definición de rutas
│   │   └── AppNavigation.kt       # Configuración del NavHost
│   ├── screens/
│   │   ├── LoginScreen.kt         # Pantalla de login
│   │   ├── RegisterScreen.kt      # Pantalla de registro
│   │   ├── HomeScreen.kt          # Pantalla de inicio
│   │   ├── WalksScreen.kt         # Pantalla de paseos
│   │   ├── WalkDetailScreen.kt    # Detalle de paseo
│   │   ├── ReviewsScreen.kt       # Pantalla de reviews
│   │   └── ReviewDetailScreen.kt  # Detalle de review
│   ├── viewmodel/
│   │   ├── AuthViewModel.kt       # ViewModel de autenticación
│   │   ├── WalkerViewModel.kt     # ViewModel del paseador
│   │   ├── WalkViewModel.kt       # ViewModel de paseos
│   │   └── ReviewViewModel.kt     # ViewModel de reviews
│   └── theme/                     # Tema de la aplicación
└── MainActivity.kt                # Actividad principal

```

## API Endpoints

**Base URL**: `https://apimascotas.jmacboy.com/api/`

### Autenticación
- `POST /auth/walkerlogin` - Iniciar sesión
- `POST /auth/walkerregister` - Registrar paseador

### Paseador
- `POST /walkers/availability` - Actualizar disponibilidad
- `POST /walkers/location` - Enviar ubicación

### Paseos
- `GET /walks/pending` - Obtener solicitudes pendientes
- `GET /walks/accepted` - Obtener paseos aceptados
- `GET /walks` - Obtener historial de paseos
- `GET /walks/{id}` - Obtener detalle de paseo
- `POST /walks/{id}/accept` - Aceptar paseo
- `POST /walks/{id}/reject` - Rechazar paseo
- `POST /walks/{id}/start` - Iniciar paseo
- `POST /walks/{id}/end` - Finalizar paseo
- `POST /walks/{id}/photo` - Subir foto del paseo

### Reviews
- `GET /reviews` - Obtener lista de reviews
- `GET /reviews/{id}` - Obtener detalle de review

## Permisos Necesarios

La aplicación requiere los siguientes permisos en AndroidManifest.xml:
- `INTERNET` - Para comunicación con la API
- `ACCESS_FINE_LOCATION` - Para obtener ubicación precisa
- `ACCESS_COARSE_LOCATION` - Para obtener ubicación aproximada
- `FOREGROUND_SERVICE` - Para servicios en primer plano
- `FOREGROUND_SERVICE_LOCATION` - Para servicio de ubicación en primer plano

## Requisitos

- Android Studio Hedgehog (2023.1.1) o superior
- Android SDK 30 o superior
- Kotlin 2.0.21
- Gradle 8.13.2

## Instalación

1. Clonar el repositorio
2. Abrir el proyecto en Android Studio
3. Sincronizar el proyecto con Gradle
4. Ejecutar la aplicación en un emulador o dispositivo físico

## Notas Importantes

- El token de autenticación se guarda de forma persistente usando DataStore
- La ubicación se envía automáticamente cada 3 minutos cuando la disponibilidad está activada
- Las fotos se envían en formato Base64
- Se requieren permisos de ubicación en tiempo de ejecución para activar la disponibilidad

