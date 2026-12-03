# Auditoría de Diseño y UX — Biblia, Himnos y Coros (`main`)

**Rama base auditada:** `main` (`937bf7e`)  
**Rama de auditoría:** `audit/ui-ux-main`  
**Alcance:** Auditoría integral de arquitectura visual, sistema de diseño, usabilidad, accesibilidad y experiencia de usuario sobre el estado real de `main` (sin modificaciones de código en esta fase).  
**Skills y referencias consultadas:**
- **Apple Design Skill** (`dickwu/apple-design-skill`: `SKILL.md`, `references/code-audit.md`, `references/hig/dark-mode.md`, `references/hig/tab-bars.md`).
- **Mobile iOS Design** (`wshobson/agents`: `mobile-ios-design/SKILL.md`, `references/hig-patterns.md`, `references/ios-navigation.md`).
- **Material 3 Expressive** (`.agent/skills/m3-expressive/SKILL.md` y `.agent/rules/m3-expressive.md` del proyecto).

---

## A. Diagnóstico General

### 1. Arquitectura y estado técnico actual
La aplicación presenta una arquitectura robusta, offline-first y bien estructurada en Kotlin + Jetpack Compose:
- **Capas y patrón:** MVI/MVVM unidireccional (`UiState`, `Intent`, `Effect`) con Hilt, casos de uso en `domain/usecase/`, dos bases de datos Room (`BibleHymnsDatabase` con FTS4 para Biblia multiversión RVR1960/RVC/TLA + Himnos/Coros, y `UserBookmarksDatabase` para Guardados y Apuntes multimedia) y Jetpack DataStore (`UserPreferencesRepository`).
- **Navegación (`core/navigation/AppRoute.kt`):** Navigation Compose type-safe (`@Serializable`) con 7 rutas: `BibleReaderRoute`, `SongsRoute`, `SongDetailRoute`, `BookmarksRoute`, `BookmarkDetailRoute`, `NoteEditorRoute` y `GlobalSearchRoute`.
- **Shell principal (`MainScaffold.kt` + `NavBarScrub.kt`):** `HorizontalFloatingToolbar` inferior de 4 pestañas (`Biblia`, `Cantos`, `Guardados`, `Apuntes`) con *drag-to-scrub* háptico, contenedores `KeepAliveTabContainer` para cambio instantáneo entre pestañas, un `FloatingActionButton` separado para `GlobalSearchRoute` y `FirstLaunchOnboardingSheet` en el primer arranque.
- **Theme (`ui/theme/Theme.kt`, `Color.kt`, `Type.kt`):** `MaterialExpressiveTheme` con `MotionScheme.expressive()`, `dynamicColor = true` por defecto en Android 12+, paleta estática púrpura/ciruela/rosa, control de barras del sistema (`WindowCompat.getInsetsController`), y escala tipográfica de 30 estilos en `GoogleSansFlexFontFamily` más estilos dinámicos de lectura (`readerBodyTextStyle`, `readerHeadingTextStyle`, `readerLabelTextStyle`).
- **Código huérfano:** `ui/home/HomeScreen.kt` (1,335 líneas) continúa presente en el repositorio sin ninguna conexión con `MainActivity` ni `MainScaffold`.

### 2. Evaluación crítica de calidad visual y UX
Con las últimas incorporaciones en `main` (Biblia multiversión con subtítulos, Apuntes con audio e imágenes, `BookmarkDetailScreen`, onboarding y *scrub* en la barra inferior), la aplicación ha ganado enorme valor funcional. Sin embargo, desde una perspectiva de **diseño de producto de alta gama (claridad, deferencia, coherencia y detalle)**:

