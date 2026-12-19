<div align="center">
  <img src="app/src/main/res/drawable/ic_cap_prep_logo.png" alt="Logo CAP PREP" width="128" />
  <h1>CAP PREP</h1>
  <p><strong>Simulador oficial de exámenes del Certificado de Aptitud Profesional (CAP) en Android</strong></p>
  <p>
    <img src="https://img.shields.io/badge/Plataforma-Android%20(API%2024%2B)-0D9A6A?style=flat-square&logo=android" alt="Android" />
    <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-0B2545?style=flat-square&logo=kotlin" alt="Kotlin Compose" />
    <img src="https://img.shields.io/badge/Banco%20oficial-Marzo%202026%20(8.655%20preg.)-10B981?style=flat-square" alt="Banco oficial" />
    <img src="https://img.shields.io/badge/Tema-Claro%20%2F%20Oscuro-2563EB?style=flat-square" alt="Tema claro y oscuro" />
  </p>
</div>

---

## Descargar APK

El APK compilado está incluido directamente en el repositorio para instalación rápida en Android:

- **[`public/CAP_PREP.apk`](./public/CAP_PREP.apk)** (~21 MB · v1.0.4 · firma debug para instalación directa)

> **Instalación en Android:** descarga `CAP_PREP.apk`, ábrelo y permite la instalación desde orígenes desconocidos cuando el sistema lo solicite.  
> **Nota para GitHub Releases:** el repositorio incluye el flujo automático [`.github/workflows/release.yml`](./.github/workflows/release.yml) para publicar `public/CAP_PREP.apk` en *Releases* al crear el tag `v1.0.4` (o manualmente desde la pestaña *Actions*). También puedes crearlo por CLI con `gh release create v1.0.4 public/CAP_PREP.apk --title "CAP PREP v1.0.4"`.

---

## Características principales

- **Banco oficial completo (Marzo 2026):** 8.655 preguntas reales importadas del ZIP oficial del Ministerio de Transportes y Movilidad Sostenible (sin duplicados), con su código `COD`, respuesta correcta y cita de **norma / referencia doctrinal**.
- **Estructura oficial del examen:**
  - **CAP inicial (100 preguntas · 2 horas):** 75 preguntas de la parte común (**Sección 1ª**) + 25 de tu especialidad (**Mercancías C / C+E** o **Viajeros D / D+E**), garantizando **al menos 1 pregunta de cada objetivo oficial** obligatorio.
  - **Ampliación / promoción (25 preguntas · 30 minutos):** 25 preguntas de la especialidad destino con cobertura de todos sus objetivos.
- **Sistema de puntuación oficial:** `+1,0` acierto · `−0,5` error · `0,0` en blanco · **APTO desde el 50 %** (`50,0 / 100` o `12,5 / 25`).
- **Dos modos de corrección:**
  - **Inmediata:** muestra acierto/fallo y referencia oficial al instante tras elegir respuesta.
  - **Al finalizar:** simula el examen real, permitiendo modificar o limpiar respuestas hasta entregar.
- **Práctica completa:**
  - Pantalla de inicio paso a paso (`01` Especialidad, `02` Tipo de examen, `03` Modo de corrección).
  - Explorador de los **33 bloques oficiales** con selector de tamaño (**25**, **50**, **100** o **Todas**).
  - **Test exprés de 20 preguntas**, **repaso de preguntas falladas** y **preguntas guardadas**.
  - **Mapa interactivo de preguntas** (`1–100`) y cuenta atrás real con autocorrección al llegar a cero.
  - **Revisión filtrable** (*Todas*, *Falladas*, *Acertadas*, *En blanco*) y desglose de rendimiento por objetivo.
  - **Historial local** almacenado en SQLite (**Room**), sin necesidad de cuenta ni conexión a internet.
- **Tema claro y oscuro:** botón selector en Inicio, Objetivos, Historial y dentro del examen (persistido en `SharedPreferences`).
- **Diseño adaptable:** barra inferior en móvil y `NavigationRail` en tablets/plegables.

---

## Banco de preguntas incluido

| Sección | Uso en examen oficial | Objetivos / Bloques | Preguntas |
| --- | --- | --- | ---: |
| **Sección 1ª · Común** | Sí (75 en examen inicial) | 1.1, 1.2, 1.3, 1.3 bis, 2.1, 3.1–3.6 | **3.724** |
| **Sección 2ª · Mercancías** | Sí (25 Mercancías / Ampliación) | 1.4, 2.2, 3.7 | **1.269** |
| **Sección 3ª · Viajeros** | Sí (25 Viajeros / Ampliación) | 1.5, 1.6, 2.3, 3.8 | **1.203** |
| **Sección 4ª · Comp. Mercancías** | Solo práctica | M1–M6, M9 | **1.179** |
| **Secc. 4ª y 5ª · Comp. Común** | Solo práctica | M7V4, M8V5 | **924** |
| **Sección 5ª · Comp. Viajeros** | Solo práctica | V1–V3, V6–V8 | **356** |
| **Total** | **6.196 obligatorias** | **33 bloques oficiales** | **8.655** |

---

###🚨📢🔔⚠️  Aviso  🚨📢🔔⚠️.

# Las preguntas publicadas por el Ministerio de Transportes tienen solo efectos informativos y pueden ser revisadas o ampliadas. Esta aplicación es una herramienta de estudio no oficial.

## Fuente de datos

**Preguntas procedentes del portal público del Ministerio de Transportes y Movilidad Sostenible (edición marzo 2026):**
https://www.transportes.gob.es/transporte-terrestre/examenes-y-formacion/examenes-de-formacion-de-conductores-profesionales-cap
