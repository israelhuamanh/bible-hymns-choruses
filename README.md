<div align="center">
  <img src="logo_biblia_himnos_coros.svg" alt="Logo Biblia, Himnos y Coros" width="120" height="120" />
  <h1>Biblia, Himnos y Coros</h1>
  <p>
    <strong>Aplicación Android 100 % offline</strong> de estudio bíblico, himnario y corario cristiano,
    diseñada con <strong>Jetpack Compose</strong> y <strong>Material 3 Expressive</strong>.
  </p>

  <p>
    <img src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.2.10" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203%20Expressive-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Room-SQLite%20%2B%20FTS4-003B57?style=flat-square&logo=sqlite&logoColor=white" alt="Room FTS4" />
    <img src="https://img.shields.io/badge/Hilt-DI-2C4B7B?style=flat-square" alt="Hilt" />
    <img src="https://img.shields.io/badge/Offline-100%25-2E7D32?style=flat-square" alt="100% Offline" />
    <img src="https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Min SDK 24" />
    <a href="https://github.com/israelhuamanh/bible-hymns-choruses/actions/workflows/android-ci.yml"><img src="https://github.com/israelhuamanh/bible-hymns-choruses/actions/workflows/android-ci.yml/badge.svg" alt="Android CI" /></a>
    <a href="https://github.com/israelhuamanh/bible-hymns-choruses/releases/latest"><img src="https://img.shields.io/github/v/release/israelhuamanh/bible-hymns-choruses?style=flat-square&label=APK%20Release&color=1565C0" alt="Latest Release" /></a>
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square" alt="License MIT" /></a>
  </p>
</div>

---

## Descarga (APK)

