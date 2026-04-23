
👤 Autor

Juan Carlos Pérez
Backend Engineer | Java | Spring Boot | Arquitectura Hexagonal  | Python 

Email: jcphgy@gmail.com
GitHub: https://github.com/jcphgyhub
LinkedIn: https://linkedin.com/in/jcphsrdeveloper/

# Ordenaris Risk Engine

Motor de evaluación de riesgo crediticio empresarial desarrollado con Java y Spring Boot.

---

## Descripción

**Ordenaris Risk Engine** es un servicio backend que permite evaluar el riesgo crediticio de empresas de manera automatizada, mediante un conjunto de reglas de negocio configurables y desacopladas.

El sistema recibe una solicitud de crédito, consulta distintas fuentes de información (contable, historial de pagos y legal) y aplica reglas para determinar:

- Nivel de riesgo final (`BAJO`, `MEDIO`, `ALTO`, `RECHAZADO`)
- Reglas evaluadas y su resultado
- Motivo final de la decisión

Este proyecto fue diseñado siguiendo principios de arquitectura moderna utilizados en entornos enterprise.

---

## Objetivo

Construir un motor de evaluación de riesgo:

- Modular
- Extensible
- Desacoplado
- Basado en reglas
- Preparado para integrarse con múltiples fuentes de datos

---

## Tecnologías

- Java 21
- Spring Boot
- Maven
- Lombok
- Springdoc OpenAPI (Swagger)

---

## Arquitectura

El proyecto sigue una arquitectura basada en separación de capas inspirada en **Clean Architecture / Hexagonal Architecture**.

### Capas del sistema

#### 1. API

Paquetes:
- `api.controller`
- `api.dto.request`
- `api.dto.response`
- `api.mapper`

Responsabilidades:
- Exponer endpoints REST
- Recibir y validar requests
- Convertir DTOs a objetos de dominio
- Devolver respuestas HTTP

> ⚠️ No contiene lógica de negocio

---

#### 2. Application

Paquete:
- `application.handler`

Responsabilidades:
- Orquestar el caso de uso
- Consultar fuentes externas
- Construir el contexto de evaluación
- Invocar el motor de riesgo

---

#### 3. Domain (núcleo del negocio)

Paquetes:
- `domain.model`
- `domain.enums`
- `domain.provider`
- `domain.rule`
- `domain.rule.impl`
- `domain.result`
- `domain.service`

Responsabilidades:
- Definir entidades del negocio
- Definir contratos (interfaces)
- Implementar reglas de riesgo
- Ejecutar el motor de evaluación

> 🔥 Esta capa no depende de ninguna otra (principio clave en arquitecturas enterprise)

---

#### 4. Infrastructure

Paquetes:
- `infrastructure.provider.mock`

Responsabilidades:
- Implementar fuentes de datos externas (mock)
- Permitir ejecución sin integraciones reales

---

## Flujo de evaluación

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


## 🧠 Decisiones de diseño

* **Arquitectura Hexagonal**
  Permite desacoplar el dominio del resto del sistema, facilitando pruebas y evolución.

* **Reglas como componentes independientes**
  Cada regla implementa una interfaz común (`RiskRule`), permitiendo agregar nuevas reglas sin modificar el motor.

* **Uso de EvaluationContext**
  Centraliza el estado de la evaluación evitando múltiples parámetros y favoreciendo consistencia.

* **Providers como puertos del dominio**
  Permiten cambiar fácilmente de mocks a integraciones reales (DB, APIs externas).

* **Enums con comportamiento**
  `NivelRiesgo` y `ProductoFinanciero` encapsulan lógica, evitando código duplicado en reglas.

* **Separación clara de responsabilidades**
  Controller → Handler → Domain → Rules



## ⚠️ Limitaciones y mejoras futuras

* Los providers actuales son mocks en memoria (no persistencia real)
* No existe versionado de reglas ni configuración dinámica
* El motor no soporta reglas configurables vía base de datos
* No se maneja concurrencia avanzada ni auditoría persistente

### Posibles mejoras

* Integración con base de datos (PostgreSQL)
* Motor de reglas configurable (rule engine)
* Exposición de métricas (Micrometer / Prometheus)
* Versionado de evaluaciones


## 📌 Contexto

Este proyecto fue desarrollado como parte de una prueba técnica, con el objetivo de demostrar:

* Diseño de arquitectura desacoplada
* Modelado de dominio
* Implementación de un motor de reglas
* Buenas prácticas en desarrollo backend

