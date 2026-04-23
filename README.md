# Ordenaris Risk Engine

Motor de evaluación de riesgo crediticio empresarial desarrollado con Java y Spring Boot, orientado a arquitectura hexagonal, separación de responsabilidades y validación rigurosa de reglas de negocio.

---

## Índice

1. Autor  
2. Resumen ejecutivo  
3. Descripción del proyecto  
4. Objetivo  
5. Alcance funcional  
6. Arquitectura del sistema  
   6.1 Principios arquitectónicos  
   6.2 Capas del sistema  
   6.3 Flujo de evaluación  
   6.4 Decisiones de diseño  
7. Estructura del proyecto  
8. Tecnologías y herramientas  
   8.1 Core tecnológico  
   8.2 API y documentación  
   8.3 Validación  
   8.4 Testing  
   8.5 Productividad del desarrollador  
   8.6 Gestión de build y dependencias  
9. Ejecución del proyecto  
   9.1 Requisitos  
   9.2 Ejecución local  
   9.3 Swagger UI  
10. Escenarios de prueba disponibles en entorno mock  
11. Ejemplos de requests  
12. Estrategia de pruebas  
   12.1 Enfoque de pruebas  
   12.2 Objetivo de las pruebas  
   12.3 Beneficios  
   12.4 Pruebas unitarias, funcionales e integración  
   12.5 Casos de prueba por capa  
   12.6 Ejecución de pruebas  
   12.7 Reportes  
   12.8 Notas importantes de negocio  
13. Limitaciones actuales  
14. Mejoras futuras  
15. Contexto del proyecto  

---

## 1. Autor

**Juan Carlos Pérez**  
Backend Engineer | Java | Spring Boot | Arquitectura Hexagonal | Python  

**Email:** jcphgy@gmail.com  
**GitHub:** https://github.com/jcphgyhub  
**LinkedIn:** https://linkedin.com/in/jcphsrdeveloper/


## Descripción

Este proyecto forma parte de una implementación práctica de arquitectura hexagonal aplicada a motores de riesgo.

Repositorio completo disponible en:

