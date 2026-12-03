# FASE 1 — Implementación del Sistema de Diseño Visual

**Rama de trabajo:** `audit/ui-ux-main`  
**Identidad visual:** Papel Cálido & Índigo Sacro  
**Referencias:** `AUDITORIA_UI_UX.md` y `FASE_0_IMPLEMENTACION.md`

---

## A. Resumen

Se construyeron los fundamentos del sistema de diseño **Papel Cálido & Índigo Sacro** en Jetpack Compose sobre la infraestructura existente de Material 3 Expressive, DataStore y MVI/MVVM, sin rediseñar pantallas individuales ni revertir ninguna corrección de la Fase 0:

- Paleta semántica completa en modo claro y modo oscuro (`ui/theme/Color.kt` y `ui/theme/Theme.kt`) con **Dynamic Color desactivado por defecto** (`dynamicColor = false`) para garantizar coherencia cromática en todos los dispositivos.
- Escala tipográfica refinada en `ui/theme/Type.kt` manteniendo `Google Sans Flex` para UI y añadiendo `ReadingSerifFontFamily` (`Newsreader`) como familia Serif opcional preparada para lectura bíblica, con interlineado `1.58x`, cifras tabulares (`tnum`) y rango `14..30sp`.
- Tokens reutilizables de espaciado (`AppSpacing`) y formas (`AppShapes`) conectados al tema global (`MaterialExpressiveTheme`).
- Componentes base reutilizables desacoplados en `core/designsystem/components/`: `UnifiedSearchBar`, `EmptyStateView` y `SegmentedControl`, todos con `@Preview` en modo claro y oscuro.
- Integración limpia de `PersonalizationSettingsSheet` con el rango `14..30sp`, scroll vertical accesible y etiqueta clara `"Sistema"` para `ThemeMode.SYSTEM`.

---

## B. Paleta (Papel Cálido & Índigo Sacro)

Definida en `app/src/main/java/com/huaman/bible_hymns_choruses/ui/theme/Color.kt` y mapeada a roles semánticos completos de `lightColorScheme` / `darkColorScheme` en `ui/theme/Theme.kt`:

| Rol semántico | Tema Claro | Tema Oscuro | Contraste / Uso |
|---|---|---|---|
| `background` / `surface` / `surfaceContainerLowest` | `#FAF8F5` | `#121316` | Fondo principal (Papel Cálido / Carbón Profundo) |
| `surfaceContainerLow` / `surfaceContainerHigh` | `#FFFFFF` | `#1C1D22` | Tarjetas principales y hojas modales |
| `surfaceContainer` | `#F2EFE9` | `#25272E` | Superficie secundaria sutil (inputs, chips, vistas previas) |
| `surfaceContainerHighest` | `#EDE9E1` | `#2C2F38` | Cápsulas y controles de mayor contraste |
| `onBackground` / `onSurface` | `#1A1A1C` | `#ECEAE4` | Texto principal (~16.5:1 claro / ~15.4:1 oscuro) |
| `onSurfaceVariant` | `#5C5B60` | `#A2A0A8` | Texto secundario (~6.4:1 claro / ~7.3:1 oscuro) |
| `primary` / `onPrimary` | `#2D4B73` / `#FFFFFF` | `#8BB3E8` / `#0E2340` | Acento principal Índigo Sacro (~8.3:1 / ~8.9:1) |
| `primaryContainer` / `onPrimaryContainer` | `#E8EFF7` / `#142742` | `#1F3047` / `#DCE8F8` | Primary Soft (~12.7:1 / ~10.5:1) |
| `secondary` / `secondaryContainer` | `#546273` / `#ECEFF3` | `#B6C2D1` / `#252A34` | Controles y contenedores secundarios sobrios |
| `tertiary` / `tertiaryContainer` | `#B58328` / `#F6EBD4` | `#E0B45C` / `#3F3014` | Accent Warm (Ámbar sacro) |
| `outline` / `outlineVariant` | `#C8C3B8` / `#E2DFD7` | `#454854` / `#2E3038` | Bordes interactivos y divisores |
| `error` / `errorContainer` | `#B3261E` / `#F9DEDC` | `#F2B8B5` / `#8C1D18` | Estados de error coherentes |

- Se verificó que existen **0 colores `Color(0x...)` hardcodeados** en `presentation/` y `core/designsystem/`.
- Se actualizó `splash_background` en `res/values/colors.xml` a `#FF121316` para alinear el arranque con el fondo oscuro.

---

## C. Tipografía

Archivo: `app/src/main/java/com/huaman/bible_hymns_choruses/ui/theme/Type.kt`

