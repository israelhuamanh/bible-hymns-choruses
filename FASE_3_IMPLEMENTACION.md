# FASE 3 — Rediseño de la Experiencia de Lectura Bíblica y Detalle Musical

**Rama de trabajo:** `audit/ui-ux-main`  
**Identidad visual:** Papel Cálido & Índigo Sacro  
**Referencias:** `AUDITORIA_UI_UX.md`, `FASE_0_IMPLEMENTACION.md`, `FASE_1_IMPLEMENTACION.md`, `FASE_2_IMPLEMENTACION.md`

---

## 1. Resumen de la fase

Se realizó el rediseño profundo y diferenciado de **`BibleReaderScreen`** (experiencia editorial de lectura prolongada) y **`SongDetailScreen`** (experiencia musical sobria tipo himnario), compartiendo la identidad **Papel Cálido & Índigo Sacro** y una única hoja de personalización **`ReadingPersonalizationSheet`** con soporte persistente para **Sans Serif (`Google Sans Flex`) / Serif (`Newsreader`)**, tamaño `14..30sp`, apariencia (`Sistema`/`Claro`/`Oscuro`) y acción de **restablecimiento de lectura** sin alterar otras configuraciones.

---

## 2. Diagnóstico inicial de `BibleReaderScreen`

- La cabecera anterior (`SplitButtonLayout` + chip tonal + `FilledTonalIconButton`) competía visualmente con el pasaje.
- No había una cabecera editorial de capítulo ni límite de ancho de columna para pantallas grandes/tablets.
- Los versículos guardados teñían todo el fondo de la fila (`secondaryContainer`), generando parches visuales en capítulos con varios versículos guardados.
- `BookChapterPickerSheet` tenía alturas rígidas (`340.dp`/`380.dp`) y carecía de búsqueda rápida de libros.
- La hoja de personalización no ofrecía selector `Sans Serif`/`Serif` ni botón de restablecimiento de lectura.

---

## 3. Diagnóstico inicial de `SongDetailScreen`

- El `TopAppBar` acumulaba **5** `FilledTonalIconButton` (`TextDecrease`, `TextIncrease`, `ContentCopy`, `Share`, `Bookmark`), comprimiendo el título y desconectado de la hoja de personalización.
- El Hero Header usaba una tarjeta `primaryContainer` pesada con insignias orgánicas (`Clover4Leaf`/`Cookie9Sided`) que empujaba las primeras estrofas fuera del viewport inicial.
- Cada estrofa estaba encerrada en una tarjeta `surfaceContainerLow`, fragmentando el flujo de lectura musical.
- El tipo singular usaba `song.type.label.dropLast(1)` en lugar de un helper limpio.

---

## 4. Cambios realizados en el lector (`BibleReaderScreen.kt`)

- **Columna editorial acotada:** `LazyColumn` centrado con `widthIn(max = AppSpacing.maxReadingWidth)` (`640.dp`) para comodidad en teléfonos y tablets.
- **Encabezado sereno (`BibleReaderTopHeader`):** Selector limpio de libro/capítulo (`surfaceContainer` + `outlineVariant`), cápsula de versión (`primaryContainer`) y dos `IconButton` limpios de `48.dp` (`Search` y `Tune`) separados del contenido por un divisor de `0.5.dp`.
- **Cabecera editorial de capítulo (`ChapterEditorialHeader`):** Muestra libro y versión (`labelMedium`, `primary`), `"Capítulo N"` (`headlineMedium` respetando la familia Serif/Sans elegida) y `"Capítulo N de M"`.
- **Selector de libros y capítulos (`BookChapterPickerSheet`):** Reutiliza `SegmentedControl` (`Antiguo`/`Nuevo`) y `UnifiedSearchBar` para filtrar libros por nombre al instante, con altura adaptable (`fillMaxHeight(0.78f)`) y `GridCells.Adaptive`.

---

## 5. Cambios realizados en la presentación de versículos

- **`BibleVerseRow`:** Flujo tipográfico abierto directamente sobre el fondo Papel Cálido / Carbón Profundo (sin tarjetas ni bordes alrededor de versículos normales).
- Aplica `readerBodyTextStyle(..., useSerif = uiState.preferences.useSerifReadingFont)`, `readerHeadingTextStyle(..., useSerif)` y `readerLabelTextStyle(..., useSerif)` con interlineado `1.58x` y cifras tabulares (`tnum`).
- **Versículos guardados:** Indicador lateral sutil de `3.dp` en Ámbar (`tertiary`) + icono discreto de marcador, sin teñir el fondo completo.
- **Versículos resaltados (desde búsqueda/guardados):** Tinte suave `tertiaryContainer.copy(alpha = 0.45f)`.

---

## 6. Cambios realizados en selección y acciones contextuales

