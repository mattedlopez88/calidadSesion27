# Reporte de Análisis de Métricas de Calidad

**Proyecto:** Sistema de Puntuación de Juego
**Actividad:** Configuración Colaborativa de Proyecto y Presentación de Métricas de Calidad
**Herramientas:** JaCoCo · Checkstyle · PMD/CPD · SpotBugs
**Pipeline:** GitHub Actions (`.github/workflows/ci.yml`)

Este documento interpreta los reportes XML generados por el pipeline, explica los
problemas detectados, las correcciones aplicadas y los aprendizajes obtenidos. Todos los
datos provienen de los reportes reales guardados en:

- `reportes/v1-antes/` — versión inicial con problemas introducidos deliberadamente.
- `reportes/v2-despues/` — versión final tras aplicar las correcciones.

---

## 0. Resumen ejecutivo

| Métrica                  | v1 (antes) | v2 (después) | Mejora |
|--------------------------|:----------:|:------------:|:------:|
| Cobertura de líneas      | 33.3 %     | **100 %**    | +66.7 pp |
| Cobertura de ramas       | 17.9 %     | **96.9 %**   | +79.0 pp |
| Cobertura de métodos     | 42.9 %     | **100 %**    | +57.1 pp |
| Violaciones Checkstyle   | 29         | **0**        | −29 |
| Violaciones PMD          | 1          | **0**        | −1 |
| Duplicados CPD           | 0          | **0**        | = |
| Bugs SpotBugs            | 7          | **0**        | −7 |
| Pruebas unitarias        | 3          | **30**       | +27 |

> El proceso siguió el ciclo exigido por la actividad: **introducir problemas →
> ejecutar el pipeline → analizar los reportes → corregir → volver a ejecutar.**

---

## 1. Cobertura de Código — JaCoCo

### 1.1 Cómo se interpreta el XML

El reporte `jacoco.xml` contiene elementos `<counter>` con dos atributos clave:
`missed` (no ejecutado por las pruebas) y `covered` (ejecutado). Los tipos relevantes:

- `LINE` — líneas de código ejecutadas.
- `BRANCH` — ramas de decisión (`if`, `else`, operadores ternarios/lógicos).
- `METHOD` / `CLASS` — métodos y clases tocados por alguna prueba.

`% cobertura = covered / (covered + missed)`.

### 1.2 Estado inicial (v1) — `reportes/v1-antes/jacoco.xml`

```
TOTAL  LINE    24/72  = 33.3 %
TOTAL  BRANCH   5/28  = 17.9 %
TOTAL  METHOD   9/21  = 42.9 %
```

Desglose por clase:

| Clase                | Líneas cubiertas | %    |
|----------------------|:----------------:|:----:|
| `App`                | 0/12             | 0 %  |
| `CalculadoraPuntaje` | 7/20             | 35 % |
| `Jugador`            | 8/14             | 57 % |
| `TableroPuntuacion`  | 9/25             | 36 % |

**Áreas no cubiertas detectadas:**
- `App.main` no tenía ninguna prueba (0 %).
- En `CalculadoraPuntaje`, los métodos `clasificar(...)` y `promedio(...)` y la rama
  `else` de `aplicarBonus(...)` nunca se ejercitaban.
- En `TableroPuntuacion`, `getLider()`, `ordenarPorPuntaje()`, `generarReporte()` y
  `getJugadores()` no tenían pruebas.
- En `Jugador`, `equals(...)` y los caminos de validación de `sumarPuntos(...)` no se
  cubrían.

### 1.3 Cómo se mejoró

Se escribieron **30 pruebas unitarias** (antes 3) cubriendo:
- Todos los métodos públicos de cada clase.
- **Ramas de decisión**: cada `if/else` de `clasificar` (4 categorías), las dos ramas de
  `aplicarBonus`, el truncado a 0 de `calcularPuntaje`, y los casos de excepción
  (`@throws`) con `assertThrows`.
- Una **prueba de humo** (`AppTest`) que ejecuta `App.main` para cubrir el punto de
  entrada.

### 1.4 Estado final (v2) — `reportes/v2-despues/jacoco.xml`