El enfoque principal fue priorizar claridad, extensibilidad y separación de responsabilidades.




## ▶️ Ejecución del proyecto

### Requisitos

* Java 21
* Maven 3.9+

### Ejecutar en local

```bash
mvn clean install
mvn spring-boot:run
```

La aplicación se levantará en:

```text
http://localhost:9096
```

---

### Swagger UI

Puedes probar la API en:

```text
http://localhost:9096/swagger-ui.html
```



## 🧪 Escenarios de prueba disponibles en entorno mock

El proyecto incluye un conjunto de datos simulados (mocks) que permiten probar el motor de evaluación de riesgo sin depender de fuentes externas como bases de datos o APIs.

Cada `empresaId` representa un escenario de negocio específico diseñado para validar distintas reglas del dominio.

---

| Empresa           		| Escenario                                         | Resultado esperado |

| --------------------------| ------------------------------------------------- | ------------------ |

| `EMP-001`--------------| Caso base con historial excelente                 | BAJO               |

| `EMP-002`--------------| Deuda activa + juicio mercantil                   | RECHAZADO          |

| `EMP-003`--------------| Empresa madura con historial excelente            | BAJO               |

| `EMP-004`--------------| Empresa nueva con comportamiento irregular        | MEDIO              |

| `EMP-LOW-001`---------| Cliente sano sin riesgos                          | BAJO               |

| `EMP-HISTORY-001`----| Historial de pagos excelente                      | BAJO               |

| `EMP-REJECT-001`-----| Deuda vencida mayor a 90 días                     | RECHAZADO          |

| `EMP-LEGAL-001`------| Juicio mercantil activo                           | ALTO               |

| `EMP-NEW-001`---------| Empresa con antigüedad menor a 18 meses           | MEDIO              |

| `EMP-HIGH-001`-------| Monto solicitado mayor a 8x ventas                | ALTO               |

| `EMP-STRICT-001`-----| Producto estricto (arrendamiento financiero)      | MEDIO              |

| `EMP-BORDER-001`-----| Caso límite (exactamente 8x ventas)               | BAJO               |

| `EMP-COMBO-001`------| Empresa nueva + historial excelente + monto alto  | MEDIO              |

| `EMP-COMBO-002`------| Caso combinado severo (legal + producto estricto) | RECHAZADO          |


---

### 🚀 Ejemplos de requests para probar en Swagger

#### ✔️ Cliente sano

```json
{
  "empresaId": "EMP-LOW-001",
  "montoSolicitado": 20000,
  "productoFinanciero": "LINEA_OPERATIVA",
  "fechaSolicitud": "2026-04-22"
}
```

#### ❌ Rechazo por deuda activa

```json
{
  "empresaId": "EMP-REJECT-001",
  "montoSolicitado": 15000,
  "productoFinanciero": "LINEA_OPERATIVA",
  "fechaSolicitud": "2026-04-22"
}
```

#### ⚠️ Riesgo alto por demanda legal

```json
{
  "empresaId": "EMP-LEGAL-001",
  "montoSolicitado": 30000,
  "productoFinanciero": "LINEA_OPERATIVA",
  "fechaSolicitud": "2026-04-22"
}
```

#### 📈 Alta solicitud vs ventas

```json
{
  "empresaId": "EMP-HIGH-001",
  "montoSolicitado": 90000,
  "productoFinanciero": "LINEA_OPERATIVA",
  "fechaSolicitud": "2026-04-22"
}
```

#### 🏢 Empresa nueva

```json
{
  "empresaId": "EMP-NEW-001",
  "montoSolicitado": 25000,
  "productoFinanciero": "LINEA_OPERATIVA",
  "fechaSolicitud": "2026-04-22"
}
```

#### 💼 Producto estricto (incrementa riesgo)

```json
{
  "empresaId": "EMP-STRICT-001",
  "montoSolicitado": 20000,
  "productoFinanciero": "ARRENDAMIENTO_FINANCIERO",
  "fechaSolicitud": "2026-04-22"
}
```

#### ⚖️ Caso combinado severo

```json
{
  "empresaId": "EMP-COMBO-002",
  "montoSolicitado": 50000,
  "productoFinanciero": "ARRENDAMIENTO_FINANCIERO",
  "fechaSolicitud": "2026-04-22"
}
```



------------------
🧪 Estrategia de pruebas

