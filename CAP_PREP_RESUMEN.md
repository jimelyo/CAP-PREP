# CAP PREP — Resumen de la aplicación

**CAP PREP** es una aplicación Android nativa (Kotlin + Jetpack Compose + Material 3) diseñada para preparar los exámenes oficiales del **Certificado de Aptitud Profesional (CAP)** en España con el banco oficial de **marzo de 2026** del Ministerio de Transportes y Movilidad Sostenible.

---

## 1. Identidad y diseño visual

- **Nombre de la app:** `CAP PREP`
- **ID de aplicación:** `com.aistudio.testcap.mxtqvr`
- **Icono y branding:** Icono adaptativo personalizado basado en el logo adjuntado (`ic_cap_prep_logo.png`) sobre degradado azul (`#014BA1` → `#013A86`).
- **Paleta y tipografía:**
  - Fondo claro `#F2F4F8` con tarjetas blancas, texto azul marino `#0B1E3B` y acento verde esmeralda `#0D9A6A` / `#10B981`.
  - **Tema oscuro y claro** con botón selector (`Sol / Luna`) accesible desde Inicio, Objetivos, Historial y dentro del examen. La preferencia se guarda en el dispositivo (`SharedPreferences`).
  - Fuentes empaquetadas localmente: **Plus Jakarta Sans** (textos y titulares) y **JetBrains Mono** (códigos `COD`, temporizador y puntuaciones).
- **Diseño adaptable:** `NavigationBar` inferior en teléfonos y `NavigationRail` lateral en pantallas anchas (tablets/plegables), con soporte edge-to-edge e insets del sistema.

---

## 2. Banco de preguntas oficial (Marzo 2026)

Fuente integrada: `CAP-preguntas_txt-marzo26.zip` del portal oficial de Transportes, convertido a JSON UTF-8 en `app/src/main/assets/cap_questions.json` (8.655 preguntas únicas, 0 códigos duplicados, 0 fallos de importación).

Cada pregunta incluye: `id`, `cod`, `section`, `objective`, `category`, `question`, `options` (4), `correctIndex`, `explanation` (norma y referencia doctrinal oficial), `reference`, `isMandatory`.

### Distribución por secciones

| Sección | Obligatoria para examen | Bloques / Objetivos | Preguntas |
| --- | --- | --- | ---: |
| **Sección 1ª · Común** | Sí | 1.1 (266), 1.2 (438), 1.3 (541), 1.3 bis (400), 2.1 (688), 3.1 (313), 3.2 (78), 3.3 (159), 3.4 (182), 3.5 (381), 3.6 (278) | **3.724** |
| **Sección 2ª · Mercancías** | Sí | 1.4 (349), 2.2 (590), 3.7 (330) | **1.269** |
| **Sección 3ª · Viajeros** | Sí | 1.5 (395), 1.6 (203), 2.3 (190), 3.8 (415) | **1.203** |
| **Sección 4ª · Comp. Mercancías** | No (solo práctica) | M1, M2, M3, M4, M5, M6, M9 | **1.179** |
| **Secciones 4ª y 5ª · Comp. Común** | No (solo práctica) | M7V4, M8V5 | **924** |
| **Sección 5ª · Comp. Viajeros** | No (solo práctica) | V1, V2, V3, V6, V7, V8 | **356** |
| **Total del banco** | **6.196 obligatorias** | **33 bloques oficiales** | **8.655** |

---

## 3. Estructura y sistema del examen

### Modalidades oficiales (configuradas desde Inicio en 3 pasos)

1. **CAP inicial (100 preguntas · 2 horas)**
   - **75 preguntas** de la parte común (Sección 1ª).
   - **25 preguntas** de la especialidad elegida:
     - **Mercancías (C / C+E):** Sección 2ª (`1.4`, `2.2`, `3.7`).
     - **Viajeros (D / D+E):** Sección 3ª (`1.5`, `1.6`, `2.3`, `3.8`).
   - **Cobertura garantizada:** siempre incluye **al menos 1 pregunta de cada objetivo oficial** del temario obligatorio correspondiente.
   - Sin preguntas de reserva y excluyendo las Secciones complementarias 4ª y 5ª.

2. **Ampliación / promoción (25 preguntas · 30 minutos)**
   - Para quienes ya tienen una modalidad y amplían a la otra.
   - **25 preguntas** exclusivamente de la especialidad elegida, garantizando al menos 1 pregunta de cada objetivo de dicha especialidad.

### Sistema de puntuación oficial

- **Acierto:** `+1,0` punto
- **Error:** `−0,5` puntos
- **En blanco:** `0,0` puntos
- **Nota mínima para aprobar (APTO):** **50 %** (`50,0 / 100` en examen completo, `12,5 / 25` en ampliación).
- **Temporizador real:** cuenta atrás de `2:00:00` o `30:00` con aviso en rojo en los últimos 5 minutos y autocorrección automática al agotarse el tiempo.

