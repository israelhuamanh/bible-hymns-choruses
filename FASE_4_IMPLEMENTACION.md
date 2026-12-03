# FASE 4 — IMPLEMENTACIÓN DEL REDISEÑO DE EXPLORACIÓN, GUARDADOS, APUNTES Y BÚSQUEDA GLOBAL

**Proyecto:** Bible, Hymns & Choruses  
**Rama activa:** `audit/ui-ux-main`  
**Identidad visual:** Papel Cálido & Índigo Sacro  
**Fecha:** 2026-12-02  

---

## 1. Resumen ejecutivo

En la Fase 4 se rediseñaron las cuatro pantallas de exploración, organización personal y consulta rápida de la aplicación —`SongsScreen`, `BookmarksScreen` (junto con alineación mínima de `BookmarkDetailScreen`), `NotesScreen` (junto con alineación mínima de `NoteEditorScreen`) y `GlobalSearchScreen`— aplicando el sistema visual **Papel Cálido & Índigo Sacro** y los componentes reutilizables creados en las Fases 1 y 2 (`SectionTopBar`, `UnifiedSearchBar`, `SegmentedControl`, `EmptyStateView`, `AppSpacing`, `AppShapes`).

El objetivo fue eliminar el peso visual heredado de tarjetas densas (`surfaceContainerHigh` + cápsulas apiladas), formas ornamentales (`Clover4Leaf`, `Cookie9Sided`) y controles redundantes, reemplazándolos por listas editoriales limpias separadas por divisores sutiles (`0.5.dp`), jerarquía tipográfica clara, controles de filtrado consistentes y estados vacíos reutilizables, manteniendo el 100% de la funcionalidad real y todas las correcciones de las Fases 0 a 3.

---

## 2. Estado verificado antes de los cambios

- **Rama verificada:** `audit/ui-ux-main` (con los cambios acumulados de Fases 0, 1, 2 y 3 sin sobrescribir).
- **Auditoría real de capacidades por pantalla:**
  - `SongsScreen`: utilizaba `ToggleButton` para cambiar entre `Himnos` y `Coros`, `OutlinedTextField` manual con borde completo, chips de tonalidad circulares y `SongCard` con `surfaceContainerHigh` y badges con `MaterialShapes.Clover4Leaf` / `Cookie9Sided`.
  - `BookmarksScreen`: utilizaba `ToggleButton` para categorías (`Todos`, `Versículos`, `Himnos`, `Coros`), chips circulares de orden/año/mes, `BookmarkCard` con 3 botones de acción visibles simultáneamente (`Edit`, `Share`, `Delete`) más cápsulas apiladas y estado vacío inline. `BookmarkDetailScreen` usaba `FilledTonalIconButton` con formas expresivas y tarjetas `surfaceContainerHigh` / `secondaryContainer`.
  - `NotesScreen`: `NotesViewModel` / `NotesContract` **no** tienen búsqueda de texto (solo ordenación por fecha y filtros de año/mes); `NoteCard` mostraba `Edit` redundante junto a `Delete` (pese a que pulsar la tarjeta ya abre el editor) y estado vacío inline. `NoteEditorScreen` y `AudioAttachmentRow` usaban `FilledTonalIconButton` de `40.dp` y contenedores `secondaryContainer`.
  - `GlobalSearchScreen`: utilizaba `OutlinedTextField` manual, `LinearWavyProgressIndicator`, `ToggleButton` para pestañas, `Card` pesadas para resultados, `song.type.label.dropLast(1)` frágil para el singular y un `highlightTerms` que aplicaba bloques de fondo `primaryContainer` usando índices directos de `normText` sobre `text`.

---

## 3. Cambios implementados en `UnifiedSearchBar`

- **Archivo:** `app/src/main/java/com/huaman/bible_hymns_choruses/core/designsystem/components/UnifiedSearchBar.kt`
- Se añadió el parámetro opcional `focusRequester: FocusRequester? = null` (con valor por defecto `null` para mantener 100% de compatibilidad con `BookChapterPickerSheet` y demás usos existentes).
- Cuando se proporciona `focusRequester`, se aplica mediante `.focusRequester(focusRequester)` directamente al `BasicTextField`, permitiendo que `GlobalSearchScreen` solicite foco automático y abra el teclado sin recurrir a un `OutlinedTextField` paralelo.

---

## 4. Rediseño de `SongsScreen` (Cantos: Himnos y Coros)