- **Familia principal de UI:** `GoogleSansFlexFontFamily` vía `GoogleFont.Provider` (con fallback automático del sistema a `FontFamily.SansSerif` cuando no hay GMS).
- **Familia Serif para lectura bíblica:** `ReadingSerifFontFamily` (`Newsreader` vía `GoogleFont.Provider` con fallback Serif), expuesta de forma opcional mediante `useSerif: Boolean = false` en `readerBodyTextStyle`, `readerHeadingTextStyle` y `readerLabelTextStyle`, sin imponerse sobre la interfaz general.
- **Escala tipográfica de UI:**
  - Display (`headlineMedium`): `28sp / 34sp` SemiBold (`-0.2sp` tracking).
  - Section Title (`titleLarge`): `20sp / 26sp` SemiBold.
  - Card / Row Title (`titleMedium`): `16sp / 22sp` Medium.
  - Body (`bodyLarge`): `15sp / 21sp` Regular.
  - Supporting (`bodyMedium`): `13sp / 18sp` Regular.
  - Caption (`bodySmall` / `labelMedium`): `12sp / 16sp` Medium.
  - Sin pesos `Light` ni `Thin`.
- **Lectura bíblica (`readerBodyTextStyle`):** Rango `14..30sp`, `lineHeight = fontSize * 1.58f`, `fontFeatureSettings = "tnum"`, totalmente compatible con `ReaderTypographyHierarchyTest`.
- **Fuentes locales (`res/font/`):** No se descargaron archivos `.ttf` externos sin verificación manual de licencia en esta fase; se conserva el mecanismo oficial de `ui-text-google-fonts` con fallback del sistema. Esta limitación queda documentada para incorporar fuentes empaquetadas verificadas si se requiere garantía tipográfica 100% offline en dispositivos sin Google Play Services.

---

## D. Tokens

- **`core/designsystem/tokens/Spacing.kt` (`AppSpacing`):**
  - Escala base `4.dp`: `xSmall (4.dp)`, `small (8.dp)`, `mediumSmall (12.dp)`, `medium (16.dp)`, `large (20.dp)`, `xLarge (24.dp)`, `xxLarge (32.dp)`.
  - Constantes de composición y ergonomía: `mobileHorizontalMargin (16.dp)`, `expandedHorizontalMargin (24.dp)`, `maxReadingWidth (640.dp)`, `minTouchTarget (48.dp)`, `primaryButtonHeight (48.dp)`, `primaryIconSize (24.dp)`, `secondaryIconSize (18.dp)`.
- **`core/designsystem/tokens/Shapes.kt` (`AppShapes`):**
  - `chip` / `badge`: `8.dp`; `button` / `input`: `12.dp`; `card`: `16.dp`; `modalSheet`: `24.dp` superiores; `dialog`: `24.dp`.
  - `AppShapes.materialShapes` conectado directamente a `MaterialExpressiveTheme(shapes = AppShapes.materialShapes)`.

---

## E. Componentes

Ubicados en `core/designsystem/components/`, todos con previews Light y Dark:
1. **`UnifiedSearchBar.kt`:** Barra de búsqueda controlada externamente (`heightIn(min = 50.dp)`), superficie `surfaceContainer`, radio `AppShapes.input` (`12.dp`), icono de búsqueda, placeholder configurable, botón de limpieza de `48.dp`, borde diferenciado en foco/reposo, soporte IME y semántica accesible. Preparada para integración en fases posteriores sin alterar aún los buscadores actuales.
2. **`EmptyStateView.kt`:** Componente genérico de estado vacío (icono opcional, título, descripción, acción opcional `FilledTonalButton` de `48.dp`, alineación configurable). Se mantiene preparado para fases posteriores sin tocar los estados vacíos ya validados en Fase 0.
3. **`SegmentedControl.kt`:** Selector segmentado reutilizable construido sobre `SingleChoiceSegmentedButtonRow` y `SegmentedButton` oficiales de Material 3, con `SegmentedOption<T>` (etiqueta e icono opcional) y altura mínima táctil de `48.dp`.

---

## F. Tema y preferencias

- **Flujo único y sin duplicaciones:** `MainActivity` observa `appViewModel.themeMode` (derivado de `UserPreferencesRepository.userPreferencesFlow` en DataStore) y lo pasa a `ExpressiveAppTheme(themeMode = themeMode)` → `BiblehymnschorusesTheme(darkTheme = useDarkTheme, dynamicColor = false)`.
- **Modos soportados:**
  - `ThemeMode.SYSTEM`: delega en `isSystemInDarkTheme()` respetando cambios del sistema en caliente sin recrear la Activity.
  - `ThemeMode.LIGHT`: aplica exclusivamente `LightColorScheme` (Papel Cálido & Índigo Sacro).
  - `ThemeMode.DARK`: aplica exclusivamente `DarkColorScheme` (Carbón Profundo & Índigo Sacro).
- **`PersonalizationSettingsSheet` (`BibleReaderScreen.kt`):** Se conservó la hoja existente sin duplicarla; se añadió `verticalScroll(rememberScrollState())`, se ajustó el rango del slider de `14f..28f` a `14f..30f` (alineado con DataStore), se usó `surfaceContainer` con radio `16.dp` en la caja de vista previa y se renombró la etiqueta de `ThemeMode.SYSTEM` a `"Sistema"`.