Las pruebas unitarias del proyecto están diseñadas para validar el comportamiento del motor de evaluación de riesgo desde una perspectiva de negocio.

Se cubren distintos tipos de escenarios:


Casos positivos (cuando una regla aplica)

Casos negativos (cuando no debe aplicarse)

Escenarios límite (edge cases)

Estados previos del sistema (consistencia)

Condiciones de error y validación

📌 Enfoque

Las pruebas unitarias validan distintos escenarios del dominio, incluyendo casos positivos, negativos, escenarios límite y condiciones de error, asegurando el comportamiento
correcto del motor de evaluación de riesgo.


🎯 Objetivo

Garantizar que cada regla de negocio:


Se aplique correctamente cuando corresponde

No genere efectos secundarios indebidos
Respete estados previos como RECHAZADO
Maneje correctamente entradas inválidas


🧠 Beneficios

Alta confiabilidad del motor de decisiones

Facilidad de mantenimiento y extensión

Validación independiente del framework (Spring-free testing)

Cobertura de escenarios reales de negocio


---

## 🧪 Ejecución de pruebas

El proyecto incluye pruebas unitarias basadas en **JUnit 5**, ejecutadas mediante **Maven Surefire Plugin**.

---

### ▶️ Ejecutar todas las pruebas

```bash
mvn clean test
```

---

### ▶️ Ejecutar una clase específica

```bash
mvn -Dtest=DeudaActivaRuleTest test
```

También puedes ejecutar múltiples clases:

```bash
mvn -Dtest=DeudaActivaRuleTest,DemandaLegalAbiertaRuleTest test
```

---

### ▶️ Ejecutar un método específico

```bash
mvn -Dtest=DeudaActivaRuleTest#shouldSetRejectedWhenDebtOver90DaysExists test
```

---

### 🔍 Visualizar ejecución en consola

Durante la ejecución, Maven mostrará qué clases de test están corriendo:

```text
[INFO] Running com.ordenaris.riskengine.domain.rule.impl.DeudaActivaRuleTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
```

---

### 🔎 Mostrar detalle de cada test en consola

Para visualizar cada método ejecutado:

```bash
mvn -Dtest=DeudaActivaRuleTest -Dsurefire.printSummary=true test
```

O con salida completa en consola:

```bash
mvn -Dtest=DeudaActivaRuleTest -Dsurefire.useFile=false test
```

---

### 📁 Reportes de pruebas

Maven genera reportes detallados en:

```text
target/surefire-reports/
```

Ejemplo de archivos generados:

```text
DeudaActivaRuleTest.txt
DemandaLegalAbiertaRuleTest.txt
```

Estos archivos contienen:

* Número de tests ejecutados
* Errores y fallos
* Tiempo de ejecución

---

### ✅ Resultado esperado

Si todas las pruebas pasan correctamente:

```text
Tests run: X, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```


🧪 Pruebas unitarias e integración


El proyecto incluye una batería completa de pruebas que validan 
el comportamiento del motor de evaluación de riesgo en distintos niveles: 
dominio, 
servicio, 
handler e 
integración.

📦 Estructura de pruebas

Las pruebas están organizadas por capa siguiendo la arquitectura del sistema:


Clase	Tipo de prueba	Descripción

OrdenarisRiskEngineApplicationTests	Contexto	Verifica que la aplicación levanta correctamente

DeudaActivaRuleTest	Dominio	Valida rechazo por deuda vencida > 90 días

AltaSolicitudVsVentasRuleTest	Dominio	Evalúa riesgo alto por monto vs ventas

EmpresaNuevaRuleTest	Dominio	Garantiza riesgo mínimo para empresas nuevas

HistorialExcelenteRuleTest	Dominio	Reduce riesgo por buen historial de pagos

ProductoEstrictoRuleTest	Dominio	Incrementa riesgo por producto estricto

DemandaLegalAbiertaRuleTest	Dominio	Eleva riesgo por condiciones legales

RiskEvaluationServiceTest	Servicio	Verifica ejecución completa del motor

RiskEvaluationServiceTerminalTest	Servicio	Valida corte de ejecución en reglas terminales

RiskEvaluationHandlerTest	Aplicación	Orquesta providers + contexto + motor

EvaluationContextTest	Dominio	Valida comportamiento del contexto

RiskEvaluationIntegrationTest	Integración	Flujo completo vía endpoint REST

▶️ Cómo ejecutar las pruebas


Ejecutar todas las pruebas:


