# Primeros pasos con Spring MVC

Spring MVC permite crear aplicaciones web organizando el manejo de las solicitudes HTTP en controladores. El `DispatcherServlet` recibe la solicitud y orquesta todo el proceso:

1. El `HandlerMapping` localiza el controlador y el método que corresponden a la ruta.
2. El `HandlerAdapter` prepara e invoca ese método.
3. El controlador puede delegar la lógica en otros componentes --> Service, repositories...
4. Si la respuesta debe transformarse, el `HttpMessageConverter` la convierte al formato correspondiente, como JSON.

Un controlador sencillo que responde a una ruta podría ser:

```java
@RestController
public class InicioController {

    @GetMapping("/")
    public String inicio() {
        return "Hola, Spring MVC";
    }
}
```

En este ejemplo, una solicitud `GET /` llega al método `inicio()` y su resultado se devuelve como respuesta HTTP. `@RestController` indica que el valor retornado se escribe directamente en la respuesta; para renderizar una página HTML se suele usar `@Controller` junto con una vista.

El `DispatcherServlet` coordina este flujo; normalmente no es necesario invocarlo directamente desde el controlador.





## Manejo de errores.

Si ocurre una excepción durante el procesamiento de una solicitud, el `DispatcherServlet` intenta resolverla mediante la cadena de `HandlerExceptionResolver`. Así, puede devolver una respuesta de error adecuada en lugar de dejar que la excepción llegue sin gestionar al cliente.

En una aplicación Spring MVC, lo habitual es manejar estos errores con `@ExceptionHandler`, que permite definir cómo responder ante excepciones concretas. Se puede declarar en un controlador para tratar errores de ese controlador, o en una clase anotada con `@ControllerAdvice` para aplicar el manejo a varios controladores. Por ejemplo:

```java
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<String> manejarNoEncontrado(RecursoNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
}
```

En este caso, si se lanza `RecursoNoEncontradoException`, Spring devuelve un `404 Not Found` con el mensaje como cuerpo de la respuesta. `@RestControllerAdvice` combina `@ControllerAdvice` y `@ResponseBody`, por lo que la respuesta se escribe directamente, por ejemplo, como texto o JSON.