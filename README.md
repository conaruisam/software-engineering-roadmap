# Software Engineering Roadmap

> Hoja de ruta intensiva para consolidar Java, Spring Boot y arquitectura backend, con foco en rendimiento, sistemas distribuidos .

---

## 📌 Vista general

| Bloque                                              | Tema                       | Duración   | Objetivo principal                                   |
| :-------------------------------------------------- | :------------------------- | :---------- | :--------------------------------------------------- |
| [1](#-bloque-1--java--spring-boot)                   | Java y Spring Boot         | Semana 1    | Comprender el funcionamiento interno de JVM y Spring |
| [2](#-bloque-2--persistencia-y-rendimiento)          | Persistencia y rendimiento | Semanas 2-3 | Diagnosticar y optimizar consultas y acceso a datos  |
| [3](#-bloque-3--seguridad)                           | Seguridad                  | Semana 4    | Diseñar autenticación y autorización modernas     |
| [4](#-bloque-4--mensajería-y-sistemas-distribuidos) | Mensajería distribuida    | Semanas 5-6 | Diseñar sistemas fiables basados en eventos         |
| [5](#-bloque-5--ingeniería-de-producción)          | Ingeniería de producción | Semana 7    | Operar, observar y recuperar aplicaciones            |
| [6](#-bloque-6--diseño-de-sistemas)                  | Diseño de sistemas         | Semana 8    | Diseñar soluciones técnicas y valorar sus trade-offs |

**Duración estimada:** 8 semanas

---

## 🧭 Cómo usar este roadmap

Este roadmap no pretende repetir fundamentos que ya están dominados por mi parte, como POO, colecciones, Streams o excepciones. El objetivo es profundizar en el comportamiento real de las tecnologías, experimentar y documentar decisiones técnicas.

Cada bloque debe combinar:

- [ ] Estudio de conceptos
- [ ] Pruebas y experimentos locales
- [ ] Ejercicios prácticos
- [ ] Análisis de casos reales

---

## 🔵 Bloque 1 — Java + Spring Boot

**Semana 1 · Fundamentos internos y framework**

### JVM

- Arquitectura de la JVM
- Heap, Stack y Metaspace
- Garbage Collector
  - G1
  - ZGC
  - Diferencias y casos de uso
- Memory leaks
- Threads, concurrencia y sincronización
- Comportamiento ante el consumo excesivo de memoria

### HTTP y Spring MVC

- Ciclo completo de una petición HTTP
- Request lifecycle
- `DispatcherServlet`
- `Controller`, `Service` y `Repository`
- Filtros, interceptores y argument resolvers
- Métodos REST: `GET`, `POST`, `PUT`, `PATCH`, `DELETE`
- HTTP status codes
- Gestión de errores

### Spring Core

- Inversión de control
- Dependency Injection
- `BeanFactory` y `ApplicationContext`
- Ciclo de vida de un bean
- Bean scopes
- `@Component`, `@Service`, `@Repository` y `@Configuration`
- `@Bean` frente a `@Component`
- `@Primary` y `@Qualifier`
- AutoConfiguration y Spring Boot starters

### 🎯 Objetivo

> Ser capaz de explicar exactamente qué ocurre desde que llega una petición HTTP hasta que se devuelve la respuesta.

---

## 🟣 Bloque 2 — Persistencia y rendimiento

**Semanas 2-3 · Prioridad máxima**

Este bloque profundiza en SQL, rendimiento y persistencia, con conceptos y ejercicios para analizar problemas reales de acceso a datos.

### SQL avanzado

- Funcionamiento interno de un motor relacional
- Execution Plans
- Full Table Scan frente a Index Scan
- Índices B-Tree
- Índices compuestos y orden de columnas
- Cardinalidad y selectividad
- JOINs y su coste
- Estadísticas del optimizador
- N+1 queries
- Locks, deadlocks y transacciones
- Isolation levels
- Cómo analizar una query lenta
- Cómo interpretar un `EXPLAIN PLAN`

### Optimización de consultas e INSERT

- Cómo optimizar una consulta sin añadir índices innecesarios
- Batch INSERT y JDBC Batch
- Commit y coste transaccional
- Índices durante inserciones masivas
- Connection pooling
- HikariCP

### JPA e Hibernate

- Entity lifecycle
- Persistence Context
- First Level Cache y Second Level Cache
- Lazy loading y eager loading
- Dirty checking
- Flush frente a commit
- Optimistic y pessimistic locking
- `FetchType` y fetch joins
- N+1 y `EntityGraph`

### Spring Cache

- Funcionamiento de la abstracción de caché
- `@Cacheable`, `@CachePut` y `@CacheEvict`
- Configuración de TTL
- Redis frente a caché local
- Cache invalidation
- Cache stampede
- Problemas de consistencia
- Cuándo NO utilizar caché

### 🎯 Objetivo

> Ante una consulta que tarda 8 segundos, ser capaz de plantear un diagnóstico profesional y justificar cada decisión de optimización.

---

## 🟠 Bloque 3 — Seguridad

**Semana 4 · Seguridad de aplicaciones**

### Spring Security

- `SecurityFilterChain`
- `DelegatingFilterProxy`
- Authentication y authorization
- `AuthenticationManager`
- `AuthenticationProvider`
- `UserDetailsService`
- `SecurityContext`
- Method security

### JWT

- Estructura del token
- Firma y verificación
- Access token y refresh token
- Expiración y revocación
- Stateless authentication
- Riesgos de seguridad

### OAuth2 y OpenID Connect

- Authorization Code Flow
- Client Credentials
- Resource server
- Authorization server
- Scopes y roles
- Diferencia entre OAuth2 y OIDC

### Seguridad de APIs

- CORS y CSRF
- Rate limiting
- API Gateway
- HTTPS y certificados
- Protección frente a ataques habituales

### 🎯 Objetivo

> Diseñar y explicar cómo proteger una arquitectura de microservicios con autenticación centralizada.

---

## 🔴 Bloque 4 — Mensajería y sistemas distribuidos

**Semanas 5-6 · Arquitectura distribuida**

Este bloque busca alcanzar un nivel técnico que permita tomar decisiones de diseño en sistemas distribuidos.

### Apache Kafka

- Arquitectura interna
- Brokers, topics y partitions
- Producers y consumers
- Consumer groups
- Offsets
- Commit sync y async
- Auto commit
- Rebalances
- Consumer lag
- Replication factor
- Acknowledgments
- Retention
- Delivery semantics

### Fiabilidad

- At-most-once
- At-least-once
- Exactly-once
- Idempotencia
- Duplicate messages
- Retry policies
- Dead Letter Queues
- Poison messages
- Backpressure

### Spring for Apache Kafka

- `@KafkaListener`
- `KafkaTemplate`
- Consumer configuration
- `ErrorHandlingDeserializer`
- `CommonErrorHandler`
- Acknowledgment modes
- Gestión de excepciones

### Patrones distribuidos

- Saga pattern
- Choreography frente a orchestration
- Transactional outbox
- Inbox pattern
- Eventual consistency
- Distributed transactions
- Circuit breaker

### 🎯 Objetivo

> Responder con fundamento a preguntas como:

> **“Si apagas un componente consumidor, ¿cómo garantizas que no pierdes los eventos?”**

La respuesta debe conectar offsets, commits, persistencia, reintentos y recuperación del consumidor, no limitarse a una definición memorizada.

---

## 🟢 Bloque 5 — Ingeniería de producción

**Semana 7 · Operación profesional**

Esta sección aprovecha conocimientos previos de Docker, Jenkins, Kibana y sistemas bancarios.

### Testing

- Unit testing e integration testing
- Mockito y JUnit 5
- Spring Boot Test
- Testcontainers
- Contract testing
- Testing de Kafka
- Testing de integración con bases de datos
- Pirámide de testing

El objetivo no es reaprender testing desde cero, sino centrarse en estrategia y calidad de sistemas distribuidos.

### Docker

- Imágenes y contenedores
- Multi-stage builds
- Docker Compose
- Networking
- Volúmenes
- Health checks
- Gestión de configuración y secretos

### Observabilidad

- Logs estructurados
- Métricas
- Distributed tracing
- Correlation IDs
- Prometheus y Grafana
- OpenTelemetry
- Alertas y SLIs/SLOs

### Resiliencia y rendimiento

- Circuit breaker
- Retry y timeout
- Bulkhead
- Rate limiting
- Load balancing
- Thread pools
- Connection pools
- JVM profiling

### 🎯 Objetivo

> Saber desplegar, monitorizar, diagnosticar y recuperar una aplicación en producción.

---

## 🟡 Bloque 6 — Diseño de sistemas

**Semana 8 · Diseño y evaluación de sistemas**

El objetivo de este bloque es diseñar soluciones técnicas y evaluar sus ventajas, limitaciones y alternativas.

### System Design

- Diseñar una API de alto rendimiento
- Diseñar un sistema de procesamiento de eventos
- Diseñar un sistema de pagos
- Diseñar un servicio de notificaciones
- Escalabilidad horizontal y vertical
- Alta disponibilidad
- Consistencia y disponibilidad
- Comunicación síncrona y asíncrona
- Arquitectura hexagonal y Clean Architecture

### Análisis de decisiones técnicas

Analiza decisiones como:

- Comparar Kafka y RabbitMQ según los requisitos del sistema.
- Evaluar Redis frente a Caffeine para distintos escenarios de caché.
- Elegir entre microservicios y un monolito modular.
- Determinar cuándo se necesita una transacción distribuida.
- Identificar y resolver posibles cuellos de botella.
- Elegir cómo garantizar la consistencia de los datos.
- Diseñar respuestas ante fallos parciales de un servicio.

---

## ✅ Progreso

- [X] Bloque 1 — Java y Spring Boot
- [ ] Bloque 2 — Persistencia y rendimiento
- [ ] Bloque 3 — Seguridad
- [ ] Bloque 4 — Mensajería y sistemas distribuidos
- [ ] Bloque 5 — Ingeniería de producción
- [ ] Bloque 6 — Diseño de sistemas
