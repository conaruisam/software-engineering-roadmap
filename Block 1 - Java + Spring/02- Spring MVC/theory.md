# Spring MVC

## 1. What is it?

Spring MVC es el módulo de Spring que implementa el modelo MVC para construir aplicaciones web y APIs REST sobre la API de Servlet.

Su responsabilidad principal es recibir una petición HTTP, seleccionar el código que debe procesarla, ejecutar la lógica de negocio y convertir la respuesta en una respuesta HTTP.

## 2. Internal Architecture

| Componente                         | Responsabilidad                                                                                                                    |
| ---------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------- |
| **Cliente HTTP**             | Envía la petición y recibe la respuesta.                                                                                         |
| **Tomcat**                   | Servidor embebido que recibe la conexión, procesa HTTP y entrega la petición a un hilo de ejecución.                            |
| **Servlet Filters**          | Ejecutan lógica transversal antes o después de la petición: seguridad, logging, CORS, etc.                                      |
| **DispatcherServlet**        | Servlet frontal que orquesta el procesamiento de cada petición en Spring MVC, delegando tareas a sus componentes.                 |
| **HandlerMapping**           | Determina qué controlador o handler debe atender la petición; no invoca el handler ni convierte el cuerpo HTTP.                  |
| **HandlerAdapter**           | Invoca el handler seleccionado y coordina la resolución de sus argumentos y el procesamiento de su resultado.                     |
| **Argument resolvers**       | Preparan los argumentos del método, por ejemplo `@PathVariable`, `@RequestParam` y `@RequestBody`.                          |
| **Controller**               | Recibe los datos preparados por Spring y delega la lógica de negocio a los servicios.                                             |
| **Service**                  | Contiene la lógica de negocio de la aplicación.                                                                                  |
| **Repository**               | Accede a la capa de persistencia y a las fuentes de datos.                                                                         |
| **HttpMessageConverter**     | Convierte el cuerpo HTTP a objetos Java y viceversa; se usa, por ejemplo, para leer `@RequestBody` y escribir `@ResponseBody`. |
| **HandlerExceptionResolver** | Resuelve excepciones del procesamiento MVC y permite generar una respuesta HTTP de error.                                          |
| **Jackson**                  | Biblioteca habitual utilizada por los convertidores de Spring para serializar y deserializar JSON.                                 |

## 3. How does it work?

El `DispatcherServlet` es quien **orquesta el flujo dentro de Spring MVC**: consulta los `HandlerMapping`, obtiene el `HandlerAdapter` adecuado y coordina la invocación del handler. No realiza por sí mismo todas las tareas; los resolutores de argumentos y los `HttpMessageConverter`, entre otros componentes, se encargan de responsabilidades concretas.

El ciclo de una petición HTTP suele ser:

```http
GET /users/123 HTTP/1.1
Host: localhost:8080
Accept: application/json
```

```text
Cliente HTTP
  -> Tomcat
  -> Servlet Filters
  -> DispatcherServlet (orquesta Spring MVC)
       -> HandlerMapping (encuentra el handler)
       -> HandlerAdapter (coordina su invocación)
            -> Argument resolvers (preparan sus argumentos)
                 -> HttpMessageConverter, si hay @RequestBody
                      -> JSON recibido se deserializa a objeto Java
            -> Controller -> Service -> Repository
            -> HttpMessageConverter, si la respuesta requiere un cuerpo
                 -> objeto Java se serializa a JSON
       -> HandlerExceptionResolver, si ocurre una excepción que debe resolverse
  -> Servlet Filters completan su procesamiento
  -> Tomcat envía la respuesta HTTP
```

