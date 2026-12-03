# FASE 0 — Implementación de Correcciones Críticas y Limpieza Técnica

**Rama de trabajo:** `audit/ui-ux-main` (creada a partir de `main`, commit `937bf7e`)  
**Documento de referencia:** `AUDITORIA_UI_UX.md`

---

## A. Resumen

Se ejecutó la **Fase 0** sobre el estado real de `main` (`937bf7e`), corrigiendo los problemas críticos de accesibilidad, ergonomía táctil, feedback visual, estados vacíos, manejo de insets, restauración de estado inicial y limpieza de código huérfano, sin alterar la arquitectura ni adelantar cambios de diseño de fases posteriores:

1. **Aislamiento de accesibilidad en `KeepAliveTabContainer` (2.1):** Las pestañas inactivas mantenidas en memoria (`alpha = 0f`) ahora bloquean foco de teclado (`focusProperties { canFocus = isActive }`) y se excluyen del árbol de TalkBack (`clearAndSetSemantics { invisibleToUser() }`) mientras permanecen montadas.
2. **Áreas táctiles mínimas de `48.dp` (2.2):** Se ampliaron los controles interactivos que estaban en `28.dp`, `36.dp` y `40.dp` en `BookmarkCard`, `NoteCard`, `ResponsiveImageThumbnail` y `VerseSelectionActionBar` a un mínimo de `48.dp`, evitando desbordamientos y manteniendo las proporciones visuales de los iconos.
3. **Feedback visual en `BibleVerseRow` (2.3):** Se eliminó `indication = null` y se restauró `ripple(bounded = true)` respetando el radio recortado de cada fila de versículo.
4. **Estados vacíos en `SongsScreen` (2.4):** Se implementó estado vacío cuando `!uiState.isLoading && uiState.displayedSongs.isEmpty()`, diferenciando catálogo vacío de búsqueda/filtros sin coincidencias, con botón `"Limpiar filtros"`.
5. **Estados vacíos en `GlobalSearchScreen` (2.5):** Se añadieron estados informativos para consulta vacía (guía inicial), sin resultados en ninguna categoría (`"Limpiar búsqueda"`) y sin resultados en la pestaña activa existiendo coincidencias en otras categorías (`"Ver en Todo"` + `"Limpiar búsqueda"`).
6. **Insets del sistema y teclado en `GlobalSearchScreen` (2.6):** Se configuró `contentWindowInsets = WindowInsets(0, 0, 0, 0)` en el `Scaffold` interno para evitar doble padding superior y se aplicaron `.statusBarsPadding().navigationBarsPadding().imePadding()` en el contenedor principal.
7. **Restauración de `lastActiveTab` desde DataStore (2.7):** `MainAppViewModel` expone `initialActiveTab` (con valor inicial `null` hasta leer DataStore) para inicializar `activeTab` y `visitedTabs` sin mostrar temporalmente una pestaña incorrecta ni sufrir condiciones de carrera.
8. **Eliminación de `ui/home/HomeScreen.kt` (2.8):** Confirmada la ausencia total de referencias activas, se eliminó el prototipo huérfano de 1,334 líneas.

---

## B. Archivos modificados

- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/home/MainScaffold.kt`
  - `MainAppViewModel`: añadido `initialActiveTab: StateFlow<ActiveAppTab?>` leyendo `userPreferencesRepository.userPreferencesFlow.map { it.lastActiveTab }`.
  - `MainScaffold`: espera a que `initialActiveTab` emita antes de inicializar `activeTab` y `visitedTabs` (evitando parpadeo de la pestaña por defecto `BIBLE`).
  - `KeepAliveTabContainer`: añadidos `.focusProperties { canFocus = isActive }` y, cuando `!isActive`, `.clearAndSetSemantics { hideFromAccessibility() }` junto al bloqueo de puntero existente.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/bookmarks/BookmarksScreen.kt`
  - `BookmarkCard`: ampliados los tres `IconButton` (`Edit`, `Share`, `DeleteOutline`) de `36.dp` a `48.dp` y añadido `Modifier.weight(1f)` en la fila de cápsulas izquierda para evitar desbordamientos en pantallas compactas.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/notes/NotesScreen.kt`
  - `NoteCard`: ampliados los `IconButton` (`Edit`, `DeleteOutline`) de `36.dp` a `48.dp`.
  - `ResponsiveImageThumbnail`: envuelto el indicador visual circular de `28.dp` dentro de un `IconButton` de `48.dp` alineado en `Alignment.TopEnd`.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/reader/BibleReaderScreen.kt`
  - `BibleVerseRow`: sustituido `indication = null` por `indication = ripple(bounded = true)`.
  - `VerseSelectionActionBar`: reemplazado `Row` rígido por `FlowRow` (con `RoundedCornerShape(28.dp)`) y ampliadas las acciones de `40.dp` a `48.dp` (`size(48.dp)` en `FilledTonalIconButton` y `heightIn(min = 48.dp)` en `FilledTonalButton`/`Button`) para evitar recortes en `360.dp` o con fuentes grandes.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/songs/SongsScreen.kt`
  - Añadido estado vacío cuando `!uiState.isLoading && uiState.displayedSongs.isEmpty()`, diferenciando catálogo vacío de filtros/búsqueda sin resultados y ofreciendo `"Limpiar filtros"`.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/search/GlobalSearchScreen.kt`
  - Configurado `contentWindowInsets = WindowInsets(0, 0, 0, 0)` en `Scaffold` y `.statusBarsPadding().navigationBarsPadding().imePadding()` en el `Column` raíz.
  - Añadidos los tres estados vacíos solicitados: inicial (consulta vacía), sin resultados globales y sin resultados en la pestaña seleccionada con coincidencias en otras categorías.