- **Archivo:** `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/songs/SongsScreen.kt`
- **Contenedor editorial centrado:** contenido limitado a `AppSpacing.maxReadingWidth` (`640.dp`) para lectura cómoda en teléfonos grandes y tablets.
- **Encabezado y selector:** `SectionTopBar(title = "Cantos", onSearchClick = onOpenSearch)` seguido de `SegmentedControl` (`Himnos` / `Coros`).
- **Buscador unificado:** reemplazado el `OutlinedTextField` manual por una sola `UnifiedSearchBar` con búsqueda por número, título o letra (FTS4) y salto directo al presionar la acción IME `Search` cuando existe coincidencia numérica exacta.
- **Filtro de tonalidades:** `FilterChip` horizontales refinados con `AppShapes.chip` (`8.dp`), `surfaceContainer` / `primaryContainer` y borde `outlineVariant`.
- **Contador discreto:** se muestra un indicador sobrio (`"N himnos/coros encontrados"`) cuando hay búsqueda o filtro de tonalidad activo.
- **Lista editorial limpia (`SongEditorialRow`):** eliminadas las tarjetas pesadas y las formas ornamentales `Clover4Leaf`/`Cookie9Sided`. Cada fila muestra número tabular (`tnum`, `primary`, `SemiBold`), título protagonista (`titleMedium`), tonalidad en badge ámbar cálido (`tertiaryContainer`, `AppShapes.chip`) e ícono de navegación discreto, separados por `HorizontalDivider(0.5.dp)`.
- **Estado vacío:** usa `EmptyStateView` diferenciando colección vacía vs. filtros/búsqueda sin resultados con acción `"Limpiar filtros"`.

---

## 5. Rediseño de `BookmarksScreen` y alineación de `BookmarkDetailScreen`

- **Archivo:** `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/bookmarks/BookmarksScreen.kt`
- **Contenedor editorial centrado:** `widthIn(max = AppSpacing.maxReadingWidth)` con `SectionTopBar(title = "Guardados", onSearchClick = onOpenSearch)`.
- **Filtros consistentes:** `SegmentedControl` para categorías (`Todos`, `Versículos`, `Himnos`, `Coros`) y fila de `FilterChip` de orden/año/mes con `AppShapes.chip` (`8.dp`) y colores semánticos.
- **Lista editorial (`BookmarkEditorialRow`):**
  - Reemplaza `BookmarkCard` por filas limpias separadas por divisores `0.5.dp`.
  - Barra de acento vertical de `3.dp` a la izquierda: ámbar cálido (`tertiary`) para `VERSE` e índigo sacro (`primary`) para `HYMN`/`CHORUS`.
  - Línea de metadatos limpia (`Tipo · fecha corta`) y un único botón de desbordamiento `MoreVert` de `48.dp` con `DropdownMenu` que agrupa **Editar nota**, **Compartir** y **Eliminar** (preservando la eliminación con deshacer).
  - Título (`titlePreview`) y vista previa (`contentPreview`) con jerarquía editorial, y nota personal opcional dentro de un bloque discreto `surfaceContainer` (`AppShapes.chip`).
- **Estado vacío:** `EmptyStateView` diferenciando lista vacía vs. filtro activo sin resultados (con acción `"Mostrar todos"`).
- **Alineación mínima de `BookmarkDetailScreen`:** fondo `background`, `TopAppBar` limpio con `IconButton` de `48.dp` y divisor `0.5.dp`, ancho máximo `640.dp`, superficies `AppShapes.card` + borde `outlineVariant`, bloque de nota en `surfaceContainer` y botones `AppShapes.button` (`heightIn(min = 48.dp)`), manteniendo intactos edición, compartido, eliminación y los saltos `"Ir al capítulo completo"` / `"Abrir canto completo"`.

---

## 6. Rediseño de `NotesScreen` y alineación de `NoteEditorScreen`

- **Archivo:** `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/notes/NotesScreen.kt`
- **Respeto estricto a capacidades reales:** no se agregó ningún buscador falso (ya que `NotesViewModel` gestiona ordenación y filtros por año/mes, no búsqueda de texto).
- **Encabezado y filtros:** `SectionTopBar` con botón atrás de `48.dp` (cuando `onNavigateBack != null`) y botón `"Nuevo apunte"` (`AppShapes.button`, `heightIn(min = 48.dp)`), más fila de `FilterChip` de orden/año/mes con `AppShapes.chip`.
- **Lista editorial (`NoteEditorialRow`):**
  - Reemplaza `NoteCard` por filas limpias separadas por `0.5.dp`, eliminando el botón redundante `Edit` (pulsar la fila ya abre el editor) y conservando un único botón `DeleteOutline` de `48.dp`.
  - Fecha secundaria arriba, título protagonista (`titleMedium`), vista previa de texto (`bodyMedium`), miniaturas `ResponsiveImageThumbnail` (`AppShapes.button`) y reproductor inline `AudioAttachmentRow`.