1. **Complejidad visual creciente sin un lenguaje unificado:** La app mezcla múltiples patrones de M3 Expressive (`HorizontalFloatingToolbar` + `FAB`, `SplitButtonLayout`, `ToggleButton` morphing, `MaterialShapes.Clover4Leaf`/`Cookie9Sided`, tarjetas `secondaryContainer` dentro de `surfaceContainerHigh`, múltiples `FilledTonalIconButton` en barras superiores) que compiten por la atención del usuario en lugar de ceder protagonismo a las Escrituras, los himnos y las notas personales.
2. **Problemas reales de accesibilidad y ergonomía táctil:**
   - `KeepAliveTabContainer` oculta pestañas con `alpha = 0f` y bloquea toques, pero **no las oculta del árbol de accesibilidad**, exponiendo contenido invisible a TalkBack y navegación por teclado.
   - Múltiples botones de acción (`36.dp` en `BookmarkCard` y `NoteCard`, `28.dp` en miniaturas de imagen, `40.dp` en `VerseSelectionActionBar`) quedan por debajo del mínimo recomendado de `48.dp` (Android) / `44.pt` (Apple HIG).
   - `BibleVerseRow` mantiene `indication = null`, eliminando el feedback visual al pulsar.
3. **Saturación en barras y controles:** `SongDetailScreen` acumula **5** `FilledTonalIconButton` en su `TopAppBar`; `VerseSelectionActionBar` intenta meter **6** elementos en una sola fila flotante; `SongsScreen` mantiene **2** campos de búsqueda paralelos (`ExpressiveSearchPill`).
4. **Inconsistencias y huecos en estados límite:** Faltan estados vacíos en `SongsScreen` y `GlobalSearchScreen`; `BookmarkDetailScreen` y `NoteEditorScreen` tienen comportamientos distintos al editar/salir; `material3-adaptive-navigation-suite` sigue declarada en `libs.versions.toml` sin utilizarse para tablets/plegables.

---

## B. Análisis por Pantalla

### 1. Shell de Navegación (`MainScaffold.kt`, `NavBarScrub.kt`, `FirstLaunchOnboardingSheet.kt`)

- **Qué funciona correctamente:**
  - Separación clara entre los 4 destinos principales en `HorizontalFloatingToolbar` y el acceso rápido de búsqueda en un `FAB` dedicado (resuelve la ambigüedad anterior de tener `Buscar` como tab + botón Atrás).
  - *Drag-to-scrub* (`NavBarScrub.kt`) con feedback háptico diferenciado (`SegmentTick` al deslizar, `ContextClick` al confirmar).
  - `FirstLaunchOnboardingSheet` conciso, honesto y de un solo paso con el logo real de la app.
- **Problemas encontrados:**
  1. **Fuga de accesibilidad en `KeepAliveTabContainer` (`MainScaffold.kt:526-558`):** Las pestañas inactivas permanecen montadas con `alpha = 0f` y solo interceptan eventos de puntero (`PointerEventPass.Initial`), pero no aplican `Modifier.semantics { invisibleToUser() }` ni las excluyen de foco/TalkBack.
  2. **Tab inicial no restaurado (`MainScaffold.kt:212-220`):** `activeTab` inicia siempre en `ActiveAppTab.BIBLE` ignorando `lastActiveTab` guardado en `UserPreferencesRepository`.
  3. **Riesgo de desbordamiento en barra inferior (`MainScaffold.kt:448-518`):** `HorizontalFloatingToolbar` (4 items) + `8.dp` + `FAB (56.dp)` comparten una sola fila horizontal; con escalado de texto grande (`fontScale >= 1.3`) en pantallas compactas (`360dp`), la etiqueta activa puede comprimirse o recortarse.
  4. **Sin adaptación a pantallas medianas/grandes:** No hay `NavigationRail` ni soporte `Medium`/`Expanded` pese a tener `material3-adaptive-navigation-suite`.
  5. **Detalles en `FirstLaunchOnboardingSheet.kt`:** El botón `"Comenzar"` usa `Icons.Rounded.Bookmark` (semánticamente ajeno a iniciar), y el contenido del sheet no tiene `verticalScroll`, pudiendo cortarse en pantallas pequeñas con texto grande.