mvn test


Ejecutar una clase específica:


mvn -Dtest=NombreDeLaClase test

Ejemplo:


mvn -Dtest=DeudaActivaRuleTest test

Resultado esperado


Todas las pruebas deben ejecutarse sin errores:


Tests run: X, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS

Qué validan estas pruebas


Las pruebas cubren escenarios reales del negocio:


Reglas críticas (rechazo automático)

Casos borde (límites de evaluación)

Combinación de reglas

Flujo completo del motor

Integración API → dominio

💡 Nota


Las pruebas utilizan providers mock, por lo que:


No requieren base de datos

No dependen de servicios externos

Son determinísticas y reproducibles

🧠 Recomendación


Estas pruebas están diseñadas para:

Validar lógica de negocio de forma aislada

Detectar regresiones rápidamente

Servir como documentación viva del sistema



---

### ⚠️ Notas

* Los tests siguen el patrón **AAA (Arrange, Act, Assert)**
* Se enfocan en validar reglas de negocio del dominio
* No requieren contexto Spring (son pruebas unitarias puras)
* Los datos utilizados son determinísticos y controlados




---

### 🧠 Notas importantes

* El nivel de riesgo inicial siempre comienza en **BAJO**.
* Las reglas se ejecutan por prioridad y pueden:

  * aumentar el riesgo
  * disminuirlo
  * o establecer un estado terminal (`RECHAZADO`)
* Algunas reglas son **críticas** y tienen mayor impacto:

  * `DEUDA_ACTIVA`
  * `DEMANDA_LEGAL_ABIERTA`
* El producto `ARRENDAMIENTO_FINANCIERO` incrementa el riesgo automáticamente.
* Los datos mock están diseñados para cubrir:

  * casos simples
  * casos borde
  * combinaciones de reglas

---

### 🧩 Recomendación

Para pruebas automatizadas o entornos productivos, 
se recomienda reemplazar los providers mock por implementaciones reales conectadas a fuentes de datos externas.

---


## 🛠️ Arquitectura de herramientas de desarrollo

El proyecto está construido sobre un stack moderno orientado a aplicaciones backend empresariales, 
priorizando mantenibilidad, escalabilidad y desacoplamiento del dominio.

---

### 🔧 Core tecnológico

| Tecnología | Descripción |

|-----------|------------|

| **Java 21** | Lenguaje principal con características modernas (records, switch expressions, inmutabilidad) |

| **Spring Boot 4** | Framework para construcción de APIs REST desacopladas |

| **Maven** | Gestión de dependencias y ciclo de vida del proyecto |

| **Tomcat embebido** | Servidor HTTP integrado para ejecución standalone |


---

### 🌐 API & Documentación

| Tecnología | Descripción |

|-----------|------------|

| **Spring Web MVC** | Exposición de endpoints REST |

| **Springdoc OpenAPI (Swagger)** | Generación automática de documentación interactiva |


📍 Acceso a Swagger:

http://localhost:9096/swagger-ui.html



---

### ✅ Validación

| Tecnología | Descripción |

|-----------|------------|

| **Jakarta Validation (Spring Validation)** | Validación declarativa de requests mediante anotaciones (`@NotNull`, `@NotBlank`, `@DecimalMin`, etc.) |


---

### 🧪 Testing

| Tecnología | Descripción |

|-----------|------------|

| **JUnit 5** | Framework de pruebas unitarias |

| **Spring Boot Test** | Soporte para pruebas de integración |


Ejecución de pruebas:


mvn test

⚡ Productividad del desarrollador

Tecnología	Descripción

Lombok	Reducción de código boilerplate

Spring Boot DevTools	Recarga automática durante desarrollo

Gestión de build

El proyecto utiliza Maven con:


spring-boot-maven-plugin → empaquetado y ejecución de la aplicación

maven-compiler-plugin → soporte para annotation processing (Lombok)

Decisiones de diseño


Este stack permite:


Separación clara de responsabilidades (Hexagonal / Clean Architecture)

Independencia del dominio respecto a frameworks

Alta testabilidad del núcleo de negocio

Sustitución sencilla de infraestructura (mocks → implementaciones reales)

Escalabilidad para entornos productivos

Gestión de dependencias


El proyecto utiliza como base:


org.springframework.boot:spring-boot-starter-parent


Lo cual permite:


Versionado consistente de dependencias

Reducción de configuración manual

Compatibilidad garantizada entre librerías

