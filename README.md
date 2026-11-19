# CAM-FAUNA (Android · Kotlin + Jetpack Compose)

Aplicación nativa Android en **Kotlin** y **Jetpack Compose (Material 3)** para el **Centro de Conservación “El Reino del Machetero”** (Perú), diseñada para la recopilación en campo, georreferenciación GPS, croquis espacial y seguimiento de fauna silvestre.

## Funcionalidades principales

- **4 áreas de campo / 6 módulos técnicos**:
  1. **Ubicación cámaras trampa**: Instalación de cámara y Revisión de cámara.
  2. **Registros cámaras trampa**: Registro de fauna (identificación, edad, sexo, comportamiento, evidencia).
  3. **Cámaras de seguridad**: Instalación de cámara en cautiverio y Seguimiento de individuo y entrenamiento.
  4. **Muestras**: Registro de muestras biológicas y evidencias (heces, plantas, madrigueras, huellas, rastros).
- **Persistencia local offline-first (Room + SQLite)**: Almacenamiento reactivo con `Flow`, `ViewModel` y copia privada de archivos multimedia en el dispositivo.
- **Geolocalización GPS nativa (`LocationManager`)**: Captura de latitud, longitud y altitud (`m s. n. m.`) con refinamiento de precisión y conversión automática a formato decimal y sexagesimal (DMS).
- **Evidencia multimedia**: Captura directa con cámara del dispositivo (`FileProvider`) y selección mediante Android Photo Picker (`PickVisualMedia`) sin permisos amplios de almacenamiento.
- **Croquis espacial interactivo**: Mapa proporcional relativo en Compose `Canvas` con selección táctil de cámaras y exportación en **PNG**.
- **Exportación de informes**:
  - **PDF institucional (`PdfDocument`)**: Portada formal con logotipo, presentación, imagen de referencia de pacarana (*Dinomys branickii*), fichas técnicas estructuradas en 2 columnas, fotografías y croquis integrado (por módulo, por separado o ficha individual).
  - **Excel (`.xlsx`)**: Libro con cuadros por módulo, encabezados estilizados y ajuste automático de columnas.
  - Los archivos exportados se guardan en **`Documentos/CAM-FAUNA`** mediante `MediaStore`.
- **Tema claro / oscuro** con persistencia en preferencias locales.

## Requisitos de compilación

- **JDK**: 21
- **AGP**: 9.1.1 (Kotlin integrado)
- **Gradle**: 9.x
- **SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`
