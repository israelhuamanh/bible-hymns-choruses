# FASE 2 — Nueva Arquitectura de Navegación y Pantalla Inicio

**Rama de trabajo:** `audit/ui-ux-main`  
**Identidad visual:** Papel Cálido & Índigo Sacro  
**Referencias:** `AUDITORIA_UI_UX.md`, `FASE_0_IMPLEMENTACION.md`, `FASE_1_IMPLEMENTACION.md`

---

## 1. Resumen de los cambios realizados

Se reorganizó la arquitectura de navegación principal en cuatro destinos claros (**Inicio**, **Biblia**, **Cantos**, **Guardados**) mediante navegación adaptativa oficial de Material 3 (`NavigationSuiteScaffold`), se trasladó la búsqueda global a la barra superior de las pantallas principales, se creó la nueva pantalla **Inicio** desde cero con datos 100% reales y se unificaron las cabeceras con `SectionTopBar`, preservando intactos los Apuntes multimedia (ahora accesibles desde Inicio vía `AppRoute.NotesRoute`), las correcciones de la Fase 0 y el sistema visual de la Fase 1.

---

## 2. Diagnóstico de la navegación anterior

- La navegación raíz utilizaba un `HorizontalFloatingToolbar` flotante con `Biblia`, `Cantos`, `Guardados` y `Apuntes` junto a un `FAB` de búsqueda en la misma fila inferior.
- En pantallas compactas con `fontScale` elevado, la convivencia de 4 destinos + FAB en una sola fila flotante comprimía las etiquetas.
- No existía adaptación a pantallas medianas o expandidas (`NavigationRail`) pese a que `material3-adaptive-navigation-suite` ya estaba declarada en `app/build.gradle.kts`.
- No existía una pantalla central de **Inicio** para retomar la lectura o acceder rápidamente a las secciones.

---

## 3. Nueva estructura de destinos

| Destino | Icono (activo / inactivo) | Responsabilidad |
|---|---|---|
| **Inicio** | `Home` / `Outlined.Home` | Punto de entrada principal, Continuar leyendo, accesos rápidos y actividad reciente real |
| **Biblia** | `MenuBook` / `Outlined.MenuBook` | Lector bíblico multiversión y navegación por libros/capítulos |
| **Cantos** | `LibraryMusic` / `Outlined.LibraryMusic` | Catálogo de himnos y coros («Melodías Celestiales») |
| **Guardados** | `Bookmark` / `Outlined.BookmarkBorder` | Versículos, himnos y coros guardados con notas personales |

- **Búsqueda global:** Permanece fuera de la barra de destinos; es accesible mediante `IconButton` de `48.dp` en la barra superior de las 4 pantallas principales (`launchSingleTop = true`).
- **Apuntes:** Se mantiene íntegramente funcional como ruta dedicada `AppRoute.NotesRoute`, accesible desde el bloque secundario *Estudio personal* en **Inicio** con botón de retorno (`ArrowBack`).
- **Botón Atrás:** En la ruta principal, `BackHandler(enabled = activeTab != ActiveAppTab.HOME)` devuelve al usuario a **Inicio** antes de salir de la app.

---

## 4. Decisión técnica de navegación adaptativa y justificación

Se integró **`NavigationSuiteScaffold`** (`androidx.compose.material3.adaptive.navigationsuite`, versión `1.5.0-rc01` ya incluida en `app/build.gradle.kts` — **0 dependencias nuevas**):
- **Ventanas compactas (teléfonos):** Renderiza automáticamente `NavigationBar` inferior con los 4 destinos, iconos y etiquetas siempre legibles y áreas táctiles estándar (`>= 48.dp`).
- **Ventanas medianas y expandidas (tablets / plegables / horizontal):** Cambia automáticamente a `NavigationRail` según las clases de tamaño de ventana oficiales de Material 3 Adaptive.
- **Preservación de estado y accesibilidad:** Se conservó `KeepAliveTabContainer` dentro de `NavigationSuiteScaffold` manteniendo el aislamiento de la Fase 0 (`focusProperties { canFocus = isActive }` + `clearAndSetSemantics { hideFromAccessibility() }` + consumo de eventos de puntero en pestañas inactivas).
- **Rutas secundarias limpias:** Al navegar a `GlobalSearchRoute`, `SongDetailRoute`, `BookmarkDetailRoute`, `NotesRoute` o `NoteEditorRoute`, el `NavHost` ocupa pantalla completa sin superponer la barra de navegación.

---

## 5. Implementación de la nueva pantalla Inicio

