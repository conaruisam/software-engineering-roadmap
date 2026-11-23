package com.hotel;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}