- **Estado vacío:** `EmptyStateView` diferenciando sin apuntes (`"Crear primer apunte"`) vs. sin resultados en filtro de fecha (`"Ver todos los apuntes"`).
- **Alineación mínima de `NoteEditorScreen` y adjuntos:**
  - `TopAppBar` limpio con `IconButton` de `48.dp`, botón `"Guardar"` (`AppShapes.button`, `48.dp`), contenido centrado (`maxReadingWidth`) con `imePadding()`.
  - `AudioAttachmentRow` actualizado con `surfaceContainer` / `primaryContainer` suave al reproducir, borde `outlineVariant` y botones de reproducir/detener y eliminar con área táctil mínima de `48.dp`.
  - `ResponsiveImageThumbnail` conserva el botón de eliminar de `48.dp` (Fase 0) y `ProportionalImagePreviewDialog` usa `AppShapes.dialog` y cierre de `48.dp`.

---

## 7. Rediseño de `GlobalSearchScreen`

- **Archivo:** `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/search/GlobalSearchScreen.kt`
- **Insets de Fase 0 preservados:** `contentWindowInsets = WindowInsets(0, 0, 0, 0)` en `Scaffold` y `.statusBarsPadding().navigationBarsPadding().imePadding()` en el contenedor principal, centrado a `AppSpacing.maxReadingWidth`.
- **Barra de búsqueda unificada:** `IconButton(ArrowBack)` de `48.dp` + `UnifiedSearchBar` con `focusRequester` para foco inmediato y teclado.
- **Indicador de carga sobrio:** `LinearProgressIndicator` de `2.dp` en lugar de `LinearWavyProgressIndicator`, alternando con `HorizontalDivider(0.5.dp)` cuando no busca.
- **Selector de alcance:** `SegmentedControl` (`Todo`, `Biblia`, `Himnos`, `Coros`).
- **Accesos directos (`DirectShortcutCard`):** destacados sutilmente con `AppShapes.card` y borde `outlineVariant` / `primaryContainer` suave, reemplazando `dropLast(1)` por un helper explícito `songTypeSingular(SongType)`.
- **Resultados editoriales:** encabezados discretos con conteo (`"Biblia RVR1960 · N"`, `"Himnos · N"`, `"Coros · N"`) y filas limpias separadas por `0.5.dp` (`BibleSearchResultRow` y `SongSearchResultRow`).
- **Resaltado tipográfico seguro (`highlightTerms`):** reemplazados los parches de fondo `primaryContainer` por énfasis tipográfico (`FontWeight.SemiBold` + color `primary`) con mapeo índice-a-índice entre texto normalizado (NFD sin diacríticos) y el texto original para evitar desfases o rangos fuera de límite.
- **Estados vacíos y sugerencias:** chips de sugerencias (`AppShapes.chip`) + `EmptyStateView` tanto en estado inicial como en sin resultados (diferenciando coincidencias en otras pestañas con acción `"Ver en Todo"` vs. `"Limpiar búsqueda"`).

---

## 8. Reutilización del sistema de diseño

| Componente / Token (Fases 1–2) | `SongsScreen` | `BookmarksScreen` | `NotesScreen` | `GlobalSearchScreen` |
|---|---|---|---|---|
| `SectionTopBar` | Sí | Sí | Sí | — (Top search bar propia) |
| `UnifiedSearchBar` | Sí | — | — | Sí (con `focusRequester`) |
| `SegmentedControl` | Sí (`Himnos`/`Coros`) | Sí (`Todos`/`Versículos`/`Himnos`/`Coros`) | — | Sí (`Todo`/`Biblia`/`Himnos`/`Coros`) |
| `EmptyStateView` | Sí | Sí (y en detalle) | Sí | Sí (inicial y sin resultados) |
| `AppSpacing` (`maxReadingWidth`, `minTouchTarget`, etc.) | Sí | Sí | Sí | Sí |
| `AppShapes` (`chip`, `button`, `card`, `dialog`) | Sí | Sí | Sí | Sí |

---

## 9. Accesibilidad, ergonomía táctil e insets

- Todos los botones interactivos críticos (`IconButton`, `MoreVert`, `DeleteOutline`, `ArrowBack`, reproducción/eliminación de audio, cierre de vista previa, botones primarios/secundarios) mantienen áreas táctiles mínimas de `48.dp` (`AppSpacing.minTouchTarget`).
- Se conservan los `contentDescription` descriptivos en español y el feedback táctil nativo (`clickable` con ripple por defecto, sin `indication = null`).
- `GlobalSearchScreen`, `BookmarkDetailScreen` y `NoteEditorScreen` preservan `statusBarsPadding()`, `navigationBarsPadding()` e `imePadding()` para evitar solapamientos con barras del sistema y teclado virtual.
- No se modificó el aislamiento de accesibilidad de `KeepAliveTabContainer` (Fase 0) ni la navegación de 4 destinos (Fase 2).

