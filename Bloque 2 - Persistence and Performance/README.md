## 🟣 Bloque 2 — Persistencia y rendimiento

**Semanas 2-3 · Prioridad máxima**

Este bloque tiene especial importancia para dominar las preguntas relacionadas con SQL, rendimiento y persistencia realizadas en entrevistas técnicas.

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
