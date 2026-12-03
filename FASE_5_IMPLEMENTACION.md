# FASE 5 — PULIDO FINAL, PROTECCIÓN DE BORRADORES, ALINEACIÓN DE ONBOARDING Y LIMPIEZA TÉCNICA

**Proyecto:** Bible, Hymns & Choruses  
**Rama activa:** `audit/ui-ux-main`  
**Identidad visual:** Papel Cálido & Índigo Sacro  
**Fecha:** 2026-12-02  

---

## 1. Resumen ejecutivo

En la Fase 5 se cerraron los hallazgos altos, medios y bajos identificados en la auditoría comparativa posterior a la Fase 4, aplicando explícitamente las guías de **Apple Design Skill** (`alerts.md`, `sheets.md`, `accessibility.md`), **Mobile iOS Design** (`hig-patterns.md`) y **Material 3 Expressive** (`containment.md`, `SKILL.md`):

- Protección contra pérdida accidental de borradores en `NoteEditorScreen` y `BookmarkDetailScreen`.
- Alineación completa de `FirstLaunchOnboardingSheet` con el sistema *Papel Cálido & Índigo Sacro*, scroll vertical para textos grandes y objetivos táctiles de `48.dp`.
- Adaptación real al tamaño de ventana (`LocalWindowInfo`) en miniaturas y vista previa de imágenes de `NotesScreen`.
- Eliminación del archivo huérfano `NavBarScrub.kt`, corrección de singularización en `SongsViewModel.kt` y migración de todas las importaciones deprecadas de `hiltViewModel`.

---

## 2. Skills consultadas y principios aplicados

1. **Apple Design Skill (`dickwu/apple-design-skill`):**
   - `references/hig/alerts.md`: diálogos de confirmación con verbos específicos y claros (`"Descartar"` en color `error` vs. `"Seguir editando"`), evitando botones genéricos (`"Sí"`/`"No"`/`"OK"`).
   - `references/hig/sheets.md`: hoja de bienvenida con salida alternativa clara (`"Omitir"` + `"Comenzar"`) y scroll vertical para evitar recortes.
   - `references/hig/accessibility.md`: áreas táctiles >= `48.dp` y soporte seguro para escalado de texto grande.
2. **Mobile iOS Design (`wshobson/agents` → `mobile-ios-design`):**
   - `references/hig-patterns.md`: márgenes consistentes, safe-area (`navigationBarsPadding()`) y comportamiento adaptativo basado en el tamaño real de ventana.
3. **Material 3 Expressive (`.agent/skills/m3-expressive/`):**
   - `references/components/containment.md` y `SKILL.md`: contenedores limpios con `outlineVariant`, formas coherentes (`AppShapes.modalSheet`, `AppShapes.dialog`, `AppShapes.card`, `AppShapes.button`) y áreas táctiles de `48.dp`.

---

## 3. Cambios implementados

### 3.1. Protección contra pérdida de borradores
- **`BookmarksScreen.kt` (`BookmarkDetailScreen`):**
  - Detecta cambios sin guardar (`isEditingNote && item != null && draftNote != item.note.orEmpty()`).
  - Intercepta tanto el gesto/botón atrás del sistema (`BackHandler`) como el `IconButton(ArrowBack)` de la `TopAppBar`.
  - Muestra un `AlertDialog` (`AppShapes.dialog`) con `"¿Descartar cambios?"`, `"Seguir editando"` y `"Descartar"` (`error`, `48.dp`).
- **`NotesScreen.kt` (`NoteEditorScreen`):**
  - Detecta cambios sin guardar tanto en apuntes nuevos (título, contenido, imágenes, audios o grabación activa) como en edición de apuntes existentes comparando contra el apunte original.
  - Intercepta `BackHandler` y `ArrowBack`, y si el usuario confirma `"Descartar"`, cancela cualquier grabación de audio en curso antes de salir.

### 3.2. Alineación de `FirstLaunchOnboardingSheet`
- **`FirstLaunchOnboardingSheet.kt`:**
  - Migrada a `AppShapes.modalSheet`, `AppShapes.card`, `AppShapes.button`, `background` / `surfaceContainerLowest` + borde `outlineVariant` y círculos de íconos en `primaryContainer`.
  - Añadido `verticalScroll(rememberScrollState())`, `navigationBarsPadding()` y `widthIn(max = AppSpacing.maxReadingWidth)`.
  - Botones `"Omitir"` y `"Comenzar"` ampliados a `heightIn(min = AppSpacing.minTouchTarget)` (`48.dp`).
  - Reemplazado el ícono `Icons.Rounded.Bookmark` de `"Comenzar"` por `Icons.AutoMirrored.Rounded.ArrowForward`.
  - Copy actualizado para reflejar honestamente las funciones reales offline (Biblia RVR1960/RVC/TLA, Himnos y Coros Melodías Celestiales, Búsqueda universal, Guardados y Apuntes).

### 3.3. Adaptabilidad y limpieza técnica
- **`NotesScreen.kt` (`ResponsiveImageThumbnail` y `ProportionalImagePreviewDialog`):**
  - Reemplazado `LocalConfiguration.current.screenWidthDp` / `screenHeightDp` por `LocalWindowInfo.current.containerSize` convertido mediante `LocalDensity.current`, respondiendo con precisión al tamaño real de la ventana en modo dividido y plegables.
- **`SongsViewModel.kt`:**
  - Reemplazado `type.label.dropLast(1)` por mapeo explícito (`SongType.HYMN -> "Himno"`, `SongType.CHORUS -> "Coro"`).
- **`NavBarScrub.kt`:**
  - Eliminado archivo huérfano que había quedado sin uso tras migrar a `NavigationSuiteScaffold` en Fase 2.
- **Migración de `hiltViewModel`:**
  - Actualizado el import deprecado `androidx.hilt.navigation.compose.hiltViewModel` → `androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel` en `MainActivity.kt`, `MainScaffold.kt`, `HomeScreen.kt`, `BibleReaderScreen.kt`, `SongsScreen.kt`, `SongDetailScreen.kt`, `BookmarksScreen.kt`, `NotesScreen.kt` y `GlobalSearchScreen.kt`.

---

## 4. Validación de compilación y pruebas

Comando ejecutado:

```bash
bash ./gradlew assembleDebug testDebugUnitTest --console=plain
```

Resultado real:
- **`assembleDebug`:** `BUILD SUCCESSFUL` (0 errores).
- **`testDebugUnitTest`:** `BUILD SUCCESSFUL` (todas las pruebas unitarias en verde).
- **Advertencias:** eliminadas por completo las advertencias de `hiltViewModel`; solo permanecen 4 advertencias menores preexistentes (`LocalClipboardManager` y `rememberModalBottomSheetState` en `BibleReaderScreen.kt` / `SongDetailScreen.kt`).

---

## 5. Pendientes de validación en dispositivo físico / emulador

1. Revisión visual en modo Claro y Oscuro de todas las pantallas, incluyendo `FirstLaunchOnboardingSheet` en primer arranque.
2. Prueba de diálogo `"¿Descartar cambios?"` al usar el gesto atrás y el botón `ArrowBack` en `NoteEditorScreen` y `BookmarkDetailScreen`.
3. Prueba de miniaturas y vista previa de imágenes en pantalla dividida / tablet.
4. Revisión con TalkBack y escalado de fuente (`1.3x`–`1.5x`) en `360dp` y tablets.