- **Mejoras recomendadas:**
  - Ocultar semánticamente y de foco las pestañas inactivas en `KeepAliveTabContainer` (o usar `SaveableStateHolder` con `NavHost` estándar si no se requiere pre-montaje simultáneo).
  - Añadir `verticalScroll` en `FirstLaunchOnboardingSheet` y usar un icono coherente (`ArrowForward` o sin icono).
  - Incorporar soporte adaptativo (`NavigationRail` en anchos `>= 600.dp`).

---

### 2. Lector Bíblico (`BibleReaderScreen.kt`)

- **Qué funciona correctamente:**
  - Cambio instantáneo de versión (`RVR1960`, `RVC`, `TLA`) mediante `VersionPickerSheet`.
  - Jerarquía editorial real dentro del capítulo gracias a `readerHeadingTextStyle` (títulos de sección) y `readerLabelTextStyle` (epígrafes de Salmos).
  - `PersonalizationSettingsSheet` ya integra tamaño de fuente y selector de tema (`Auto`, `Claro`, `Oscuro`) con vista previa en vivo.
  - `VerseNoteSheet` maneja correctamente `WindowInsets.ime` y `imePadding()`.
- **Problemas encontrados:**
  1. **Sin feedback visual de pulsación (`BibleReaderScreen.kt:493`):** `BibleVerseRow` sigue usando `indication = null`.
  2. **Barra contextual `VerseSelectionActionBar` sobrecargada (`BibleReaderScreen.kt:598-682`):** Contiene 6 elementos en una sola fila horizontal (`contador`, `Copiar 40dp`, `Compartir 40dp`, `Nota`, `Guardar`, `Cerrar 40dp`). En pantallas de `360dp` o con `fontScale > 1.1`, los botones `"Nota"` y `"Guardar"` quedan muy apretados y los `IconButton` de `40.dp` están por debajo del mínimo táctil de `48.dp`.
  3. **Carga visual excesiva por fila (`BibleReaderScreen.kt:465-503`):** Cuatro fondos distintos en `BibleVerseRow` (`primaryContainer`, `tertiaryContainer`, `secondaryContainer`, `surfaceContainerLowest`); cuando hay varios versículos guardados seguidos, la página pierde limpieza visual.
  4. **Selector de libros rígido (`BookChapterPickerSheet`, líneas 685-852):** Alturas fijas (`340.dp` / `380.dp`) y sin filtro de búsqueda rápida por nombre de libro.
  5. **Desfase entre rango de slider y repositorio:** `PersonalizationSettingsSheet` limita `14f..28f` mientras `UserPreferencesRepository` soporta `14f..30f`; además el sheet carece de `verticalScroll`.
  6. **Sin estados de carga/vacío ni título de capítulo inicial:** Si el capítulo está cargando o vacío, no hay estado informativo; tampoco hay una cabecera tipográfica editorial al inicio del capítulo (p. ej. `"Génesis 1"`).
- **Mejoras recomendadas:**
  - Restaurar `ripple(bounded = true)` en `BibleVerseRow` y usar un indicador lateral sutil para versículos guardados (reservando el fondo tintado para selección activa y resaltado de búsqueda).
  - Reorganizar `VerseSelectionActionBar` con áreas táctiles de `48.dp` (p. ej. iconos con tooltip/etiqueta clara o menú compacto) para evitar compresión en `360dp`.
  - Hacer `BookChapterPickerSheet` y `PersonalizationSettingsSheet` adaptables en altura con scroll y buscador de libro.

---

### 3. Catálogo de Himnos y Coros (`SongsScreen.kt`)

- **Qué funciona correctamente:**
  - `ExpressiveSearchPill` (`BasicTextField` custom) evita el truncamiento de placeholders que ocurría con `OutlinedTextField`.
  - Filtro instantáneo por tonalidad musical y separación clara entre `Himnos` y `Coros`.
