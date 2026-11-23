# Spring MVC

## 1. What is it?

Spring MVC es el módulo de Spring que implementa el modelo MVC para construir aplicaciones web y APIs REST sobre la API de Servlet.

Su responsabilidad principal es recibir una petición HTTP, seleccionar el código que debe procesarla, ejecutar la lógica de negocio y convertir la respuesta en una respuesta HTTP.

## 2. Internal Architecture

| Componente                     | Responsabilidad                                                                                         |
| ------------------------------ | ------------------------------------------------------------------------------------------------------- |
| **Cliente HTTP**         | Envía la petición y recibe la respuesta.                                                              |
| **Tomcat**               | Servidor embebido que recibe la conexión, procesa HTTP y entrega la petición a un hilo de ejecución. |
| **Servlet Filters**      | Ejecutan lógica transversal antes o después de la petición: seguridad, logging, CORS, etc.           |
| **DispatcherServlet**    | Servlet frontal de Spring MVC que coordina el procesamiento de cada petición.                          |
| **HandlerMapping**       | Determina qué controlador o handler debe atender la petición.                                         |
| **HandlerAdapter**       | Invoca el handler seleccionado y adapta sus parámetros y resultado al formato esperado por Spring MVC. |
| **Controller**           | Recibe los datos preparados por Spring y delega la lógica de negocio a los servicios.                  |
| **Service**              | Contiene la lógica de negocio de la aplicación.                                                       |
| **Repository**           | Accede a la capa de persistencia y a las fuentes de datos.                                              |
| **HttpMessageConverter** | Convierte la representación HTTP, por ejemplo JSON, a objetos Java y viceversa.                        |
| **Jackson**              | Biblioteca habitual utilizada por Spring para serializar y deserializar JSON.                           |

## 3. How does it work?

El ciclo de vida de una petición HTTP suele ser:

```http
GET /users/123 HTTP/1.1
Host: localhost:8080
Accept: application/json
```

1. **El cliente HTTP envía la petición.** Incluye el método, la ruta, las cabeceras y, opcionalmente, el cuerpo.
2. **Tomcat recibe la conexión.** Procesa el protocolo HTTP y asigna la petición a un hilo de su pool.
3. **Los Servlet Filters se ejecutan.** Pueden rechazar la petición, modificarla o añadir información antes de continuar.
4. **DispatcherServlet recibe la petición.** Actúa como punto de entrada central de Spring MVC.
5. **HandlerMapping selecciona el handler.** Busca el método que coincide con la ruta, el método HTTP y las demás condiciones.
6. **HandlerAdapter prepara e invoca el handler.** Convierte cabeceras, parámetros, variables de ruta y cuerpos HTTP en variables Java.
7. **Controller -> Service -> Repository ejecuta la lógica.** El controlador delega la operación y puede consultar o modificar datos.
8. **HttpMessageConverter convierte la respuesta.** Jackson serializa el objeto Java a JSON cuando corresponde.
9. **Spring devuelve la respuesta HTTP.** Incluye código de estado, cabeceras y cuerpo.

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