---

## C. Archivos eliminados

- `app/src/main/java/com/huaman/bible_hymns_choruses/ui/home/HomeScreen.kt` (y directorio vacío `ui/home/`)
  - **Verificación realizada:** Se ejecutó búsqueda estática en todo `app/src` (`rg -n "ui\.home|SacredSection|FeaturedSacredContent|ContrastingBentoItem|SacredCatalogItem|BibleHymnsChorusesHomeScreen" app/src`), confirmando **0 referencias** fuera del propio `HomeScreen.kt`. No estaba conectado a `MainActivity` ni a `AppRoute` ni a `MainScaffold`.

---

## D. Validación

### Ajustes del entorno de compilación (sin modificar archivos del repo)
- Se instalaron `platforms;android-37.0`, `build-tools;37.0.0` y `build-tools;36.0.0` en `/opt/android-sdk` para alinear el SDK local con `compileSdk = release(37)`.
- Se configuró `~/.gradle/init.d/maven-mirror.gradle` (`beforeSettings`) para redirigir `repo.maven.apache.org` (que devolvía `HTTP 429`) hacia el espejo oficial de Google (`https://maven-central.storage-download.googleapis.com/maven2/`), manteniendo `settings.gradle.kts` y `app/build.gradle.kts` intactos.

### Compilación y pruebas ejecutadas
- `bash ./gradlew assembleDebug testDebugUnitTest --console=plain`
  - **Resultado:** **BUILD SUCCESSFUL** (50 tareas ejecutadas/actualizadas, 0 errores, sin nuevos warnings).
- `rg -n "indication\s*=\s*null" app/src`
  - **Resultado:** **0 coincidencias** restantes en todo el proyecto.
- `rg -n "ui\.home|SacredSection|BibleHymnsChorusesHomeScreen" app/src`
  - **Resultado:** **0 coincidencias** tras eliminar `HomeScreen.kt`.

### Limitaciones y comprobaciones pendientes en dispositivo/emulador
- Este entorno headless no dispone de emulador ni dispositivo físico conectado, por lo que quedan pendientes de verificación manual/instrumentada:
  - Prueba con TalkBack y navegación por teclado sobre pestañas inactivas de `KeepAliveTabContainer`.
  - Verificación táctil y visual en pantalla de las áreas de `48.dp`, `FlowRow` de `VerseSelectionActionBar`, restauración de `lastActiveTab` al reiniciar la app, y desplazamiento de `GlobalSearchScreen` con el teclado IME visible.

---

## E. Pendientes (Fases posteriores)

Elementos identificados en `AUDITORIA_UI_UX.md` que **deliberadamente no se modificaron** en Fase 0:
- Rediseño del sistema visual (paleta *Papel Cálido & Índigo Sacro*, `Theme.kt`, `Color.kt`, `Type.kt`, fuentes locales en `res/font/`).
- Navegación adaptativa para tablets/plegables (`NavigationSuiteScaffold` / `NavigationRail`).
- Rediseño de cabeceras, simplificación del `TopAppBar` de `SongDetailScreen` y conexión a `PersonalizationSettingsSheet`.
- Unificación de campos de búsqueda en `SongsScreen` y eliminación de `MaterialShapes` repetitivos.
- Confirmación de salida por cambios sin guardar en `NoteEditorScreen` y `BookmarkDetailScreen`.
- Corrección de mapeo de índices en `highlightTerms` de `GlobalSearchScreen`.
- Renderizado visual de `BookmarkItem.colorHex`.

---

## F. Estado final

**Fase 0 implementada y compilada exitosamente en la rama `audit/ui-ux-main`** (`assembleDebug` y `testDebugUnitTest` en verde), pendiente únicamente de validación visual/TalkBack/IME en dispositivo o emulador.

No se ha iniciado la Fase 1. Quedo atento a tu revisión y autorización para continuar.
