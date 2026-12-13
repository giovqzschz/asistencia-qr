# Control de Asistencia con QR

App Android en **Kotlin + Jetpack Compose** para registrar la asistencia de
empleados escaneando un código QR con la cámara del celular. Pensada como
**proyecto de portafolio para un puesto junior remoto** y como app útil en
una empresa pequeña: el empleado registra entrada y salida, y el admin ve
quién ya llegó y genera el QR del día.

> Este proyecto es un portafolio. No representa experiencia laboral en
> ninguna empresa: el login es simulado y los datos viven solo en el
> celular donde se instala la app.

## Qué hace la app

1. **Login simulado con 2 roles** — Empleado y Admin, sin backend.
2. **Empleado: escanear QR** — Con CameraX + ML Kit lee el QR del día y
   registra entrada o salida con fecha y hora. La primera vez del día
   registra entrada; la segunda, salida; la tercera muestra un error.
   La ubicación GPS es opcional: solo se guarda si se da el permiso.
3. **Admin: QR del día** — Muestra el código QR generado en la app
   (cambia cada día), la lista de empleados y las asistencias de hoy,
   incluyendo quién aún no ha registrado entrada.
4. **Historial** — Lista de asistencias con filtro por fecha (día
   anterior / hoy / día siguiente) y un resumen simple: días presentes,
   entradas y salidas.
5. **Offline** — Todo se guarda en Room, en el celular. Sin internet
   la app sigue funcionando; solo se necesita internet la primera vez
   para descargar dependencias de Gradle.

## Usuarios de prueba

| Rol | Correo | Contraseña | Persona |
|---|---|---|---|
| Empleado | `ana@empresa.com` | `1234` | Ana López (E001) |
| Empleado | `bruno@empresa.com` | `1234` | Bruno Díaz (E002) |
| Admin | `admin@empresa.com` | `admin123` | Carlos Admin |

Para probar el flujo completo: entra como admin, muestra el QR del día
en esa pantalla, cierra sesión, entra como Ana y escanea ese QR con la
cámara (en un segundo celular, o mostrando el QR en la pantalla de la
computadora). La primera vez registra entrada; la segunda, salida.

## Qué demuestra para un reclutador

- **Jetpack Compose + Material 3**: pantallas, estado con `StateFlow`
  y `collectAsState`, navegación con Navigation Compose.
- **MVVM + Clean Architecture ligera**: `ui` (pantallas y ViewModels),
  `domain/model` (modelos y reglas), `data` (Room y repositorios).
  La UI nunca toca el DAO directamente: solo el repositorio habla
  con Room. Si mañana la fuente cambia a una API, solo cambia el
  repositorio.
- **Room**: dos tablas (`asistencias`, `empleados`), DAO con `Flow`,
  consultas por fecha y regla de negocio en el repositorio (una entrada
  y una salida por día).
- **CameraX + ML Kit Barcode Scanning**: cámara real, análisis de
  imagen en tiempo real y validación del código del día.
- **Permisos en tiempo de ejecución**: cámara y ubicación opcional,
  con explicación en pantalla si se niegan.
- **Generación de QR con ZXing**: el admin no necesita un QR impreso;
  la app lo genera sola cada día.
- **Código legible**: cada archivo tiene un comentario que explica
  por qué existe y qué decisión toma. Está hecho para estudiarlo y
  defenderlo en entrevista, no para esconder la lógica.

## Arquitectura

```
MainActivity (única Activity, toda la UI es Compose)
└── AppNavigation (NavHost: login → escaner / admin → historial)
    ├── ui/login        LoginScreen + LoginViewModel
    ├── ui/scanner      ScannerScreen + ScannerViewModel (CameraX + ML Kit)
    ├── ui/history      HistoryScreen + HistoryViewModel (filtro por fecha)
    ├── ui/admin        AdminScreen + AdminViewModel + QrGenerator (ZXing)
    └── ui/theme        Colores, tipografía y tema Material 3
domain/model           User, Attendance, AttendanceType, AttendanceSummary
data/local             AppDatabase (Room), entidades y DAOs
data/repository        AuthRepository (login simulado),
                       AttendanceRepository (reglas + Room),
                       QrCode (código del día)
```

