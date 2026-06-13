# Sistema de Puntuación de Juego — Métricas de Calidad con GitHub Actions

Proyecto Java (Maven) desarrollado para la actividad **"Configuración Colaborativa de
Proyecto y Presentación de Métricas de Calidad"**. Demuestra la integración de cuatro
herramientas de calidad de código dentro de un pipeline de Integración Continua en
GitHub Actions.

## 🎯 Objetivo

Configurar un proyecto desde cero, integrar herramientas de análisis de calidad y
presentar la evolución de las métricas tras introducir y corregir problemas de forma
deliberada.

## 📦 Estructura del proyecto

```
configuracion-githubactions/
├── pom.xml                       # Configuración Maven + plugins de calidad
├── config/
│   └── checkstyle.xml            # Reglas de estilo de Checkstyle
├── src/
│   ├── main/java/com/udla/calidad/
│   │   ├── App.java              # Demostración (punto de entrada)
│   │   ├── Jugador.java          # Entidad jugador
│   │   ├── TableroPuntuacion.java# Tablero / ranking de jugadores
│   │   └── CalculadoraPuntaje.java# Lógica de cálculo y clasificación
│   └── test/java/com/udla/calidad/
│       ├── AppTest.java
│       ├── JugadorTest.java
│       ├── TableroPuntuacionTest.java
│       └── CalculadoraPuntajeTest.java   # 30 pruebas en total
├── reportes/
│   ├── v1-antes/                 # Reportes XML con los problemas deliberados
│   └── v2-despues/               # Reportes XML tras las correcciones
├── REPORTE_ANALISIS.md           # Interpretación detallada de cada reporte
└── (../.github/workflows/ci.yml) # Pipeline de GitHub Actions (raíz del repo)
```

## 🛠️ Herramientas de calidad integradas

| Herramienta   | Propósito                               | Plugin Maven                  |
|---------------|-----------------------------------------|-------------------------------|
| **JaCoCo**    | Cobertura de código (líneas/ramas)      | `jacoco-maven-plugin`         |
| **Checkstyle**| Validación de estilo y convenciones     | `maven-checkstyle-plugin`     |
| **PMD / CPD** | Análisis estático y código duplicado    | `maven-pmd-plugin`            |
| **SpotBugs**  | Detección de bugs por patrones (bytecode)| `spotbugs-maven-plugin`      |

## ▶️ Cómo ejecutarlo localmente

Requisitos: **JDK 17** y **Maven 3.9+**.

```bash
# Compilar, probar y ejecutar TODAS las métricas (umbral de cobertura incluido)
mvn clean verify

# Sólo generar reportes individuales
mvn jacoco:report          # target/site/jacoco/index.html
mvn checkstyle:checkstyle   # target/checkstyle-result.xml
mvn pmd:pmd pmd:cpd          # target/pmd.xml, target/cpd.xml
mvn com.github.spotbugs:spotbugs-maven-plugin:spotbugs  # target/spotbugsXml.xml
```

> ℹ️ **Nota sobre el JDK:** SpotBugs (vía ASM) no soporta bytecode de JDK muy recientes
> (p. ej. JDK 26). El proyecto y el pipeline usan **JDK 17 (Temurin)** para garantizar
> resultados reproducibles.

## 🔄 Pipeline de GitHub Actions

El archivo [`.github/workflows/ci.yml`](../.github/workflows/ci.yml) ejecuta en cada
`push`/`pull_request` a `main`:

1. **Construcción** — `mvn clean install`
2. **Pruebas unitarias** — `mvn test`
3. **Métricas** — JaCoCo, Checkstyle, PMD/CPD y SpotBugs
4. **Verify agregado** + publicación de reportes como artefacto descargable

## 📊 Resultados (resumen)

| Métrica                  | v1 (con problemas) | v2 (corregido) |
|--------------------------|:------------------:|:--------------:|
| Cobertura de líneas      | 33.3 %             | **100 %**      |
| Cobertura de ramas       | 17.9 %             | **96.9 %**     |
| Violaciones Checkstyle   | 29                 | **0**          |
| Violaciones PMD          | 1                  | **0**          |
| Bugs SpotBugs            | 7                  | **0**          |
| Pruebas unitarias        | 3                  | **30**         |

El detalle completo (interpretación de cada XML, problemas y correcciones) está en
[`REPORTE_ANALISIS.md`](REPORTE_ANALISIS.md).
