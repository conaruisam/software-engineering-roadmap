# Apache Tomcat

Apache Tomcat es un servidor de aplicaciones ligero que implementa tecnologías Java EE/Jakarta EE, principalmente **Servlets** y **JavaServer Pages (JSP)**. Recibe solicitudes HTTP, las entrega a las aplicaciones Java y devuelve las respuestas al navegador o cliente. También se utiliza con frecuencia para ejecutar aplicaciones Spring MVC.

En el caso de Spring MVC, Tomcat es el primer componente que actúa ante una petición web.

Para procesar la petición, Tomcat toma un hilo disponible de su pool.

![Modelo de hilos de Tomcat](assets/TOMCAT_THREADS.png)

El siguiente componente del flujo es el conjunto de filtros de Servlet o el `DispatcherServlet`.

# Troubleshooting

Si una aplicación presenta latencia alta y peticiones encoladas, no debemos asumir que aumentar el tamaño del pool de hilos será suficiente. Primero debemos buscar el cuello de botella y comprobar si está relacionado con los hilos o con otro componente: el tiempo de respuesta de las consultas, llamadas a otros servicios, operaciones bloqueantes u otros factores.