Decisión importante: **un solo módulo, dependencias mínimas, sin
Firebase, sin mapas y sin multi-módulo**. Así el proyecto compila
rápido y cabe en una computadora modesta (ver abajo).

## Estructura de archivos

```
asistencia-qr/
├── README.md
├── .gitignore
├── settings.gradle.kts
├── build.gradle.kts          # plugins raíz (AGP 8.5.2, Kotlin 2.0.21, KSP)
├── gradle.properties         # Gradle con -Xmx2g, pensado para 4 GB de RAM
├── gradle/wrapper/gradle-wrapper.properties  # Gradle 8.7
└── app/
    ├── build.gradle.kts      # minSdk 26, targetSdk 34, Compose BOM, Room,
    │                         # CameraX, ML Kit, ZXing, Play Services Location
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml   # permisos de cámara y ubicación
        ├── java/com/alan/asistenciaqr/
        │   ├── MainActivity.kt
        │   ├── data/local/       # AppDatabase, entidades, DAOs
        │   ├── data/repository/  # Auth, Attendance, QrCode
        │   ├── domain/model/     # User, Attendance
        │   └── ui/               # navigation, login, scanner, history, admin, theme
        └── res/                  # strings, tema base, icono adaptativo
```

## Cómo abrirlo

1. Abre **Android Studio** y elige **Open** → la carpeta `asistencia-qr/`.
2. Espera el primer **Gradle Sync** (necesita internet la primera vez;
   descarga el SDK, Compose, Room, CameraX y ML Kit).
3. Si Android Studio ofrece actualizar el plugin de Gradle o Kotlin,
   **no lo hagas** hasta terminar el proyecto: las versiones fijadas
   aquí (AGP 8.5.2, Kotlin 2.0.21, Compose BOM 2024.09.00, minSdk 26)
   ya son compatibles entre sí.

Requisitos: Android Studio con soporte para macOS 12 o superior,
JDK 17, y al menos 8 GB de espacio libre en disco para el IDE + SDK.

## Cómo correrlo en un celular físico SIN emulador

El emulador no se usa en este proyecto a propósito: consume mucha RAM
y no hace falta para probar la cámara ni el QR. Usa un celular Android
real, por USB o por Wi-Fi.

### Opción A: por USB (la más sencilla)

1. En el celular: **Ajustes → Acerca del teléfono → toca 7 veces
   "Número de compilación"** hasta activar las opciones de desarrollador.
2. En **Opciones de desarrollador**, activa **Depuración USB**.
3. Conecta el celular a la computadora con el cable USB y acepta
   la ventana **"¿Permitir depuración USB?"** en el celular.
4. En Android Studio, arriba, elige tu celular en el desplegable
   de dispositivos (no un emulador) y pulsa **Run ▶**.

### Opción B: por Wi-Fi (Android 11 o superior)

1. Activa la depuración USB como en la opción A.
2. En Android Studio: **Device Manager → Physical → Pair using Wi-Fi**,
   y sigue el código de emparejamiento que muestra el celular.
3. Desconecta el cable: el celular sigue apareciendo como dispositivo.

### Opción C: instalar el APK sin Android Studio

1. En Android Studio: **Build → Build App Bundle(s) / APK(s) →
   Build APK(s)** y busca el APK en `app/build/outputs/apk/debug/`.
2. Pásalo al celular y ábrelo para instalarlo (permite instalar apps
   de origen desconocido solo para este archivo).

Al abrir la app, concede el permiso de cámara cuando lo pida. La
ubicación es opcional: si la niegas, la asistencia se guarda igual,
sin coordenadas.

## Cómo compilar en la nube (recomendado con Mac de 4 GB)

Tu Mac no tiene que compilar nada. Hay dos formas en la nube, ya
preparadas en este proyecto:

### Opción 1: GitHub Actions (la más fácil, $0 en repo público)
1. Sube el proyecto a GitHub (repo público o privado).
2. Cada vez que hagas `push` a `main`, GitHub corre el workflow
   `.github/workflows/build-apk.yml`: instala JDK 17, corre
   `gradle assembleDebug` y sube el APK.