- **Problemas encontrados:**
  1. **Sin estado vacío (`SongsScreen.kt:210-228`):** Si una búsqueda por título/letra o combinación con tonalidad no devuelve resultados, la lista queda completamente en blanco sin mensaje ni botón `"Limpiar filtros"`.
  2. **Doble barra de búsqueda paralela (`SongsScreen.kt:136-175`):** `Ir al N.º` (37%) y `Buscar título o letra` (63%) en la misma fila duplican la intención de búsqueda y reducen el espacio cómodo de escritura.
  3. **Ruido decorativo en listas largas (`SongsScreen.kt:208-273`):** `MaterialShapes.Clover4Leaf` y `Cookie9Sided` en cada una de las 222+ tarjetas de himnos y 240+ de coros recargan la vista y restan serenidad tipográfica.
  4. **Ausencia de indicador de guardado:** No muestra si un himno o coro ya está en `Guardados`.
- **Mejoras recomendadas:**
  - Añadir estado vacío accionable cuando `displayedSongs.isEmpty() && !uiState.isLoading`.
  - Unificar la búsqueda en un campo inteligente único (detectando números como `"104"` o `"#104"` para ofrecer salto directo `"Ir al #104"`).
  - Sustituir las formas orgánicas repetidas por un badge numérico limpio y legible (números tabulares, esquina sutil de `12.dp`).

---

### 4. Detalle de Himno / Coro (`SongDetailScreen.kt`)

- **Qué funciona correctamente:**
  - Buena diferenciación entre estrofas y bloque `CORO`, más acción nativa de compartir (`Share`).
- **Problemas encontrados:**
  1. **TopAppBar saturada (`SongDetailScreen.kt:95-196`):** Contiene **5** `FilledTonalIconButton` (`TextDecrease`, `TextIncrease`, `ContentCopy`, `Share`, `Bookmark`) además de la flecha de retorno. En pantallas móviles estándar el título `"Himno #104"` queda comprimido y los 5 círculos tonales compiten visualmente.
  2. **Controles tipográficos desconectados:** Sigue usando botones `+`/`-` aislados en lugar de abrir la misma `PersonalizationSettingsSheet` (tamaño + tema claro/oscuro) que el lector bíblico.
  3. **Hero Header pesado (`SongDetailScreen.kt:223-316`):** Repite el número `#104` en grande dentro de `Clover4Leaf`/`Cookie9Sided` sobre una tarjeta `primaryContainer` voluminosa, empujando las primeras estrofas hacia abajo.
  4. **Singularización frágil (`SongDetailScreen.kt:98, 159`):** `song.type.label.dropLast(1)` para obtener `"Himno"` / `"Coro"`.
- **Mejoras recomendadas:**
  - Reducir las acciones del `TopAppBar` a **Guardar**, **Personalización (`Aa`)** y un menú/acción de **Compartir / Copiar**, sin fondo tonal pesado en cada icono.
  - Simplificar la cabecera del canto a un bloque editorial limpio para que la primera estrofa sea visible inmediatamente sin hacer scroll.

---

### 5. Guardados y Detalle de Guardado (`BookmarksScreen.kt`)

- **Qué funciona correctamente:**
  - Flujo completo: filtros por categoría + orden cronológico + año/mes, cápsula de fecha (`"25dic 2025"`), deshacer borrado (`ShowUndoDelete`), compartir y pantalla dedicada `BookmarkDetailScreen` con salto directo `"Ir al capítulo completo"` / `"Abrir canto completo"`.