[![GitHub](https://img.shields.io/badge/GitHub-Ordenaris%20Risk%20Engine-black?logo=github)](https://github.com/jcphgyhub/jcph-ordenaris-risk-engine)

---

## 2. Resumen ejecutivo

**Ordenaris Risk Engine** es un servicio backend que evalúa el riesgo crediticio de empresas de forma automatizada mediante reglas de negocio configurables, desacopladas y orientadas al dominio.

El sistema recibe una solicitud de crédito, consulta distintas fuentes de información y determina:

- Nivel de riesgo final: `BAJO`, `MEDIO`, `ALTO` o `RECHAZADO`
- Reglas evaluadas y su resultado
- Motivo final de la decisión

El proyecto está diseñado con enfoque **Spring Boot + Arquitectura Hexagonal / Clean Architecture**, priorizando:

- claridad del dominio
- extensibilidad del motor de reglas
- independencia de infraestructura
- alta testabilidad
- facilidad de evolución hacia entornos empresariales

---

## 3. Descripción del proyecto

El objetivo funcional del sistema es resolver un problema común en entornos financieros y corporativos: **evaluar solicitudes de crédito empresarial de manera consistente, trazable y automatizable**.

Para ello, el motor:

1. recibe una solicitud de crédito,
2. consulta fuentes externas o simuladas,
3. construye un contexto de evaluación,
4. ejecuta reglas de negocio por prioridad,
5. consolida los resultados,
6. genera una decisión final explicable.

El diseño está inspirado en prácticas comunes de software empresarial, con especial énfasis en:

- núcleo de negocio desacoplado,
- puertos y adaptadores,
- pruebas centradas en reglas de negocio,
- capacidad de sustituir mocks por integraciones reales sin alterar el dominio.

---

## 4. Objetivo

Construir un motor de evaluación de riesgo que sea:

- modular
- extensible
- desacoplado
- basado en reglas
- orientado al dominio
- fácil de probar
- preparado para integrarse con múltiples fuentes de datos

---

## 5. Alcance funcional

El sistema actual permite:

- evaluar solicitudes de crédito empresarial
- clasificar el nivel de riesgo final
- ejecutar múltiples reglas desacopladas
- identificar el motivo de la decisión
- operar con fuentes mock para pruebas determinísticas
- exponer la evaluación mediante una API REST documentada

---

## 6. Arquitectura del sistema

### 6.1 Principios arquitectónicos

El proyecto sigue principios de **Arquitectura Hexagonal** y **Clean Architecture**, alineados con una organización clara del software por responsabilidades.

Principios aplicados:

- **Separación de responsabilidades**
- **Desacoplamiento del dominio respecto al framework**
- **Puertos y adaptadores**
- **Alta cohesión y bajo acoplamiento**
- **Testabilidad del núcleo de negocio**
- **Extensibilidad por composición de reglas**
- **Sustitución sencilla de infraestructura**

La idea central es que el sistema tenga un **núcleo de negocio** y alrededor puntos de conexión con el mundo exterior.

---

### 6.2 Capas del sistema

#### API

**Paquetes:**
- `api.controller`
- `api.dto.request`
- `api.dto.response`
- `api.mapper`

**Responsabilidades:**
- exponer endpoints REST
- recibir y validar requests
- convertir DTOs a objetos del caso de uso
- devolver respuestas HTTP

**Importante:**  
Esta capa **no contiene lógica de negocio**.

---

#### Application

**Paquete:**
- `application.handler`

**Responsabilidades:**
- orquestar el caso de uso
- consultar providers
- construir el contexto de evaluación
- invocar el servicio de dominio
- coordinar el flujo sin mezclar detalles HTTP con reglas de negocio

---

#### Domain

**Paquetes:**
- `domain.model`
- `domain.enums`
- `domain.provider`
- `domain.rule`
- `domain.rule.impl`
- `domain.result`
- `domain.service`

**Responsabilidades:**
- definir el modelo del negocio
- definir contratos del dominio
- encapsular reglas de riesgo
- ejecutar el motor de evaluación
- producir el resultado final

**Principio clave:**  
Esta capa representa el corazón del sistema y debe mantenerse independiente de frameworks, persistencia e infraestructura.

---

#### Infrastructure

**Paquetes:**
- `infrastructure.provider.mock`

**Responsabilidades:**
- implementar fuentes de datos externas simuladas
- permitir ejecución del sistema sin dependencias reales
- facilitar pruebas funcionales e integración controlada

---

### 6.3 Flujo de evaluación

```text
HTTP Request
   ↓
Controller
   ↓
Mapper
   ↓
Handler
   ↓
Providers (mock)
   ↓
EvaluationContext
   ↓
RiskEvaluationService
   ↓
Rules
   ↓
EvaluationResult
   ↓
Mapper
   ↓
HTTP Response



### 6.4 Decisiones de diseño

#### Arquitectura Hexagonal

Permite desacoplar el dominio del resto del sistema y facilita evolución, mantenimiento y pruebas.

#### Reglas como componentes independientes

Cada regla implementa una interfaz común (`RiskRule`), lo que permite agregar nuevas reglas sin modificar el motor principal.

#### Uso de `EvaluationContext`

Centraliza el estado de la evaluación, evita listas extensas de parámetros y mejora la consistencia del flujo.

#### Providers como puertos del dominio

Permiten cambiar implementaciones mock por fuentes reales como base de datos, APIs externas o servicios internos sin afectar la lógica de negocio.

#### Enums con comportamiento

Objetos como `NivelRiesgo` y `ProductoFinanciero` encapsulan reglas y comportamiento útil del dominio, reduciendo duplicación de lógica.

#### Separación clara de responsabilidades

El flujo queda bien delimitado:


Controller → Handler → Domain → Rules


---

## 7. Estructura del proyecto

```text
src/main/java/
└── ...
    ├── api
    │   ├── controller
    │   ├── dto
    │   │   ├── request
    │   │   └── response
    │   └── mapper
    ├── application
    │   └── handler
    ├── domain
    │   ├── model
    │   ├── enums
    │   ├── provider
    │   ├── rule
    │   │   └── impl
    │   ├── result
    │   └── service
    └── infrastructure
        └── provider
            └── mock
```

Esta estructura sigue la arquitectura del sistema y favorece:

* claridad del negocio
* independencia del dominio
* facilidad para pruebas
* sustitución de infraestructura

---

## 8. Tecnologías y herramientas

### 8.1 Core tecnológico


| Tecnología      | Descripción                                                         |

| --------------- | ------------------------------------------------------------------- |

| Java 21         | Lenguaje principal con capacidades modernas y mejor expresividad    |

| Spring Boot     | Framework para construir la API REST y el arranque de la aplicación |

| Maven           | Gestión de dependencias y ciclo de vida del proyecto                |

| Tomcat embebido | Servidor HTTP integrado para ejecución standalone                   |



---

### 8.2 API y documentación

| Tecnología                  | Descripción                                        |

| --------------------------- | -------------------------------------------------- |

| Spring Web MVC              | Exposición de endpoints REST                       |

| Springdoc OpenAPI (Swagger) | Generación automática de documentación interactiva |


**Acceso a Swagger UI:**

```text
http://localhost:9096/swagger-ui.html
```

---

### 8.3 Validación

| Tecnología                             | Descripción                                                                                          |

| -------------------------------------- | ---------------------------------------------------------------------------------------------------- |

| Jakarta Validation / Spring Validation | Validación declarativa de requests con anotaciones como `@NotNull`, `@NotBlank`, `@DecimalMin`, etc. |


---

### 8.4 Testing

| Tecnología       | Descripción                                                      |

| ---------------- | ---------------------------------------------------------------- |

| JUnit 5          | Framework principal para pruebas unitarias                       |

| Spring Boot Test | Soporte para pruebas de integración y levantamiento del contexto |


---

### 8.5 Productividad del desarrollador

| Tecnología           | Descripción                             |

| -------------------- | --------------------------------------- |

| Lombok               | Reducción de código repetitivo          |

| Spring Boot DevTools | Soporte para recarga durante desarrollo |


---

### 8.6 Gestión de build y dependencias

El proyecto utiliza Maven con:

* `spring-boot-maven-plugin` para empaquetado y ejecución
* `maven-compiler-plugin` para compilación y soporte de annotation processing

También se apoya en la gestión centralizada de dependencias de Spring Boot para mantener compatibilidad entre librerías.

Esto permite:

* versionado consistente
* reducción de configuración manual
* compatibilidad entre componentes del stack

---

## 9. Ejecución del proyecto

### 9.1 Requisitos

* Java 21
* Maven 3.9+

---

### 9.2 Ejecución local

```bash
mvn clean install
mvn spring-boot:run
```

La aplicación se levantará en:

```text
http://localhost:9096
```

---

### 9.3 Swagger UI

Puedes probar la API en:

```text
http://localhost:9096/swagger-ui.html
```

---

## 10. Escenarios de prueba disponibles en entorno mock

El proyecto incluye un conjunto de datos simulados para validar el motor de evaluación de riesgo sin depender de bases de datos o APIs externas.

Cada `empresaId` representa un escenario de negocio específico.

| Empresa           | Escenario                                         | Resultado esperado |

| ----------------- | ------------------------------------------------- | ------------------ |

| `EMP-001`         | Caso base con historial excelente                 | BAJO               |

| `EMP-002`         | Deuda activa + juicio mercantil                   | RECHAZADO          |

| `EMP-003`         | Empresa madura con historial excelente            | BAJO               |

| `EMP-004`         | Empresa nueva con comportamiento irregular        | MEDIO              |

| `EMP-LOW-001`     | Cliente sano sin riesgos                          | BAJO               |

| `EMP-HISTORY-001` | Historial de pagos excelente                      | BAJO               |

| `EMP-REJECT-001`  | Deuda vencida mayor a 90 días                     | RECHAZADO          |

| `EMP-LEGAL-001`   | Juicio mercantil activo                           | ALTO               |

| `EMP-NEW-001`     | Empresa con antigüedad menor a 18 meses           | MEDIO              |

| `EMP-HIGH-001`    | Monto solicitado mayor a 8x ventas                | ALTO               |

| `EMP-STRICT-001`  | Producto estricto (arrendamiento financiero)      | MEDIO              |

| `EMP-BORDER-001`  | Caso límite (exactamente 8x ventas)               | BAJO               |

| `EMP-COMBO-001`   | Empresa nueva + historial excelente + monto alto  | MEDIO              |

| `EMP-COMBO-002`   | Caso combinado severo (legal + producto estricto) | RECHAZADO          |


Estos escenarios funcionan como **documentación viva del dominio**, porque expresan reglas reales del negocio mediante casos concretos.

---

## 11. Ejemplos de requests

### Cliente sano

```json
{
  "empresaId": "EMP-LOW-001",
  "montoSolicitado": 20000,
  "productoFinanciero": "LINEA_OPERATIVA",
  "fechaSolicitud": "2026-04-22"
}
```

### Rechazo por deuda activa

```json
{
  "empresaId": "EMP-REJECT-001",
  "montoSolicitado": 15000,
  "productoFinanciero": "LINEA_OPERATIVA",
  "fechaSolicitud": "2026-04-22"
}
```

### Riesgo alto por demanda legal

```json
{
  "empresaId": "EMP-LEGAL-001",
  "montoSolicitado": 30000,
  "productoFinanciero": "LINEA_OPERATIVA",
  "fechaSolicitud": "2026-04-22"
}
```

### Alta solicitud vs ventas

```json
{
  "empresaId": "EMP-HIGH-001",
  "montoSolicitado": 90000,
  "productoFinanciero": "LINEA_OPERATIVA",
  "fechaSolicitud": "2026-04-22"
}
```

### Empresa nueva

```json
{
  "empresaId": "EMP-NEW-001",
  "montoSolicitado": 25000,
  "productoFinanciero": "LINEA_OPERATIVA",
  "fechaSolicitud": "2026-04-22"
}
```

### Producto estricto

```json
{
  "empresaId": "EMP-STRICT-001",
  "montoSolicitado": 20000,
  "productoFinanciero": "ARRENDAMIENTO_FINANCIERO",
  "fechaSolicitud": "2026-04-22"
}
```

### Caso combinado severo

```json
{
  "empresaId": "EMP-COMBO-002",
  "montoSolicitado": 50000,
  "productoFinanciero": "ARRENDAMIENTO_FINANCIERO",
  "fechaSolicitud": "2026-04-22"
}
```

---

## 12. Estrategia de pruebas

La estrategia de pruebas del proyecto está diseñada para validar el motor de evaluación de riesgo desde la perspectiva más importante del sistema: **el negocio**.

El foco principal no está en probar Spring por probar Spring, sino en asegurar que:

* cada regla del dominio se aplique correctamente,
* el motor conserve coherencia,
* el resultado final refleje el comportamiento esperado,
* los escenarios sean reproducibles,
* no existan regresiones funcionales.

---

### 12.1 Enfoque de pruebas

Las pruebas cubren:

* casos positivos
* casos negativos
* escenarios límite
* combinaciones de reglas
* estados previos del sistema
* condiciones de error y validación

Se sigue un enfoque donde el dominio puede probarse sin depender del framework.

---

### 12.2 Objetivo de las pruebas

Garantizar que cada regla de negocio:

* se aplique correctamente cuando corresponde
* no genere efectos secundarios indebidos
* respete estados previos como `RECHAZADO`
* maneje correctamente entradas inválidas
* preserve consistencia del resultado de evaluación

---

### 12.3 Beneficios

* alta confiabilidad del motor de decisiones
* facilidad de mantenimiento y extensión
* validación independiente del framework
* cobertura de escenarios reales de negocio
* detección temprana de regresiones

---

### 12.4 Pruebas unitarias, funcionales e integración

El proyecto incluye pruebas en distintos niveles:

#### Pruebas unitarias del dominio

Son la pieza más importante del proyecto. Validan directamente reglas del negocio y comportamiento del motor sin contexto Spring.

#### Pruebas funcionales del flujo

Comprueban que la combinación de providers, contexto y servicio produce decisiones correctas.

#### Pruebas de integración

Verifican el flujo completo desde el endpoint REST hasta el resultado final.

---

### 12.5 Casos de prueba por capa

| Clase                                 | Tipo de prueba | Descripción                                      |

| ------------------------------------- | -------------- | ------------------------------------------------ |

| `OrdenarisRiskEngineApplicationTests` | Contexto       | Verifica que la aplicación levanta correctamente |

| `DeudaActivaRuleTest`                 | Dominio        | Valida rechazo por deuda vencida mayor a 90 días |

| `AltaSolicitudVsVentasRuleTest`       | Dominio        | Evalúa riesgo alto por monto vs ventas           |

| `EmpresaNuevaRuleTest`                | Dominio        | Garantiza riesgo mínimo para empresas nuevas     |

| `HistorialExcelenteRuleTest`          | Dominio        | Reduce riesgo por buen historial de pagos        |

| `ProductoEstrictoRuleTest`            | Dominio        | Incrementa riesgo por producto estricto          |

| `DemandaLegalAbiertaRuleTest`         | Dominio        | Eleva riesgo por condiciones legales             |

| `RiskEvaluationServiceTest`           | Servicio       | Verifica ejecución completa del motor            |

| `RiskEvaluationServiceTerminalTest`   | Servicio       | Valida corte de ejecución en reglas terminales   |

| `RiskEvaluationHandlerTest`           | Aplicación     | Orquesta providers + contexto + motor            |

| `EvaluationContextTest`               | Dominio        | Valida comportamiento del contexto               |

| `RiskEvaluationIntegrationTest`       | Integración    | Flujo completo vía endpoint REST                 |


---

### 12.6 Ejecución de pruebas

#### Ejecutar todas las pruebas

```bash
mvn clean test
```

#### Ejecutar una clase específica

```bash
mvn -Dtest=DeudaActivaRuleTest test
```

También puedes ejecutar múltiples clases:

```bash
mvn -Dtest=DeudaActivaRuleTest,DemandaLegalAbiertaRuleTest test
```

#### Ejecutar un método específico

```bash
mvn -Dtest=DeudaActivaRuleTest#shouldSetRejectedWhenDebtOver90DaysExists test
```

#### Mostrar resumen en consola

```bash
mvn -Dtest=DeudaActivaRuleTest -Dsurefire.printSummary=true test
```

#### Mostrar salida completa en consola

```bash
mvn -Dtest=DeudaActivaRuleTest -Dsurefire.useFile=false test
```

---

### 12.7 Reportes

Los reportes se generan en:

```text
target/surefire-reports/
```

Ejemplos:

```text
DeudaActivaRuleTest.txt
DemandaLegalAbiertaRuleTest.txt
```

Estos reportes contienen:

* número de tests ejecutados
* errores y fallos
* tiempos de ejecución

Resultado esperado:

```text
Tests run: X, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

### 12.8 Notas importantes de negocio

Estas reglas de negocio son parte esencial del comportamiento esperado y también del diseño de pruebas:

* el nivel de riesgo inicial comienza en `BAJO`
* las reglas se ejecutan por prioridad
* una regla puede:

  * aumentar el riesgo
  * disminuir el riesgo
  * establecer un estado terminal como `RECHAZADO`
* algunas reglas son críticas y tienen mayor impacto:

  * `DEUDA_ACTIVA`
  * `DEMANDA_LEGAL_ABIERTA`
* el producto `ARRENDAMIENTO_FINANCIERO` incrementa el riesgo automáticamente
* los datos mock cubren:

  * casos simples
  * casos borde
  * combinaciones de reglas

---

### Nota metodológica de pruebas

Las pruebas siguen el patrón **AAA (Arrange, Act, Assert)** y están pensadas para que el dominio pueda validarse de forma aislada.

Características de la suite:

* no requiere base de datos
* no depende de servicios externos
* usa datos determinísticos y reproducibles
* puede ejecutarse rápidamente en local o CI
* funciona como documentación viva del negocio

---

## 13. Limitaciones actuales

* los providers actuales son mocks en memoria
* no existe persistencia real
* no existe versionado de reglas
* no hay configuración dinámica de reglas
* el motor no soporta reglas configurables vía base de datos
* no se maneja concurrencia avanzada
* no existe auditoría persistente
* no hay versionado de evaluaciones

---

## 14. Mejoras futuras

* integración con base de datos relacional, por ejemplo PostgreSQL
* providers reales para fuentes financieras, legales y de historial
* motor de reglas configurable
* métricas y observabilidad con Micrometer / Prometheus
* auditoría persistente
* versionado de evaluaciones
* versionado de reglas
* configuración externa de comportamiento del motor

---

## 15. Contexto del proyecto

Este proyecto fue desarrollado como parte de una prueba técnica con el objetivo de demostrar:

* diseño de arquitectura desacoplada
* modelado de dominio
* implementación de un motor de reglas
* separación de responsabilidades
* testabilidad del núcleo de negocio
* claridad en la construcción de una API backend

El enfoque principal fue priorizar:

* claridad
* extensibilidad
* mantenibilidad
* independencia del dominio respecto al framework
* validación exhaustiva de reglas de negocio

---

## Conclusión

Ordenaris Risk Engine es un proyecto orientado a demostrar cómo construir un backend empresarial con **Spring Boot**, **Arquitectura Hexagonal** y un fuerte énfasis en **pruebas del negocio**.

Más que un simple CRUD o una API convencional, este proyecto busca mostrar:

* cómo modelar un dominio real,
* cómo separar aplicación, dominio e infraestructura,
* cómo diseñar reglas desacopladas,
* cómo documentar escenarios de negocio,
* y cómo convertir las pruebas en un activo central del diseño.

El valor principal del proyecto está en que las **pruebas unitarias y funcionales no solo validan código, sino que validan decisiones de negocio**.