Creada desde cero en `presentation/home/` (`HomeContract.kt`, `HomeViewModel.kt`, `HomeScreen.kt`) siguiendo MVI/MVVM + Hilt y los tokens `AppSpacing` / `AppShapes` de la Fase 1:
- Contenedor centrado con `widthIn(max = AppSpacing.maxReadingWidth)` (`640.dp`) para lectura equilibrada en tablets y teléfonos.
- **Encabezado:** `SectionTopBar(title = "Inicio", subtitle = "Biblia, Himnos y Coros", onSearchClick = onOpenSearch)`.
- **Continuar leyendo:** Tarjeta protagonista con versión activa (`RVR1960`/`RVC`/`TLA`), libro y capítulo reales (`"Salmos 23"`, `"Capítulo 23 de 150"`), y CTA primario `"Continuar lectura"`.
- **Explorar (Accesos principales):** Fila equilibrada de 2 tarjetas sobrias para **Biblia** (mostrando conteo real de libros cargados) y **Cantos** (*Himnos y coros*).
- **Guardados recientes (condicional):** Lista agrupada limpia con divisores de `0.5.dp` mostrando hasta 3 guardados reales más recientes con fecha corta y acceso directo a `BookmarkDetailRoute`, más botón `"Ver todos"` hacia `Guardados`.
- **Estudio personal (acceso secundario):** Fila discreta hacia **Apuntes** (`AppRoute.NotesRoute`) mostrando el conteo real de apuntes guardados.
- Incluye `@Preview` en modo claro y modo oscuro.

---

## 6. Fuentes de datos utilizadas en Inicio

`HomeViewModel` combina exclusivamente fuentes existentes (sin acceso directo a DB desde composables ni datos ficticios):
1. `UserPreferencesRepository.userPreferencesFlow` (`lastBookId`, `lastChapter`, `selectedBibleVersionId`).
2. `GetBibleBooksUseCase()` (resolución del nombre del libro, cantidad de capítulos y total de libros).
3. `ManageBookmarksUseCase.observeAll()` (los 3 guardados más recientes ordenados por fecha).
4. `ManageNotesUseCase.observeAll()` (conteo real de apuntes personales).

---

## 7. Tratamiento de Continuar leyendo

- Si el libro correspondiente a `lastBookId` está resuelto en Room, muestra `"${lastBookName} ${lastChapter}"`, `"Capítulo ${lastChapter} de ${lastBookChapterCount}"` y abre `BibleReaderScreen` en esa ubicación exacta (`BibleReaderIntent.SelectLocation`).
- Si aún no hay libro resuelto (estado inicial de carga), muestra una alternativa limpia (`"Comienza tu lectura bíblica"` / `"Abrir la Biblia"`) sin datos inventados.

---

## 8. Implementación de actividad reciente

- Se aprovechan los **guardados reales** (`ManageBookmarksUseCase.observeAll().take(3)`).
- Si el usuario todavía no tiene guardados, la sección **no se renderiza** para evitar ruido visual o estados vacíos innecesarios en Inicio.

---

## 9. Integración de las pantallas existentes

- **Biblia (`BibleReaderScreen`):** Conectada al destino `ActiveAppTab.BIBLE`, mantiene su selector de libros/versiones y hoja de personalización; se añadió el botón de búsqueda global (`48.dp`) en `BibleReaderTopHeader` y se ajustó el padding inferior de `VerseSelectionActionBar` a `16.dp` para adaptarse a los límites de `NavigationSuiteScaffold`.
- **Cantos (`SongsScreen`):** Conectada a `ActiveAppTab.SONGS`, conserva búsqueda, filtros de tonalidad, estado vacío de Fase 0 y navegación a `SongDetailRoute`.
- **Guardados (`BookmarksScreen`):** Conectada a `ActiveAppTab.BOOKMARKS`, conserva filtros por categoría/fecha, compartir, deshacer borrado, `BookmarkDetailRoute` y salto directo a pasajes/cantos.
- **Apuntes (`NotesScreen`):** Conectada a `AppRoute.NotesRoute` desde Inicio con botón Atrás y acceso completo a `NoteEditorRoute`.
- **Búsqueda global (`GlobalSearchScreen`):** Accesible desde la barra superior de los 4 destinos principales conservando todos sus estados vacíos e insets de Fase 0.

---

## 10. Unificación de encabezados

- Se creó `core/designsystem/components/SectionTopBar.kt` (título con semántica `heading()`, subtítulo opcional, `navigationIcon` opcional, `actions` y botón `Search` de `48.dp`).
- Integrado en `HomeScreen`, `SongsScreen`, `BookmarksScreen` y `NotesScreen`, mientras `BibleReaderScreen` conserva su cabecera especializada con `SplitButtonLayout` + versión + búsqueda global + personalización.

---

## 11. Persistencia y compatibilidad de `lastActiveTab`

- `ActiveAppTab` en `UserPreferencesRepository.kt` pasa a `HOME`, `BIBLE`, `SONGS`, `BOOKMARKS` con `ActiveAppTab.HOME` como valor por defecto para instalaciones nuevas.
- `ActiveAppTab.fromStoredName(raw: String?)` garantiza retrocompatibilidad: `"BIBLE"`, `"SONGS"` y `"BOOKMARKS"` se restauran normalmente, mientras que valores antiguos (`"NOTES"`) o desconocidos/`null` se resuelven de forma segura a `ActiveAppTab.HOME` sin excepciones.
- Validado mediante pruebas unitarias en `ActiveAppTabPersistenceTest.kt`.