- **Problemas encontrados:**
  1. **Áreas táctiles insuficientes en `BookmarkCard` (`BookmarksScreen.kt:362-391`):** Los 3 `IconButton` (`Edit`, `Share`, `DeleteOutline`) tienen `Modifier.size(36.dp)` — por debajo del mínimo de `48.dp` y muy juntos (`2.dp` de separación), facilitando toques accidentales en `DeleteOutline`.
  2. **Header vertical extenso (`BookmarksScreen.kt:117-238`):** Título + fila de `ToggleButton` + fila de `FilterChip` de orden/año/mes ocupan un bloque alto fijo antes de mostrar el primer guardado.
  3. **Cromatismo no aprovechado:** `BookmarkItem.colorHex` sigue sin reflejarse en la tarjeta ni en el detalle.
  4. **Edición de nota sin protección al salir (`BookmarkDetailScreen`, líneas 464-517):** Si el usuario edita una nota y pulsa `Volver`, descarta los cambios sin aviso.
- **Mejoras recomendadas:**
  - Aumentar las áreas táctiles a `48.dp` o mover `Editar` / `Compartir` / `Eliminar` a un menú contextual (`MoreVert`) + gesto *swipe-to-dismiss* con Deshacer, dejando la tarjeta mucho más limpia.
  - Compactar la fila de filtros de fecha en un selector único o colapsable cuando no esté en uso.

---

### 6. Apuntes Multimedia (`NotesScreen.kt`)

- **Qué funciona correctamente:**
  - Excelente funcionalidad offline: notas con título, cuerpo, múltiples grabaciones de voz AAC con reproductor inline (`AudioAttachmentRow`), múltiples imágenes (`ResponsiveImageThumbnail` + `ProportionalImagePreviewDialog`), filtros de fecha y deshacer borrado.
- **Problemas encontrados:**
  1. **Botones por debajo del mínimo táctil:** En `NoteCard` (`NotesScreen.kt:690-709`), `Edit` y `DeleteOutline` miden `36.dp`; en `ResponsiveImageThumbnail` (`NotesScreen.kt:836`), el botón de quitar imagen mide `28.dp` (`16.dp` de icono) sobre la esquina de la foto.
  2. **Botón `Edit` redundante en `NoteCard`:** Tocar la tarjeta ya abre el editor (`onClick`), por lo que el icono de lápiz arriba a la derecha duplica la acción y satura la cabecera de la tarjeta.
  3. **Pérdida silenciosa de borrador en `NoteEditorScreen` (`NotesScreen.kt:400-416`):** Si el usuario escribe un apunte o graba un audio y pulsa `ArrowBack` sin pulsar `Guardar`, pierde el trabajo sin confirmación (aunque sí cancela la grabación activa).
  4. **Uso de `LocalConfiguration.current.screenWidthDp` (`NotesScreen.kt:783, 857`):** En modo multiventana o plegables, `screenWidthDp` refleja la configuración global y puede diferir del ancho real del contenedor/ventana.
- **Mejoras recomendadas:**
  - Eliminar el botón redundante `Edit` en `NoteCard`, llevar `DeleteOutline` (o menú `MoreVert`) a `48.dp` y ampliar el área táctil del botón quitar en miniaturas.
  - Añadir diálogo de confirmación si hay cambios sin guardar al salir de `NoteEditorScreen`.

---

### 7. Búsqueda Universal (`GlobalSearchScreen.kt`)

- **Qué funciona correctamente:**
  - Enfoque automático del teclado al abrir desde el FAB, atajos directos (`Acceso Directo`) y resultados FTS4 tabulados por sección.
- **Problemas encontrados:**
  1. **Sin estado vacío cuando no hay resultados (`GlobalSearchScreen.kt:182-300`):** Cuando `uiState.query.isNotBlank()` y `!uiState.isSearching` no producen coincidencias, la pantalla queda vacía debajo de los chips de pestaña.
  2. **Padding inferior sin contemplar insets (`GlobalSearchScreen.kt:184`):** Solo usa `vertical = 12.dp`, sin `navigationBarsPadding()` ni `imePadding()`, por lo que los últimos resultados quedan pegados o parcialmente ocultos tras la barra de navegación del sistema o el teclado.
  3. **Bug potencial en `highlightTerms` (`GlobalSearchScreen.kt:489-525`):** Calcula índices sobre `normText` (normalizado) y los aplica directamente sobre `text` original; además usa `primaryContainer` como fondo inline sobre palabras sueltas.
  4. **`LinearWavyProgressIndicator` innecesario** (línea 149) para búsquedas locales instantáneas.