```
TOTAL  LINE    76/76  = 100 %
TOTAL  BRANCH  31/32  = 96.9 %
TOTAL  METHOD  20/20  = 100 %
```

La única rama no cubierta (1/32) corresponde al cortocircuito del operador `||` en
`o == null || getClass() != o.getClass()` dentro de `equals`, donde una de las dos
sub-condiciones nunca se evalúa de forma independiente. Es un residuo aceptable: la
lógica de `equals` está plenamente probada. Se configuró además una **regla de cobertura
mínima del 70 %** en el `pom.xml` (`jacoco:check`), que el proyecto supera ampliamente.

---

## 2. Análisis Estático — SpotBugs

### 2.1 Cómo se interpreta el XML

`spotbugsXml.xml` contiene un `<BugInstance>` por hallazgo con los atributos `type`
(patrón), `category`, `priority` (1 = alta) y `rank`. El bloque `<FindBugsSummary>`
resume `total_bugs` y el conteo por prioridad.

### 2.2 Bugs detectados en v1 (`total_bugs='7'`)

| # | Patrón (`type`)                          | Clase / método              | Categoría     | Explicación |
|---|------------------------------------------|-----------------------------|---------------|-------------|
| 1 | `ICAST_IDIV_CAST_TO_DOUBLE`              | `CalculadoraPuntaje.promedio` | STYLE       | División **entera** cuyo resultado se asigna a `double`: se pierden los decimales antes de la conversión. |
| 2 | `ES_COMPARING_STRINGS_WITH_EQ`          | `Jugador.equals`            | BAD_PRACTICE  | Comparación de `String` con `==` en lugar de `.equals()`: compara referencias, no contenido. |
| 3 | `HE_EQUALS_USE_HASHCODE`                | `Jugador`                   | BAD_PRACTICE  | Se define `equals()` pero no `hashCode()`: rompe el contrato y falla en `HashMap`/`HashSet`. |
| 4 | `BC_EQUALS_METHOD_SHOULD_WORK_FOR_ALL_OBJECTS` | `Jugador.equals`     | BAD_PRACTICE  | El `equals` asume el tipo del argumento y haría `ClassCastException` con otros tipos. |
| 5 | `NM_FIELD_NAMING_CONVENTION`            | `Jugador.Nombre`            | BAD_PRACTICE  | Campo no-final que empieza con mayúscula; viola la convención `lowerCamelCase`. |
| 6 | `EI_EXPOSE_REP`                         | `TableroPuntuacion.getJugadores` | MALICIOUS_CODE | Devuelve la referencia directa a la lista interna mutable: el exterior puede modificarla. |
| 7 | `SIC_INNER_SHOULD_BE_STATIC_ANON`       | `TableroPuntuacion` (Comparator anónimo) | PERFORMANCE | Clase anónima que retiene una referencia innecesaria a la instancia externa. |

### 2.3 Correcciones aplicadas

| Bug | Corrección |
|-----|------------|
| 1 | `return (double) suma / puntajes.length;` (conversión **antes** de dividir) + validación de arreglo nulo/vacío. |
| 2 | Uso de `Objects.equals(nombre, otro.nombre)`. |
| 3 | Implementación de `hashCode()` con `Objects.hash(nombre)`. |
| 4 | Guarda `if (o == null || getClass() != o.getClass()) return false;` antes del cast. |
| 5 | Campo renombrado a `nombre` y marcado `final`. |
| 6 | `getJugadores()` devuelve `Collections.unmodifiableList(jugadores)`. |
| 7 | Reemplazo del `Comparator` anónimo por la referencia a método `Comparator.comparingInt(Jugador::getPuntaje)`. |

**Resultado v2:** `BugInstance size is 0` — **0 bugs**.

---

## 3. Estilo de Código — Checkstyle

### 3.1 Cómo se interpreta el XML

`checkstyle-result.xml` agrupa los hallazgos por `<file>` y cada `<error>` indica
`line`, `column`, `severity`, `message` y `source` (la regla que lo originó).

### 3.2 Violaciones en v1 (29 en total)