Puedes descargar el APK compilado directamente desde la sección de [**Releases de GitHub**](https://github.com/israelhuamanh/bible-hymns-choruses/releases/latest):

1. Descarga el archivo `biblia-himnos-coros-v1.0.apk` desde el último release.
2. En tu dispositivo Android (`Android 7.0` o superior), abre el archivo descargado y permite la instalación desde orígenes desconocidos si el sistema lo solicita.
3. ¡Listo! Toda la Biblia (RVR1960, RVC, TLA) y los 462 himnos y coros funcionan **100 % sin conexión**.

---

## Características principales

### 1. Lector Bíblico Multiversión (100 % Offline)
- **3 versiones completas integradas sin conexión:**
  - **RVR1960** (Reina-Valera 1960, predeterminada)
  - **RVC** (Reina-Valera Contemporánea)
  - **TLA** (Traducción en Lenguaje Actual)
- **Subtítulos de sección y etiquetas de Salmos** integrados, con jerarquía tipográfica marcada y escalado dinámico junto al texto de lectura (`14sp – 28sp`).
- **Selector rápido de libro, capítulo y versión**, además de navegación fluida entre capítulos.
- **Acciones sobre versículos:** copiar al portapapeles, compartir por cualquier app (`Intent.ACTION_SEND`), guardar en favoritos y agregar una nota personal directamente al versículo.
- **Personalización:** tamaño de letra configurable y tema visual (**Claro**, **Oscuro** o **Sistema**).

### 2. Himnos y Coros (*Melodías Celestiales*)
- Catálogo completo sin conexión con **222 Himnos** y **240 Coros** (462 cantos en total).
- **Salto numérico directo (`Ir al N.º`)** y **búsqueda instantánea por título o letra**.
- **Filtros por tonalidad** y tarjetas expresivas para estrofas y coros.
- Control rápido de tamaño de fuente, copia, guardado en favoritos y opción de compartir letra.

### 3. Guardados con Notas Personales
- Almacena versículos, himnos y coros en una base de datos persistente independiente ([`user_bookmarks.db`](app/src/main/java/com/huaman/bible_hymns_choruses/data/local/UserBookmarksDatabase.kt)).
- **Cápsula de fecha** en formato compacto (`25dic 2025`), botones de editar, compartir y eliminar (con opción **Deshacer** en Snackbar).
- **Pantalla dedicada de detalle** para leer y editar notas personales extensas, con acceso directo al capítulo bíblico completo o al canto completo.
- **Ordenamiento y filtros:** ordenar por *Más nuevos* / *Más antiguos* y filtrar por **año** y **mes**.

### 4. Apuntes Multimedia (Texto, Voz e Imágenes)
- Editor en pantalla dedicada para apuntes de estudio o predicaciones con **título opcional** y **contenido extenso**.
- **Grabación de voz integrada en la app:** múltiples notas de voz por apunte en formato **AAC-LC mono (`44.1 kHz / 32 kbps`, `.m4a`)**, ligero (~240 KB/min) y compatible con todos los dispositivos Android, con reproductor integrado y temporizador en vivo.
- **Imágenes adjuntas responsivas:** selección mediante **Android Photo Picker** (sin permisos invasivos de galería), compresión automática a JPEG (máx. `1280 px`, calidad `80 %`) y vista previa proporcional en diálogo.
- **Ordenamiento y filtros por fecha** (*Más nuevos* / *Más antiguos*, año y mes) y restauración rápida con **Deshacer**.

### 5. Buscador Universal Instantáneo (FTS4)
- Búsqueda unificada en milisegundos sobre **88,930 versículos** y **462 cantos** usando índices `SQLite FTS4`.
- Apertura automática del teclado al entrar y salto directo al versículo o canto encontrado.

### 6. Experiencia Inicial Limpia
- **Splash Screen nativa** sin retrasos artificiales con el logotipo original de la aplicación.
- **Onboarding breve de un solo paso** en la primera instalación, persistido localmente con Jetpack DataStore.

---

## Arquitectura y Stack Tecnológico

El proyecto sigue **Clean Architecture + MVVM / MVI unidireccional** (UiState, Intent, Effect):

| Capa / Tecnología | Implementación |
| :--- | :--- |
| **Lenguaje** | Kotlin `2.2.10` |
| **UI** | Jetpack Compose (BOM `2026.09.00`) + **Material 3 Expressive** (`1.5.0-rc01`) |
| **Inyección de Dependencias** | Hilt (`2.60.1`) + KSP |
| **Base de Datos de Contenido** | Room (`2.8.4`) + SQLite FTS4 preempaquetado (`bible_hymns_choruses_v3.db`) |
| **Base de Datos de Usuario** | Room (`user_bookmarks.db`) con migraciones no destructivas y soporte para **Android Auto Backup** |
| **Preferencias** | Jetpack DataStore (`1.3.0`) |
| **Navegación** | Navigation Compose Type-Safe (`2.9.6`) + `kotlinx-serialization` |
| **Asincronía** | Kotlin Coroutines & Flow (`1.10.2`) |

---

## Estructura del Proyecto

```text
app/src/main/java/com/huaman/bible_hymns_choruses/
├── core/
│   ├── datastore/        # Preferencias locales (tema, tipografía, versión, onboarding)
│   ├── di/               # Módulos Hilt (bases de datos, DAOs)
│   ├── navigation/       # Rutas Type-Safe (@Serializable)
│   └── util/             # Formateo de fechas, filtros y utilidades de compartir
├── data/
│   ├── local/            # Room Databases, Entities, DAOs (FTS4, Bookmarks, Notes)
│   ├── mapper/           # Conversión Entity -> Domain
│   └── repository/       # Repositorios offline
├── domain/
│   ├── model/            # Modelos de dominio inmutables
│   └── usecase/          # Casos de uso (lectura, búsqueda, guardados, apuntes)
├── presentation/
│   ├── bookmarks/        # Pestaña Guardados y BookmarkDetailScreen
│   ├── home/             # MainScaffold y barra flotante expresiva
│   ├── notes/            # Pestaña Apuntes, NoteEditorScreen, audio e imágenes
│   ├── onboarding/       # Flujo breve de primer inicio
│   ├── reader/           # Lector bíblico multiversión y notas de versículo
│   ├── search/           # Buscador universal FTS4
│   └── songs/            # Himnos, Coros y detalle de canto
└── ui/theme/             # Tema Material 3 Expressive y jerarquía tipográfica
```

---

## Compilación y Pruebas

### Requisitos
- Android Studio actualizado (AGP `9.3.3` / JDK 17+)
- Android SDK 37 (`minSdk 24`)

### Comandos principales

```bash
# Ejecutar pruebas unitarias
./gradlew testDebugUnitTest

# Generar APK de desarrollo (debug)
./gradlew assembleDebug

# Generar APK optimizado con R8 (release)
./gradlew assembleRelease
```

---

## Privacidad y Documentación Adicional

- **Política de Privacidad y Declaración de Permisos:** [POLITICA_DE_PRIVACIDAD.md](POLITICA_DE_PRIVACIDAD.md)
- **Documentación técnica de Splash, Onboarding y Logo:** [IMPLEMENTACION_ONBOARDING_SPLASH_LOGO.md](IMPLEMENTACION_ONBOARDING_SPLASH_LOGO.md)
- **Script de generación de la base de datos offline:** [build_bible_db.py](build_bible_db.py)

---

## Licencia

Este proyecto se distribuye bajo la licencia **MIT**. Consulta el archivo [LICENSE](LICENSE) para más detalles.