- **Mejoras recomendadas:**
  - Añadir estado vacío claro (diferenciando `"Sin resultados"` de `"Sin resultados en esta pestaña"` con botón `"Ver en Todo"` / `"Limpiar búsqueda"`).
  - Aplicar `navigationBarsPadding()` / `imePadding()` al contenedor de resultados.
  - Mapear los rangos de resaltado de forma segura y usar negrita + color `primary` en lugar de bloques `primaryContainer`.

---

## C. Problemas Priorizados

### Críticos (perjudican la usabilidad o accesibilidad)
1. **Pestañas ocultas accesibles para TalkBack/teclado (`MainScaffold.kt:526-558`):** `KeepAliveTabContainer` solo oculta visualmente (`alpha = 0f`) y bloquea puntero, pero no oculta semánticamente las pestañas inactivas.
2. **Áreas táctiles menores a `48.dp` (`BookmarksScreen.kt:362-391`, `NotesScreen.kt:690-709, 836`, `BibleReaderScreen.kt:632, 646, 676`):** Botones de `28.dp`, `36.dp` y `40.dp` incumplen las guías mínimas de accesibilidad táctil (44pt Apple HIG / 48dp Android).
3. **Ausencia de estados vacíos en `SongsScreen` y `GlobalSearchScreen`:** Búsquedas sin coincidencias dejan la pantalla en blanco sin explicación ni acción de recuperación.
4. **Falta de `navigationBarsPadding()` / `imePadding()` en `GlobalSearchScreen.kt:182-186`:** El último resultado puede quedar tapado por la barra del sistema o teclado.

### Altos (afectan considerablemente la experiencia)
5. **TopAppBar saturada en `SongDetailScreen.kt:95-196`:** 5 `FilledTonalIconButton` comprimen el título y omiten la hoja unificada de personalización (`PersonalizationSettingsSheet`).
6. **`VerseSelectionActionBar` apretada en móviles compactos (`BibleReaderScreen.kt:598-682`):** 6 elementos en una sola fila horizontal.
7. **Sin confirmación de cambios sin guardar al salir de `NoteEditorScreen` (`NotesScreen.kt:400-416`) y `BookmarkDetailScreen` (`BookmarksScreen.kt:504-517`).**
8. **Eliminación de feedback táctil visual (`indication = null`) en `BibleVerseRow` (`BibleReaderScreen.kt:493`).**
9. **Ausencia de diseño adaptativo para tablets/plegables:** `material3-adaptive-navigation-suite` está declarada en `libs.versions.toml` pero sin uso; `BookChapterPickerSheet` tiene alturas fijas (`340.dp`/`380.dp`).
10. **Ruido decorativo repetitivo (`MaterialShapes.Clover4Leaf`/`Cookie9Sided`) en `SongsScreen` y `SongDetailScreen`**, además de doble campo de búsqueda en `SongsScreen`.

### Medios (inconsistencias visuales o de interacción)
11. **`activeTab` en `MainScaffold.kt:212` no restaura `lastActiveTab` persistido en DataStore.**
12. **Riesgo de desfase en `highlightTerms` (`GlobalSearchScreen.kt:489-525`).**
13. **Inconsistencia entre rango tipográfico en UI (`14..28sp`) y DataStore (`14..30sp`),** y falta de `verticalScroll` en `PersonalizationSettingsSheet` y `FirstLaunchOnboardingSheet`.
14. **Cabeceras heterogéneas entre pantallas** (`SplitButtonLayout`, `headlineMediumEmphasized`, `TopAppBar` con 5 botones, `Row` manual en `GlobalSearchScreen`).
15. **`BookmarkItem.colorHex` almacenado pero nunca renderizado.**
16. **Código huérfano:** `ui/home/HomeScreen.kt` (1,335 líneas) sin usar.

