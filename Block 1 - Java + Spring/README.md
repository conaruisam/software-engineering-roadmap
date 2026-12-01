# Bloque 1 — Java + Spring

Contenido técnico para profundizar en el funcionamiento interno de Java y Spring.

## Máquina virtual de Java

- Arquitectura de la JVM
- Heap, Stack y Metaspace
- Garbage Collector:
  - G1
  - ZGC
  - Diferencias y casos de uso
- Memory leaks
- Threads
- Concurrencia y sincronización
- Comportamiento ante el consumo excesivo de memoria

## HTTP y Spring MVC

- Ciclo completo de una petición HTTP
- Request lifecycle
- `DispatcherServlet`
- `Controller`, `Service` y `Repository`
- Filtros
- Interceptores
- Argument resolvers
- Métodos REST:
  - `GET`
  - `POST`
  - `PUT`
  - `PATCH`
  - `DELETE`
- HTTP status codes
- Gestión de errores

## Spring Core

- Inversión de control
- Inyección de dependencias
- `BeanFactory`
- `ApplicationContext`
- Ciclo de vida de un bean
- Bean scopes
- Anotaciones principales:
  - `@Component`
  - `@Service`
  - `@Repository`
  - `@Configuration`
- `@Bean` frente a `@Component`
- `@Primary` y `@Qualifier`
- Auto-configuration
- Spring Boot starters

## Objetivo

> Ser capaz de explicar exactamente qué ocurre desde que llega una petición HTTP hasta que se devuelve la respuesta.