| Regla (`source`)            | Cantidad | Descripción |
|-----------------------------|:--------:|-------------|
| `MissingJavadocMethod`      | 15       | Métodos/constructores públicos sin Javadoc. |
| `MagicNumber`               | 8        | Números literales sin nombrar (10, 5, 100, 500, 1000, 120, 80…). |
| `NeedBraces`                | 3        | `if` de una sola línea sin llaves `{}`. |
| `LeftCurly`                 | 1        | Llave de apertura mal posicionada. |
| `EqualsHashCode`            | 1        | `equals()` sin `hashCode()` correspondiente. |
| `MemberName`                | 1        | Campo `Nombre` no cumple el patrón `^[a-z][a-zA-Z0-9]*$`. |

### 3.3 Acciones tomadas

- **Javadoc** agregado a todas las clases, métodos y constructores públicos
  (incluyendo `@param`, `@return` y `@throws`).
- **Números mágicos** extraídos a constantes `private static final` con nombre
  descriptivo (`PUNTOS_POR_ACIERTO`, `UMBRAL_MAESTRO`, etc.).
- **Llaves** añadidas a todos los bloques `if`/`else`.
- Campo renombrado a `nombre` (corrige `MemberName`) y se añadió `hashCode()`
  (corrige `EqualsHashCode`).

**Resultado v2:** **0 violaciones** en `checkstyle-result.xml`.

---

## 4. Código Duplicado y Reglas PMD

### 4.1 PMD (`pmd.xml`)

- **v1:** 1 violación — `OverrideBothEqualsAndHashcode` (mismo origen que el bug de
  SpotBugs: `equals` sin `hashCode`).
- **v2:** **0 violaciones**, resuelta al implementar `hashCode()`.

### 4.2 CPD — Copy/Paste Detector (`cpd.xml`)

- **v1 y v2:** **0 bloques duplicados** (umbral `minimumTokens = 50`). El código no
  presenta duplicación; se mantiene limpio en ambas versiones.

---

## 5. Áreas de mejora y aprendizajes

1. **La cobertura alta no es solo "líneas".** Subir de 33 % a 100 % de líneas fue
   directo, pero el dato realmente valioso fue la **cobertura de ramas** (17.9 % → 96.9 %):
   obliga a probar los caminos `else` y los casos de error, no solo el "camino feliz".
2. **Las herramientas se complementan.** El mismo defecto (`equals` sin `hashCode`)
   apareció en Checkstyle, PMD **y** SpotBugs desde tres ángulos distintos (estilo,
   regla de diseño y patrón de bug), lo que confirma su gravedad.
3. **SpotBugs analiza bytecode**, por lo que detectó problemas que el ojo humano pasa por
   alto, como la división entera convertida a `double` o la exposición de la
   representación interna (`EI_EXPOSE_REP`).
4. **Reproducibilidad del entorno.** SpotBugs falló al analizar bytecode de un JDK muy
   reciente (JDK 26, *"Unsupported class file major version 70"*); fijar el pipeline a
   **JDK 17 (Temurin)** garantizó resultados consistentes entre local y CI.
5. **Calidad como parte del pipeline.** Integrar las métricas en GitHub Actions y publicar
   los reportes como artefacto convierte la calidad en algo **medible y visible en cada
   commit**, no en una revisión manual ocasional.

---

## 6. Cómo reproducir los reportes

```bash
cd configuracion-githubactions
export JAVA_HOME=$(/usr/libexec/java_home -v 17)   # macOS; usar JDK 17

# Pipeline completo (incluye el umbral de cobertura del 70 %)
mvn clean verify

# Reportes individuales
mvn jacoco:report                                       # target/site/jacoco/index.html
mvn checkstyle:checkstyle                               # target/checkstyle-result.xml
mvn pmd:pmd pmd:cpd                                     # target/pmd.xml / target/cpd.xml
mvn com.github.spotbugs:spotbugs-maven-plugin:spotbugs  # target/spotbugsXml.xml
```

En GitHub Actions, los reportes se publican automáticamente como el artefacto
**`reportes-calidad`** descargable desde la pestaña *Actions*.