### Bajos (detalles de refinamiento)
17. **Icono `Bookmark` en botón `"Comenzar"` de `FirstLaunchOnboardingSheet.kt:190`.**
18. **Singularización frágil `dropLast(1)` en `SongDetailScreen.kt:98, 159`.**
19. **Dependencia de `GoogleSansFlex` vía GMS sin fuentes locales empaquetadas en `res/font/`.**
20. **Uso de `LocalConfiguration.current.screenWidthDp` en `NotesScreen.kt:783, 857` en lugar de `BoxWithConstraints` / `LocalWindowInfo`.**

---

## D. Propuesta de Sistema de Diseño (Inspiración Apple + Nativo Android)

**Tesis de diseño:** *"Un entorno de lectura, alabanza y estudio sereno y editorial, donde la tipografía y la calma visual ceden todo el protagonismo a la Palabra, los cantos y los apuntes."*

- **Paleta de colores (*Papel Cálido & Índigo Sacro*, `dynamicColor = false` por defecto):**
  - **Modo Claro:** Fondo `#FAF8F5` (marfil cálido), Tarjetas/Modales `#FFFFFF`, Superficie sutil `#F2EFE9`, Texto principal `#1A1A1C` (~15:1), Texto secundario `#5C5B60` (~6.3:1), Acento único `#2D4B73` (~8.6:1), Contenedor suave `#E8EFF7`, Acento guardados `#B58328`, Divisores `#E2DFD7`.
  - **Modo Oscuro:** Fondo `#121316` (carbón profundo, sin `#000000`), Tarjetas/Modales `#1C1D22`, Superficie sutil `#25272E`, Texto principal `#ECEAE4` (~13:1), Texto secundario `#A2A0A8` (~6.5:1), Acento `#8BB3E8` (~8.2:1), Contenedor suave `#1F3047`, Acento guardados `#E0B45C`, Divisores `#2E3038`.
- **Tipografía:** Mantener `Google Sans Flex` (con respaldo local en `res/font/`) y una escala clara: Display/Editorial (`28sp` SemiBold) para títulos de sección/capítulo, `16sp` Medium para títulos de tarjeta, `15sp` Regular para cuerpo UI, `13sp` para metadatos y `14–30sp` con `lineHeight = 1.58x` y cifras tabulares (`tnum`) en lectura.
- **Espaciado y formas:** Grilla base `4.dp` (`8 / 12 / 16 / 20 / 24`), márgenes `16.dp`–`20.dp` en móvil y lectura acotada (`maxWidth = 640.dp`) en tablets. Escala de radios coherente (`8 / 12 / 16 / 24 dp`) respetando `inner = outer - padding`, eliminando formas orgánicas (`Clover4Leaf`/`Cookie9Sided`) en listas densas.
- **Controles, navegación y modales:** Áreas táctiles mínimas de `48.dp`, `IconButton` limpios en `TopAppBar` (máximo 2–3 acciones visibles + menú overflow), búsqueda unificada en `SongsScreen`, barra de navegación adaptativa (`NavigationSuiteScaffold` con `NavigationRail` en tablets), y `ModalBottomSheet` con `DragHandle` y scroll interno para tolerar escalado de texto grande.
- **Animaciones:** Transiciones discretas (`180ms`–`220ms`, sin rebote en color/opacidad) y eliminación de indicadores ondulados continuos (`LinearWavyProgressIndicator`).

---

## E. Plan de Implementación