---

## 10. Preservación de fases anteriores

- **Fase 0:** intactos `KeepAliveTabContainer`, persistencia de `lastActiveTab`, `48.dp` en `ResponsiveImageThumbnail`, ripple en `BibleVerseRow` e insets en `GlobalSearchScreen`.
- **Fase 1:** intactos `Color.kt`, `Theme.kt`, `Type.kt`, `Spacing.kt`, `Shapes.kt` y `dynamicColor = false`.
- **Fase 2:** intactos `MainScaffold.kt`, `HomeScreen.kt`, `HomeViewModel.kt`, `AppRoute.kt` y `SectionTopBar.kt`.
- **Fase 3:** intactos `BibleReaderScreen.kt`, `SongDetailScreen.kt`, `ReadingPersonalizationSheet.kt` y preferencias de lectura.

---

## 11. Archivos modificados en Fase 4

1. `app/src/main/java/com/huaman/bible_hymns_choruses/core/designsystem/components/UnifiedSearchBar.kt`
2. `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/songs/SongsScreen.kt`
3. `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/bookmarks/BookmarksScreen.kt`
4. `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/notes/NotesScreen.kt`
5. `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/search/GlobalSearchScreen.kt`
6. `FASE_4_IMPLEMENTACION.md` (este informe)

---

## 12. Validación de compilación y pruebas

Comando ejecutado en `/home/antigravity/israelhuamanh/bible-hymns-choruses`:

```bash
bash ./gradlew assembleDebug testDebugUnitTest --console=plain
```

Resultado real:

- **Compilación Debug (`assembleDebug`):** `BUILD SUCCESSFUL` (0 errores de compilación).
- **Pruebas unitarias (`testDebugUnitTest`):** `BUILD SUCCESSFUL` (todas las pruebas unitarias existentes pasaron sin fallos).
- **Advertencias:** solo advertencias de deprecación preexistentes (`hiltViewModel` en el paquete antiguo y `LocalClipboardManager` / `rememberModalBottomSheetState` en `BibleReaderScreen.kt`), sin advertencias nuevas introducidas por el rediseño de Fase 4.

---

## 13. Limitaciones del entorno y validaciones pendientes en dispositivo

Este entorno es una máquina virtual Linux sin emulador ni dispositivo Android físico conectado. Por lo tanto, quedan pendientes de verificación manual en dispositivo/emulador:

1. Revisión visual en modo **Claro** y **Oscuro** de `SongsScreen`, `BookmarksScreen`, `BookmarkDetailScreen`, `NotesScreen`, `NoteEditorScreen` y `GlobalSearchScreen`.
2. Prueba de teclado e insets en `GlobalSearchScreen`, `BookmarkDetailScreen` (edición de nota larga) y `NoteEditorScreen`.
3. Prueba de grabación y reproducción de audio real, adjunto de imágenes y vista previa en `NotesScreen` / `NoteEditorScreen`.
4. Validación con TalkBack y escalado de fuente del sistema (hasta 130%–150%) en pantallas compactas (`360dp`) y tablets (`>= 600dp`), especialmente en `SegmentedControl` de 4 opciones (`BookmarksScreen` y `GlobalSearchScreen`).

---

## 14. Riesgos identificados y mitigaciones

- **Ancho de `SegmentedControl` con 4 segmentos en pantallas de `360dp`:** se mantuvieron etiquetas breves sin íconos (`Todos`, `Versículos`, `Himnos`, `Coros` / `Todo`, `Biblia`, `Himnos`, `Coros`) con `maxLines = 1` y `TextOverflow.Ellipsis` en `SegmentedControl`, y los conteos de búsqueda se movieron a los encabezados de sección para evitar recortes.
- **Mapeo de resaltado con diacríticos en `GlobalSearchScreen`:** se implementó un mapa carácter-a-carácter tras normalización NFD para evitar desfases o `IndexOutOfBoundsException` al resaltar coincidencias en versículos y títulos con tildes o signos de puntuación.

---

## 15. Estado final de la Fase 4

**Fase 4 completada** en la rama `audit/ui-ux-main`, compilada y verificada con pruebas unitarias en verde. Se detiene el trabajo aquí a la espera de revisión y aprobación antes de iniciar la Fase 5.