### Modos de corrección

- **Inmediata:** bloquea la respuesta tras pulsar, indica acierto/fallo al instante y muestra la **norma / referencia oficial**.
- **Al finalizar:** simula el examen real; permite cambiar o limpiar respuestas antes de entregar y corrige todo al pulsar *Corregir*.

---

## 4. Pantallas y funciones principales

- **Inicio (`HomeScreen`):**
  - Saludo *«Hola, futuro conductor.»* con subtítulo dinámico según la especialidad.
  - Tarjeta configuradora en 3 pasos: **01 Especialidad**, **02 Tipo de examen**, **03 Modo de corrección**, más resumen en vivo y botón principal de inicio.
  - Métricas rápidas (`Aptos 100`, `Fallos`, `Oficiales 8.655`).
  - Accesos directos: *Test exprés de 20 preguntas*, *Repasar preguntas falladas*, *Preguntas guardadas* y *Explorar los 33 objetivos oficiales*.
- **Objetivos (`TopicsScreen`):**
  - Listado completo de los 33 bloques agrupados por sección (distinguiendo *EXAMEN* obligatorio vs complementario).
  - Hoja modal para elegir tamaño de test (**25**, **50**, **100** o **Todas**) y modo de corrección.
- **Examen (`ExamScreen`):**
  - Cabecera con progreso (`1 / 100`), etiqueta de modo, cuenta atrás, botón de tema, marcador de guardadas y **mapa de preguntas** interactivo.
  - Tarjeta con `COD` oficial, 4 opciones accesibles (`A`–`D`), barra inferior con *Anterior*, *Limpiar* (en modo al finalizar), *Siguiente* / *Corregir*.
  - Confirmación al salir o entregar antes de tiempo (`BackHandler` integrado).
- **Resultados (`ResultScreen`):**
  - Veredicto **APTO / NO APTO**, puntuación final, desglose de aciertos/fallos/en blanco, distribución `75+25`, rendimiento por objetivo con barras de progreso y acceso directo a *Ver respuestas* o *Repasar falladas*.
- **Revisión (`ReviewScreen`):**
  - Lista filtrable (*Todas*, *Falladas*, *Acertadas*, *En blanco*) con respuesta marcada vs correcta y cita de norma/referencia oficial.
- **Historial (`HistoryScreen`):**
  - Resultados guardados localmente en SQLite (Room), con opción de eliminar registros individuales o borrar todo.

---

## 5. Arquitectura y portabilidad a iPhone (iOS)

El proyecto está organizado para facilitar una futura versión para **iOS** (con **SwiftUI** o **Kotlin Multiplatform**):

```text
app/src/main/
├── assets/
│   └── cap_questions.json          # Banco portable (8.655 preguntas UTF-8)
├── java/com/example/
│   ├── domain/CapModels.kt         # Modelos, generador (75+25 / 25) y puntuación en Kotlin puro (sin dependencias Android)
│   ├── data/
│   │   ├── QuestionAssetLoader.kt  # Lectura en streaming con JsonReader (bajo consumo de memoria)
│   │   ├── ExamDao.kt              # Entidades y DAO de Room (historial, fallos, guardadas)
│   │   ├── ExamDatabase.kt         # Base de datos local Room
│   │   └── CapRepository.kt        # Repositorio unificado
│   ├── ui/
│   │   ├── state/CapViewModel.kt   # Estado reactivo, temporizador y preferencia de tema
│   │   ├── theme/                  # Color.kt, Type.kt, Theme.kt (claro/oscuro)
│   │   ├── components/             # SharedComponents.kt (mapa, diálogos, selectores, toggle tema)
│   │   └── screens/                # Home, Topics, Exam, Result, Review, History
│   └── MainActivity.kt             # Navegación adaptable y edge-to-edge
└── test/java/com/example/
    └── CapExamBuilderTest.kt       # Pruebas unitarias de distribución 75+25, cobertura por objetivo y puntuación
```

Para portar a iPhone: basta con reutilizar `cap_questions.json` y el paquete `domain/CapModels.kt` (Kotlin Multiplatform) o traducir directamente esas reglas puras a Swift.

---

## 6. Empaquetado y pruebas

- **Pruebas unitarias verificadas:** `CapExamBuilderTest` (`./gradlew :app:testDebugUnitTest --tests "com.example.CapExamBuilderTest"`) — valida la distribución exacta 75+25, la no duplicación, la cobertura de todos los objetivos obligatorios, la ampliación de 25 y el cálculo oficial de notas.
- **APK generado:** `public/CAP_PREP.apk` (ruta física en el contenedor: `/app/applet/public/CAP_PREP.apk`, ~32 MB, compilado con `./gradlew :app:assembleDebug`).