| Fase | Objetivo | Prioridad | Pantallas / Archivos Afectados | Dependencias |
|---|---|---|---|---|
| **Fase 0: Correcciones Críticas y Limpieza** | Corregir accesibilidad en `KeepAliveTabContainer`, ampliar áreas táctiles a `48.dp`, restaurar `ripple` en `BibleVerseRow`, añadir estados vacíos en `SongsScreen` y `GlobalSearchScreen`, corregir insets en búsqueda, restaurar `lastActiveTab` y eliminar `ui/home/HomeScreen.kt`. | **Crítica** | `MainScaffold.kt`, `BibleReaderScreen.kt`, `SongsScreen.kt`, `GlobalSearchScreen.kt`, `BookmarksScreen.kt`, `NotesScreen.kt`, `HomeScreen.kt` | Ninguna |
| **Fase 1: Sistema de Diseño Base** | Definir paleta *Papel Cálido & Índigo Sacro* (claro/oscuro), tokens de espaciado/radios, fuentes locales de respaldo y componentes reutilizables (`AppearanceSheet`, `EmptyStateView`, `UnifiedSearchBar`). | **Alta** | `ui/theme/Color.kt`, `Theme.kt`, `Type.kt`, `core/designsystem/` | Fase 0 |
| **Fase 2: Navegación y Adaptabilidad** | Integrar `NavigationSuiteScaffold` para tablets/plegables, refinar barra inferior flotante para `fontScale` alto y unificar cabeceras de sección. | **Alta** | `MainScaffold.kt`, `NavBarScrub.kt`, `FirstLaunchOnboardingSheet.kt` | Fase 1 |
| **Fase 3: Rediseño de Lector y Detalle de Canto** | Simplificar header de `BibleReaderScreen`, reorganizar `VerseSelectionActionBar`, añadir buscador y altura flexible en `BookChapterPickerSheet`, reducir acciones en `SongDetailScreen` y conectarlo a `AppearanceSheet`. | **Alta** | `BibleReaderScreen.kt`, `SongDetailScreen.kt`, `UserPreferencesRepository.kt` | Fases 1–2 |
| **Fase 4: Rediseño de Catálogo, Guardados, Apuntes y Búsqueda** | Unificar buscador de `SongsScreen`, limpiar tarjetas de lista, añadir confirmación de salida en `NoteEditorScreen`/`BookmarkDetailScreen`, mostrar `colorHex` en guardados y corregir `highlightTerms`. | **Media** | `SongsScreen.kt`, `BookmarksScreen.kt`, `NotesScreen.kt`, `GlobalSearchScreen.kt` | Fases 1–2 |

---

## F. Recomendaciones Técnicas para Jetpack Compose

1. **Aislamiento de accesibilidad en `KeepAliveTabContainer`:** En `MainScaffold.kt`, además de bloquear puntero en pestañas inactivas, aplicar `Modifier.clearAndSetSemantics { invisibleToUser() }` (y `focusProperties { canFocus = isActive }`) para que TalkBack y teclado solo interactúen con la pestaña activa.
2. **Áreas táctiles de `48.dp` sin inflar el diseño visual:** En tarjetas densas (`BookmarkCard`, `NoteCard`, `VerseSelectionActionBar`), usar `minimumInteractiveComponentSize()` o `Box(Modifier.size(48.dp))` con icono de `20.dp` centrado, manteniendo la ligereza visual con hit-target completo.
3. **Navegación adaptativa nativa:** Aprovechar `androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold` (ya en `libs.versions.toml`) para convertir la barra inferior en `NavigationRail` en pantallas `>= 600.dp`.
4. **Hoja de apariencia compartida:** Extraer `PersonalizationSettingsSheet` a `core/designsystem/` para reutilizarla en `BibleReaderScreen` y `SongDetailScreen`, unificando el rango `14f..30f` con `UserPreferencesRepository`.
5. **Confirmación de borrador en editores:** Usar `BackHandler(enabled = hasUnsavedChanges)` en `NoteEditorScreen` y en modo edición de `BookmarkDetailScreen` para evitar pérdida accidental de notas y audios.
6. **Resaltado seguro en `GlobalSearchScreen`:** Mapear índices carácter a carácter al normalizar diacríticos antes de aplicar `SpanStyle` sobre el texto original, evitando desfases.
