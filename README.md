# Koma — Cámara de Composición

Aplicación Android de cámara con guías geométricas de composición en tiempo real, nivelador giroscópico dual (horizonte y cenital) y controles rápidos calibrados para **Samsung Galaxy A56 5G** (Android 15 / One UI 7).

## Características principales

- **28 presets de composición** en español organizados por categorías (`Comida y Café`, `Objetos`, `Personas`, `Paisajes`, `Favoritos`), incluyendo figuras clásicas y modernas (Curva en S, Curva en C, Espiral Áurea Fibonacci, Cuadrícula Áurea Phi, Simetría Radial, Triángulos Áureos, Líneas Guía y Arco/Marco), renderizados con trazos vectoriales y curvas Bézier de doble contorno sobre el visor.
- **Nivelador giroscópico dual**:
  - **Modo Horizonte**: barras y ángulo con bloqueo háptico (`CLOCK_TICK`) al nivelar en `0°`, `±90°` o `180°`.
  - **Modo Cenital (`90°`)**: retícula tipo ojo de buey para fotografía *flat lay* con transición con histéresis (`>65°` entrada / `<58°` salida).
- **Controles de cámara reales con CameraX**:
  - Paradas de zoom dinámicas (`0.5x`, `1x`, `2x`, `3x`, `4x`) y gesto *pinch-to-zoom*.
  - Enfoque y medición al toque (*tap-to-focus*) con deslizador de compensación de exposición (EV).
  - Relación de aspecto WYSIWYG (`4:3`, `1:1`, `16:9`), flash (`Desactivado`, `Auto`, `Activado`), extensiones OEM (`Auto`, `HDR`, `Noche`) con fallback seguro, disparo por botones de volumen y guardado directo en `Pictures/Koma` vía `MediaStore`.
- **Interfaz OLED pura (`#000000`)**: superficies oscuras (`#121311`), acento salvia (`#9EAD8B`), dorado champán (`#D4B475`) y numerales tabulares (`tnum`).

## Optimización para Samsung Galaxy A56 5G

| Componente | Especificación del dispositivo | Adaptación en Koma |
|---|---|---|
| Pantalla | 6.7" 1080×2340 120Hz Super AMOLED, recorte superior *punch-hole* | Fondo `#000000`, `shortEdges` cutout mode, barra superior con `statusBarsPadding()` |
| Cámaras traseras | 50MP f/1.8 OIS (`1x`) + 12MP ultra gran angular (`0.5x`) + frontal 12MP | Detección dinámica de `minZoomRatio` (`0.5x`), `ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY`, `ViewPort` WYSIWYG |
| Camera2 / Extensions | Nivel `LIMITED`, One UI 7 | Sonda segura de `HDR` y `NIGHT` con fallback automático a selector base |
| Sensores | Vector de rotación + gravedad / acelerómetro | Filtro pasa-bajos + histéresis de modo y bloqueo sin *chatter* |
| Háptica | Motor lineal (`CLOCK_TICK`) | Pulso único al entrar en estado nivelado (`false -> true`) |

## Estructura del proyecto

```text
app/src/main/java/com/koma/camera/
├── MainActivity.kt                      # Edge-to-edge OLED, cutout shortEdges, disparo por volumen
├── domain/model/CompositionPreset.kt    # Modelos y primitivas normalizadas [0..1]
├── data/
│   ├── PresetCatalog.kt                 # Catálogo de 28 presets y consejos en español
│   └── UserPreferencesRepository.kt     # Persistencia con DataStore Preferences
├── sensor/
│   ├── GyroLevelMath.kt                 # Matemática pura (JVM) del nivelador y rotación EXIF
│   └── GyroLevelSensor.kt               # Observación lifecycle-aware del sensor
├── camera/
│   ├── MediaStoreSaver.kt               # Guardado y consulta en Pictures/Koma
│   └── CameraControllerManager.kt       # Ciclo CameraX, zoom, AF/AE, flash y extensiones
└── ui/
    ├── CameraViewModel.kt               # Estado unificado de visor, presets y preferencias
    ├── CameraScreen.kt                  # Visor principal, controles flotantes y permisos
    ├── theme/KomaTheme.kt               # Tokens OLED y tipografía tabular
    └── components/                      # Canvas de guías, carrusel, obturador y hojas modales
```

## Cómo descargar e instalar el APK desde GitHub Releases

1. Abre la sección **Releases** del repositorio desde tu Samsung Galaxy A56 5G:
   - https://github.com/Rignu1503/app-camara/releases
2. En la versión más reciente (**Latest**), despliega **Assets** y toca **`koma-vX.Y.Z-release.apk`** (versión optimizada con R8 y firmada, lista para instalar en 1 toque sin descomprimir ZIPs).
3. Abre el `.apk` descargado en tu teléfono y habilita la instalación desde esa fuente si Android lo solicita.
   - **Instalación opcional por ADB desde PC**:
     ```bash
     adb install -r koma-v1.0.0-release.apk
     ```

### Publicación automática de nuevas versiones

El flujo [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) compila y publica automáticamente los APK:

- **Push a `main`**: ejecuta pruebas unitarias, compila Release + Debug y actualiza automáticamente la pre-release **`latest-main`** en GitHub Releases.
- **Tag de versión (`v*`)**: publica una **GitHub Release oficial** marcada como *Latest*:
  ```bash
  git tag v1.0.1
  git push origin v1.0.1
  ```
- **Manual desde GitHub**: en **Actions → Build & Release Koma APK → Run workflow**, puedes escribir un tag (ej. `v1.0.1`) para generar una nueva Release desde el navegador.

## Compilación y pruebas con Gradle

```bash
./gradlew testDebugUnitTest assembleRelease assembleDebug --no-daemon --stacktrace
```

- **APK Release (R8 optimizado)**: `app/build/outputs/apk/release/app-release.apk`
- **APK Debug**: `app/build/outputs/apk/debug/app-debug.apk`
- **Reportes de pruebas unitarias**: `app/build/test-results/testDebugUnitTest/`