- Conserva `ripple(bounded = true)` de Fase 0 y añade `semantics { selected = isSelected }`.
- La selección activa usa `primaryContainer` con borde sutil `primary.copy(alpha = 0.5f)` y soporta selección múltiple.
- **`VerseSelectionActionBar`:** Barra contextual flotante sobria (`surfaceContainerHigh`, `AppShapes.card`, borde `outlineVariant`) con `FlowRow` y áreas táctiles mínimas de `48.dp` para todas las acciones reales: `Copiar`, `Compartir`, `Nota`, `Guardar` y `Cancelar`.

---

## 7. Cambios realizados en navegación entre capítulos

- Reemplazada la barra inferior pesada por **`ChapterNavigationFooter`**, un pie editorial discreto al final del capítulo con `OutlinedButton("Anterior")`, indicador tabular `"$chapter / $chapterCount"` y `FilledTonalButton("Siguiente")`, respetando estrictamente `hasPreviousChapter` / `hasNextChapter`.

---

## 8. Implementación de personalización tipográfica

- Creada la hoja compartida **`ReadingPersonalizationSheet`** (`core/designsystem/components/ReadingPersonalizationSheet.kt`), reutilizada tanto en `BibleReaderScreen` como en `SongDetailScreen`:
  - Vista previa realista en vivo.
  - Control de tamaño de fuente (`14..30sp`) con `Slider` + botones `A-`/`A+` de `48.dp`.
  - Selector `SegmentedControl` de **Tipografía de lectura** (`Sans Serif` / `Serif`).
  - Selector `SegmentedControl` de **Apariencia** (`Sistema` / `Claro` / `Oscuro`).
  - `verticalScroll` y `navigationBarsPadding()` para sobrevivir `fontScale` elevado.
  - Previews en modo claro y oscuro.

---

## 9. Persistencia de Serif/Sans Serif

- Añadida la propiedad `useSerifReadingFont: Boolean = false` en `UserPreferences` con clave DataStore `use_serif_reading_font` (`UserPreferencesRepository.kt`).
- Conectada mediante `BibleReaderIntent.UpdateUseSerifFont` y `SongDetailIntent.UpdateUseSerifFont`.
- Al activarse, cambia el texto de lectura a `ReadingSerifFontFamily` (`Newsreader`) sin alterar la tipografía de la interfaz general (`Google Sans Flex`).

---

## 10. Implementación del restablecimiento de preferencias

- Añadido `UserPreferencesRepository.resetReadingPreferences()`, que restablece exclusivamente `FONT_SIZE_SP (18f)`, `FONT_WEIGHT (400)`, `FONT_GRADE (0)` y `USE_SERIF_READING_FONT (false)`.
- **No modifica** versión bíblica, libro/capítulo actual, tema global, guardados ni apuntes.
- Accesible mediante el botón `"Restablecer"` en `ReadingPersonalizationSheet` (habilitado solo cuando difiere de los valores por defecto) con feedback inmediato vía Snackbar (`"Preferencias de lectura restablecidas"`).

---

## 11. Cambios realizados en el detalle musical (`SongDetailScreen.kt`)

- **`TopAppBar` limpio (3 acciones de `48.dp`):** `Bookmark` (teñido en Ámbar `tertiary` cuando está guardado), `Tune` (abre `ReadingPersonalizationSheet`) y `MoreVert` con `DropdownMenu` para `Compartir canto` y `Copiar letra`.
- **Cabecera editorial musical:** Columna centrada (`maxReadingWidth = 640.dp`) con badges sobrios (`HIMNO #N` / `CORO #N`, tonalidad en Ámbar suave `tertiaryContainer` con `MusicNote`, y categoría si existe), título protagonista (`headlineMedium`), subtítulo opcional en cursiva y divisor `0.5.dp`, dejando la primera estrofa visible de inmediato.
- **Letras (`SongStanzaView`):** Estrofas numeradas abiertas directamente sobre el fondo cálido con columna numérica tabular (`24.dp`) y bloque **`CORO`** destacado con barra lateral Índigo (`3.dp`) y contenedor `primaryContainer.copy(alpha = 0.45f)` para lectura congregacional inmediata.
- Reemplazado `dropLast(1)` por `SongType.singularLabel()`.
- Añadidos `@Preview` Light y Dark.

---

## 12. Tratamiento de audio, acordes y tonalidad según funcionalidades existentes

- **Audio:** En la inspección de `SongDetail`, `SongDetailViewModel` y repositorios de cantos se confirmó que **no existe reproducción de audio implementada para himnos/coros**; por respeto a la regla de no inventar funcionalidades ficticias, no se agregaron controles de reproducción.
- **Acordes y transposición:** No existe motor de transposición ni datos de acordes incrustados en `SongDetail`; **sí existe el metadato `tonality`**, que ahora se presenta de forma clara y destacada en la cabecera musical cuando está disponible.

---

## 13. Componentes reutilizados y nuevos

- **Reutilizados (Fase 1):** `AppSpacing`, `AppShapes`, `UnifiedSearchBar`, `EmptyStateView`, `SegmentedControl`, `GoogleSansFlexFontFamily`, `ReadingSerifFontFamily`.
- **Nuevo componente compartido:** `core/designsystem/components/ReadingPersonalizationSheet.kt`.

