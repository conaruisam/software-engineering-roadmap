package com.hotel;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class HelloController {

    /***
     * SPRING MVC: Orden de ejecución de los componentes antes de llegar al
     * HelloController
     * // 1. TOMCAT: Recibe la solicitud HTTP y abre un hilo para manejarla
     * 
     * // El segundo paso es opcional, ya que no todos los proyectos utilizan
     * filtros,
     * // pero es común en aplicaciones web para manejar tareas transversales como
     * autenticación, logging, etc.
     * // 2. FILTERS: Procesa la solicitud antes de que llegue al DispatcherServlet
     * (por ejemplo, autenticación, logging, etc)
     * 
     * // 3. DispatcherServlet: Recibe la solicitud HTTP y la envía al controlador
     * // 4. HandlerMapping: Determina qué controlador manejará la solicitud
     * // 5. HandlerAdapter: Invoca el método del controlador correspondiente
     * // 6. HttpMessageConverter: Convierte la respuesta del controlador en un
     * formato adecuado (por ejemplo, JSON, XML, HTML) antes de enviarla al cliente
     * 7. Se devuelve el código de estado HTTP y la respuesta al cliente
     ***/

    @RequestMapping("/")
    public String hello() {
        return "Hello World!";
    }

    /***
     * SPRING MVC: Orden de ejecución para devolver un error 400 (Bad Request)
     * cuando se pasa un nombre inválido
     * // 1. TOMCAT: Recibe la solicitud HTTP y abre un hilo para
     * // 2. FILTERS: Procesa la solicitud antes de que llegue al DispatcherServlet
     * // 3. DispatcherServlet: Recibe la solicitud HTTP y la envía al controlador
     * * // 3.1. HandlerMapping: Determina qué controlador manejará la solicitud
     * * // 3.2. HandlerAdapter: Invoca el método del controlador correspondiente
     * * // 3.3. Al ejecutar el método se comprueba que el nombre NO es valido y se
     * lanza una excepción ResponseStatusException con el código de estado HTTP 400
     * (Bad Request)
     * * // 3.4 HandlerExceptionResolver: Maneja la excepción lanzada por el
     * controlador y genera una respuesta HTTP con el código de estado
     * correspondiente (400 Bad Request)
     * * // 3.5 ExceptionHandlerExceptionResolver: Maneja la excepción
     * lanzada por el controlador y
     * genera una respuesta HTTP con el código de estado correspondiente (400 Bad
     * Request)
     * 4. Se devuelve el código de estado HTTP y la respuesta al cliente
     */
    @RequestMapping("/{name}")
    public String hello(@PathVariable String name) {

        if (name != null && !name.isEmpty() && name.equalsIgnoreCase("isam")) {
            return "Hello, " + name + "!";
        }

        throw new UserNotFoundException("User not found: " + name);
    }

    // Como esta clase extiende de ResponseStatusException, Spring automáticamente
    // devolverá un código de estado HTTP 400 (Bad Request) cuando se lance esta
    // excepción desde el controlador.
    // Siendo usado por el handler de excepciones de Spring para generar la
    // respuesta HTTP correspondiente.
    public final class UserNotFoundException extends ResponseStatusException {
        public UserNotFoundException(String message) {
            super(HttpStatus.BAD_REQUEST, message);
        }
    }
}