3. Ve a tu repo → **Actions** → el último run → **Artifacts** →
   descarga `asistencia-qr-debug-apk`.
4. Pasa ese APK a tu celular Android e instálalo.

No necesitas Android Studio ni SDK en tu Mac para esto, solo subir
el código.

### Opción 2: GitHub Codespaces (editar y compilar en el navegador)
1. Sube el proyecto a GitHub.
2. En el repo, pulsa **Code → Codespaces → Create codespace**.
   GitHub Free incluye 120 core hours y 15 GB al mes para cuentas
   personales (60 horas en una máquina de 2 núcleos).
3. La primera vez el Codespace instala el Android SDK solo con el
   script `.devcontainer/setup-android-sdk.sh` (tarda varios minutos).
4. En la terminal del Codespace corre:
   `gradle assembleDebug`
5. El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.
   Descárgalo y pásalo a tu celular.

Cierra el Codespace cuando termines para no gastar horas gratis.

## Limitación conocida: MacBook Air 2015 con 4 GB de RAM

Este proyecto se diseñó para esa computadora, pero hay que ser honesto
con lo que puede y no puede hacer:

- **No uses el emulador.** Android Studio pide 8 GB solo para el IDE
  y 16 GB con emulador; con 4 GB el emulador no es viable. Usa siempre
  un celular físico.
- **Cierra Chrome y otras apps** antes de compilar. Gradle está
  limitado a 2 GB en `gradle.properties` (`-Xmx2g`) para dejar RAM
  al sistema y al IDE.
- **La primera compilación es lenta** (descarga dependencias y compila
  Room con KSP). Las siguientes son más rápidas porque Gradle reutiliza
  lo ya compilado.
- **Si Android Studio se cierra o se congela**, alternativa: edita el
  código en un editor ligero y compila desde la terminal con
  `gradle assembleDebug` (este proyecto no incluye los scripts
  `gradlew`/`gradlew.bat`, así que usa el Gradle que ya trae Android
  Studio o Codespaces), o usa un entorno en la nube (por ejemplo
  GitHub Codespaces) para compilar y generar el APK. El código no
  cambia: solo cambia dónde se compila.

## Preguntas de entrevista que puedes responder con este proyecto

- *¿Por qué MVVM y no todo en la pantalla?* — La pantalla solo dibuja
  y observa `StateFlow`; la lógica (validar el QR, decidir entrada o
  salida) vive en el ViewModel y el repositorio, así se puede probar
  sin abrir la UI.
- *¿Cómo evitas registrar dos entradas el mismo día?* — El repositorio
  cuenta cuántas entradas y salidas hay hoy en Room antes de insertar;
  si ya hay una de cada, devuelve un error y no guarda nada.
- *¿Por qué Room y no SharedPreferences?* — Porque son listas con
  filtros por fecha y relaciones por empleado; Room da consultas SQL
  y `Flow` que actualiza la UI sola cuando cambia un dato.
- *¿Cómo funciona el escáner?* — CameraX entrega cada frame con
  `ImageAnalysis`, ML Kit busca códigos de barras y solo cuando el
  texto es exactamente el código del día se llama al ViewModel.
  La pantalla ignora lecturas repetidas del mismo QR hasta pulsar
  "Escanear de nuevo".
- *¿Por qué el QR cambia cada día?* — Para que un QR de ayer no sirva
  hoy. En producción lo generaría el servidor con firma; aquí es un
  texto con la fecha, suficiente para demostrar el flujo.
- *¿Qué harías para llevarlo a producción?* — Login real contra API,
  QR firmado por el servidor, sincronización cuando hay internet,
  pruebas unitarias del repositorio y de la regla entrada/salida,
  y CI para compilar el APK en cada cambio.

## Próximos pasos sugeridos

1. Añadir pruebas unitarias para `AttendanceRepository` (regla de
   una entrada y una salida por día) con Room en memoria.
2. Añadir filtro por empleado en el historial del admin.
3. Exportar el resumen del día a un archivo CSV desde el admin.
4. Sustituir el login simulado por una API real cuando haya backend.