---

## 14. Archivos modificados, creados y eliminados

### Creados
- `app/src/main/java/com/huaman/bible_hymns_choruses/core/designsystem/components/ReadingPersonalizationSheet.kt` — Hoja compartida de personalización (tamaño, Sans/Serif, apariencia, restablecer).
- `app/src/test/java/com/huaman/bible_hymns_choruses/ReadingPreferencesTest.kt` — Pruebas unitarias de `useSerifReadingFont`, conmutación de familias y clamping `14..30sp`.
- `FASE_3_IMPLEMENTACION.md` — Este informe.

### Modificados
- `app/src/main/java/com/huaman/bible_hymns_choruses/core/datastore/UserPreferencesRepository.kt` — Propiedad `useSerifReadingFont`, `updateTypographySettings(..., useSerifReadingFont)` y `resetReadingPreferences()`.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/reader/BibleReaderContract.kt` — Intents `UpdateUseSerifFont` y `ResetReadingPreferences`.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/reader/BibleReaderViewModel.kt` — Manejo de `UpdateUseSerifFont` y `ResetReadingPreferences`.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/reader/BibleReaderScreen.kt` — Rediseño editorial completo del lector, versículos, acciones contextuales, pie de capítulos, selector de libros y conexión a `ReadingPersonalizationSheet`.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/songs/SongsContract.kt` — Estado `isTypographySheetVisible` e intents de personalización en `SongDetailIntent`.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/songs/SongDetailViewModel.kt` — Manejo de `ToggleTypographySheet`, `UpdateUseSerifFont`, `UpdateThemeMode` y `ResetReadingPreferences`.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/songs/SongDetailScreen.kt` — Rediseño musical completo con cabecera editorial, estrofas limpias, `CORO` destacado, menú overflow y `ReadingPersonalizationSheet`.

### Eliminados
- Ninguno.

---

## 15. Cambios en modelos, contratos o preferencias

- `UserPreferences`: añadido `useSerifReadingFont: Boolean = false` y constantes de valores por defecto (`DEFAULT_FONT_SIZE_SP`, `DEFAULT_FONT_WEIGHT`, `DEFAULT_FONT_GRADE`, `DEFAULT_USE_SERIF_FONT`).
- `BibleReaderIntent`: añadidos `UpdateUseSerifFont`, `ResetReadingPreferences`.
- `SongDetailUiState` / `SongDetailIntent`: añadidos `isTypographySheetVisible`, `ToggleTypographySheet`, `UpdateUseSerifFont`, `UpdateThemeMode`, `ResetReadingPreferences`.

---

## 16. Resultados de compilación y pruebas

- Comando ejecutado: `bash ./gradlew assembleDebug testDebugUnitTest --console=plain`
- **Resultado:** **`BUILD SUCCESSFUL`** (50 tareas ejecutadas/actualizadas, 0 errores; todos los tests unitarios aprobados: `ReadingPreferencesTest`, `ReaderTypographyHierarchyTest`, `ActiveAppTabPersistenceTest`, `DateFormatterAndSortingTest`, `NotesAudioPersistenceTest`, `ExampleUnitTest`).

---

## 17. Pruebas pendientes en dispositivo

Al no contar con emulador ni dispositivo físico en este entorno headless, queda pendiente verificar en dispositivo:
- Visualización en modo claro y oscuro de `BibleReaderScreen` y `SongDetailScreen` con Sans Serif y Serif (`Newsreader`).
- Persistencia tras cerrar y reabrir la app de `useSerifReadingFont` y comportamiento de `"Restablecer"`.
- Comportamiento en tablet/horizontal (`maxReadingWidth = 640.dp`), `fontScale` elevado y navegación con TalkBack.

---

## 18. Limitaciones conocidas

- `ReadingSerifFontFamily` (`Newsreader`) y `GoogleSansFlexFontFamily` dependen de Google Fonts en tiempo de ejecución con fallback automático del sistema (`FontFamily.Serif` / `FontFamily.SansSerif`) cuando no hay conexión o GMS.
- `SongsScreen`, `BookmarksScreen`, `NotesScreen` y `GlobalSearchScreen` permanecen deliberadamente sin rediseño profundo hasta la Fase 4.

---

## 19. Confirmación de fases anteriores intactas

Se conservan todas las correcciones de **Fase 0** (`ripple` en `BibleVerseRow`, áreas táctiles `>= 48.dp`, `KeepAliveTabContainer` accesible, estados vacíos e insets), el sistema visual **Fase 1** (`Papel Cálido & Índigo Sacro`, tokens y componentes) y la arquitectura de navegación + pantalla Inicio de **Fase 2**.

---

## 20. Confirmación de alcance

**No se ha iniciado la Fase 4.** Quedo a la espera de tu revisión y autorización para continuar.