---

## G. Compatibilidad con Fase 0

Todas las correcciones de la Fase 0 permanecen intactas:
- Aislamiento de accesibilidad y foco (`hideFromAccessibility()` + `focusProperties`) en `KeepAliveTabContainer`.
- Restauración de `lastActiveTab` desde DataStore en `MainScaffold`.
- Áreas táctiles mínimas de `48.dp` en `BookmarkCard`, `NoteCard`, `ResponsiveImageThumbnail` y `VerseSelectionActionBar`.
- Feedback táctil `ripple(bounded = true)` en `BibleVerseRow`.
- Estados vacíos en `SongsScreen` y `GlobalSearchScreen`, e insets (`statusBarsPadding`, `navigationBarsPadding`, `imePadding`) en `GlobalSearchScreen`.
- `ui/home/HomeScreen.kt` eliminado.

---

## H. Archivos modificados y creados

### Modificados
- `app/src/main/java/com/huaman/bible_hymns_choruses/ui/theme/Color.kt` — Paleta completa Papel Cálido & Índigo Sacro (claro/oscuro).
- `app/src/main/java/com/huaman/bible_hymns_choruses/ui/theme/Theme.kt` — Esquemas completos Light/Dark, `shapes = AppShapes.materialShapes` y `dynamicColor = false` por defecto.
- `app/src/main/java/com/huaman/bible_hymns_choruses/core/designsystem/ExpressiveDesignSystem.kt` — `dynamicColor = false` por defecto.
- `app/src/main/java/com/huaman/bible_hymns_choruses/ui/theme/Type.kt` — Escala tipográfica refinada, `ReadingSerifFontFamily`, interlineado `1.58x` y `tnum` en lectura.
- `app/src/main/java/com/huaman/bible_hymns_choruses/presentation/reader/BibleReaderScreen.kt` — Ajuste puntual de `PersonalizationSettingsSheet` (`verticalScroll`, `14f..30f`, `"Sistema"`, contenedor `surfaceContainer`).
- `app/src/main/res/values/colors.xml` — `splash_background` alineado a `#FF121316`.

### Creados
- `app/src/main/java/com/huaman/bible_hymns_choruses/core/designsystem/tokens/Spacing.kt`
- `app/src/main/java/com/huaman/bible_hymns_choruses/core/designsystem/tokens/Shapes.kt`
- `app/src/main/java/com/huaman/bible_hymns_choruses/core/designsystem/components/UnifiedSearchBar.kt`
- `app/src/main/java/com/huaman/bible_hymns_choruses/core/designsystem/components/EmptyStateView.kt`
- `app/src/main/java/com/huaman/bible_hymns_choruses/core/designsystem/components/SegmentedControl.kt`
- `FASE_1_IMPLEMENTACION.md`

---

## I. Validación

- `bash ./gradlew assembleDebug testDebugUnitTest --console=plain` → **`BUILD SUCCESSFUL`** (50 tareas ejecutadas/actualizadas, 0 errores, sin nuevos warnings; incluye `ReaderTypographyHierarchyTest`, `DateFormatterAndSortingTest`, `NotesAudioPersistenceTest`, `ExampleUnitTest`).
- `rg -n "Color\(0x" app/src/main/java/com/huaman/bible_hymns_choruses/presentation app/src/main/java/com/huaman/bible_hymns_choruses/core/designsystem` → **0 coincidencias**.
- **Pendiente en dispositivo/emulador físico** (este entorno no dispone de emulador): validación visual en pantalla de los tres modos (`SYSTEM`, `LIGHT`, `DARK`), transición de barras del sistema y renderizado de previews en Android Studio.

---

## J. Pendientes (Fases posteriores)

- **Fase 2:** Navegación adaptativa (`NavigationSuiteScaffold` / `NavigationRail`), ajuste de barra inferior para `fontScale` extremo y unificación de cabeceras.
- **Fase 3:** Rediseño de `BibleReaderScreen` y `SongDetailScreen`, integración completa de `PersonalizationSettingsSheet` compartida (incluyendo opción de fuente Serif y restablecimiento de valores cuando se añada respaldo en el estado/UI).
- **Fase 4:** Adopción de `UnifiedSearchBar`, `EmptyStateView` y `SegmentedControl` en `SongsScreen`, `BookmarksScreen`, `NotesScreen` y `GlobalSearchScreen`, además de limpieza de formas decorativas repetidas.

---

## K. Estado final

**Fase 1 completada y compilada exitosamente en la rama `audit/ui-ux-main`** (`assembleDebug` y `testDebugUnitTest` en verde). No se ha iniciado la Fase 2. Quedo a la espera de tu revisión y autorización para continuar.