1. **El cliente envía la petición.** Incluye el método, la ruta, las cabeceras y, opcionalmente, el cuerpo.
2. **Tomcat recibe la petición** y, en el modelo tradicional de Spring MVC, la procesa en un hilo de su pool.
3. **Los Servlet Filters se ejecutan** antes de llegar al servlet. Pueden rechazar la petición, modificarla o añadir información.
4. **El `DispatcherServlet` recibe la petición** y coordina el procesamiento MVC.
5. **`HandlerMapping` encuentra el handler** que coincide con la ruta, el método HTTP y las demás condiciones. No llama al `HttpMessageConverter`.
6. **El `HandlerAdapter` invoca el handler.** Los argument resolvers preparan sus parámetros: por ejemplo, convierten una variable de ruta como `"123"` a `Long`. Para un `@RequestBody`, un `HttpMessageConverter` lee el cuerpo y, si es JSON, normalmente Jackson lo deserializa a un objeto Java.
7. **Se ejecuta la lógica de la aplicación.** El método del controlador puede delegar en un servicio y este en un repositorio.
8. **Se procesa el resultado.** Si el controlador devuelve un cuerpo (por ejemplo, con `@RestController`), un `HttpMessageConverter` lo escribe en la respuesta; para JSON, normalmente Jackson serializa el objeto Java. En una petición `GET` sin cuerpo, no hace falta convertir un cuerpo de entrada, pero sí puede haber conversión al generar la respuesta.
9. **Se resuelven las excepciones**, si las hay y existe un `HandlerExceptionResolver` aplicable. La respuesta final incluye el estado HTTP, las cabeceras y, cuando corresponda, el cuerpo.
10. **La respuesta vuelve por los filtros** y Tomcat la envía al cliente.

## 4. Practical examples

En un modelo tradicional de Spring MVC, Tomcat recibe la petición y la procesa mediante un hilo de su pool. El hilo recorre la cadena de filtros y el flujo de Spring MVC hasta completar la respuesta.

<details>
<summary>Ver diagrama del modelo de hilos de Tomcat</summary>

![Modelo de hilos de Tomcat](assets/TOMCAT_THREADS.png)

</details>

## 5. Configuration

Las aplicaciones Spring Boot pueden configurar Tomcat y el servidor HTTP mediante `application.properties` o `application.yml`.

```properties
server.port=8080
server.tomcat.threads.min-spare=10
server.tomcat.threads.max=200
```

Los endpoints se configuran normalmente con anotaciones como `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@RequestParam` y `@PathVariable`.

## 6. Common problems

- **404 Not Found:** no existe una ruta compatible con el método HTTP, el patrón o las condiciones configuradas.
- **400 Bad Request:** los parámetros o el cuerpo de la petición no tienen el formato esperado.
- **415 Unsupported Media Type:** el `Content-Type` de la petición no tiene un converter compatible.
- **406 Not Acceptable:** Spring no puede producir una representación compatible con el `Accept` solicitado.
- **500 Internal Server Error:** se ha producido una excepción no controlada durante el procesamiento.
- **Bloqueos o latencia alta:** el hilo de Tomcat puede quedar ocupado esperando operaciones lentas o bloqueantes.

## 7. Troubleshooting

Para analizar una petición que no funciona como se espera:

1. Revisar el método HTTP y la ruta completa.
2. Comprobar las cabeceras `Content-Type` y `Accept`.
3. Verificar que exista una ruta en `HandlerMapping`.
4. Revisar los logs de filtros, interceptores y excepciones.
5. Confirmar que el `HttpMessageConverter` puede leer o escribir el tipo requerido.
6. Medir el tiempo de cada capa: Tomcat, controlador, servicio y repositorio.

## 8. Performance considerations

- El tamaño del pool de hilos de Tomcat limita la cantidad de peticiones que pueden ejecutarse simultáneamente.
- Las operaciones de entrada/salida bloqueantes deben gestionarse con cuidado para no mantener ocupados todos los hilos disponibles.
- Reducir el trabajo innecesario en filtros y controladores mejora la latencia.
- Los convertidores y la serialización pueden tener costes relevantes en respuestas grandes.
- Las respuestas deben medir y limitar el volumen de datos devuelto.

## 9. Interview questions

- ¿Qué diferencia hay entre `DispatcherServlet`, `HandlerMapping` y `HandlerAdapter`?
- ¿Qué ocurre durante el procesamiento de una petición en Spring MVC?
- ¿Cómo convierte Spring el cuerpo JSON de una petición en un objeto Java?
- ¿Cómo se selecciona el controlador que atenderá una petición?
- ¿Qué responsabilidad tienen los filtros respecto a los controladores?
- ¿Qué ocurre si el hilo de Tomcat queda bloqueado?
- ¿Cuándo se utiliza `@RestController` y qué relación tiene con `@Controller`?

## 10. References