---

## 12. Accesibilidad y adaptación a `fontScale`

- Todos los botones de cabecera y búsqueda cumplen el mínimo táctil de `48.dp`.
- Los encabezados de sección declaran `semantics { heading() }`.
- `KeepAliveTabContainer` mantiene `focusProperties { canFocus = isActive }` y `clearAndSetSemantics { hideFromAccessibility() }`.
- `NavigationSuiteScaffold` gestiona etiquetas de navegación con `maxLines = 1` + `TextOverflow.Ellipsis` y espaciado oficial de Material 3 Adaptive, eliminando la compresión de la antigua barra flotante + FAB.

---

## 13. Archivos modificados, creados y eliminados

### Creados
- `app/src/main/java/com/huaman/bible_hymns_choruses/core/designsystem/components/SectionTopBar.kt` — Cabecera unificada con acceso a búsqueda global.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/home/HomeContract.kt` — Estado inmutable `HomeUiState`.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/home/HomeViewModel.kt` — ViewModel Hilt que agrega datos reales para Inicio.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/home/HomeScreen.kt` — Nueva pantalla Inicio desde cero con previews Light/Dark.
- `app/src/test/java/com/huaman/bible_hymns_choruses/ActiveAppTabPersistenceTest.kt` — Pruebas unitarias de persistencia y migración de `ActiveAppTab`.
- `FASE_2_IMPLEMENTACION.md` — Este informe.

### Modificados
- `app/src/main/java/com/huaman/bible_hymns_choruses/core/datastore/UserPreferencesRepository.kt` — Nuevo enum `ActiveAppTab` (`HOME` por defecto) y parser retrocompatible `fromStoredName`.
- `app/src/main/java/com/huaman/bible_hymns_choruses/core/navigation/AppRoute.kt` — Añadida ruta `NotesRoute`.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/home/MainScaffold.kt` — Migración a `NavigationSuiteScaffold` (4 destinos), integración de `HomeScreen`, `BackHandler` a Inicio, `NotesRoute` y `openGlobalSearch`.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/reader/BibleReaderScreen.kt` — Acción de búsqueda global en `BibleReaderTopHeader` y ajuste de padding inferior en `VerseSelectionActionBar`.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/songs/SongsScreen.kt` — Integración de `SectionTopBar` con búsqueda global.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/bookmarks/BookmarksScreen.kt` — Integración de `SectionTopBar` con búsqueda global.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/notes/NotesScreen.kt` — Integración de `SectionTopBar` con botón Atrás y `navigationBarsPadding()` para uso como ruta `NotesRoute`.

### Eliminados
- Ninguno en esta fase (`NavBarScrub.kt` se conserva sin cambios por si se desea reutilizar o limpiar en fases posteriores).

---

## 14. Dependencias añadidas o modificadas

- **Ninguna.** Se reutilizó `androidx-compose-material3-adaptive-navigation-suite` (`1.5.0-rc01`), ya presente en `gradle/libs.versions.toml` y `app/build.gradle.kts`.

---

## 15. Resultados de compilación y pruebas

- Comando ejecutado: `bash ./gradlew assembleDebug testDebugUnitTest --console=plain`
- **Resultado:** **`BUILD SUCCESSFUL`** (50 tareas ejecutadas/actualizadas, 0 errores; todos los tests unitarios en verde, incluyendo `ActiveAppTabPersistenceTest`, `ReaderTypographyHierarchyTest`, `DateFormatterAndSortingTest`, `NotesAudioPersistenceTest` y `ExampleUnitTest`).

---

## 16. Pruebas pendientes de realizar en dispositivo

Al ser un entorno headless sin emulador ni dispositivo físico conectado, quedan pendientes de verificación manual en dispositivo:
- Inspección visual de `HomeScreen` y `NavigationSuiteScaffold` en modo claro y oscuro, orientación vertical y horizontal, y tablet/plegable (`NavigationRail`).
- Validación de `fontScale` elevado (1.5x–2.0x) en la barra inferior y tarjetas de Inicio.
- Verificación de TalkBack, orden de foco y botón físico/gesto Atrás entre pestañas y hacia `NotesRoute` / `GlobalSearchRoute`.

---

## 17. Limitaciones conocidas

- `NavBarScrub.kt` quedó sin referencias activas tras migrar de `HorizontalFloatingToolbar` a `NavigationSuiteScaffold`; se dejó intacto para no eliminar archivos fuera de alcance sin autorización.
- Los rediseños profundos de `BibleReaderScreen`, `SongsScreen`, `SongDetailScreen`, `BookmarksScreen`, `NotesScreen` y `GlobalSearchScreen` no forman parte de esta fase.

---

## 18. Confirmación de alcance

**No se ha iniciado la Fase 3.** Quedo a la espera de tu revisión y autorización antes de continuar.
