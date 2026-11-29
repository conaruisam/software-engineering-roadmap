
# Autoconfiguración en Spring Boot

La **autoconfiguración** permite a Spring Boot crear y configurar automáticamente beans a partir de las dependencias disponibles en el classpath y de las propiedades definidas por la aplicación.

Por ejemplo, si están presentes Spring MVC y un contenedor embebido como Tomcat, Spring Boot puede configurar `DispatcherServlet` y el servidor web sin que sea necesario declarar todo manualmente.

El resultado final siempre puede modificarse mediante propiedades de configuración o mediante beans personalizados definidos por la aplicación.

## 1. Punto de entrada: `@SpringBootApplication`

Una aplicación Spring Boot puede incluir una clase principal con la anotación `@SpringBootApplication`:

```java
@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

`@SpringBootApplication` equivale a aplicar tres anotaciones:

```java
@SpringBootConfiguration
@EnableAutoConfiguration
@ComponentScan
public class Application {
}
```

### `@SpringBootConfiguration`

Marca la clase como fuente de configuración de Spring. Es una especialización de `@Configuration`.

Permite declarar beans mediante métodos anotados con `@Bean`.

### `@EnableAutoConfiguration`

Activa el mecanismo de configuración automática de Spring Boot.

Spring Boot analiza las dependencias y propiedades disponibles, y aplica únicamente las configuraciones compatibles con el contexto de la aplicación.

### `@ComponentScan`

Busca componentes Spring dentro del paquete de la clase principal y sus subpaquetes.

Entre los componentes que puede descubrir se incluyen clases con `@Component`, `@Service`, `@Repository`, `@Controller` y `@RestController`.

## 2. Funcionamiento de la autoconfiguración

La autoconfiguración se basa en condiciones. Las clases de configuración automática se cargan, pero sus beans solo se crean si se cumplen las condiciones establecidas.

El proceso general es el siguiente:

1. Spring Boot carga la configuración automática disponible.
2. Comprueba las dependencias presentes en el classpath.
3. Lee las propiedades de la aplicación.
4. Comprueba si existen beans definidos por el usuario.
5. Crea únicamente los beans que cumplen las condiciones y no tienen sustitutos personalizados.

## 3. Anotaciones condicionales

| Anotación | Condición |
| --- | --- |
| `@ConditionalOnClass` | Una clase determinada existe en el classpath. |
| `@ConditionalOnMissingClass` | Una clase determinada no existe en el classpath. |
| `@ConditionalOnBean` | Ya existe un bean de un tipo determinado. |
| `@ConditionalOnMissingBean` | Todavía no existe un bean del tipo determinado. |
| `@ConditionalOnProperty` | Una propiedad cumple el nombre y el valor indicados. |
| `@ConditionalOnWebApplication` | El contexto es una aplicación web compatible. |

Estas condiciones permiten que una configuración predeterminada sea aplicada solo cuando sea apropiada.

## 4. Ejemplo simplificado

Una configuración automática de Spring Boot puede configurarse de forma parecida a este ejemplo:

```java
@Configuration
@ConditionalOnClass(DataSource.class)
@ConditionalOnMissingBean(DataSource.class)
public class MyDataSourceAutoConfiguration {

    @Bean
    public DataSource dataSource() {
        return createDefaultDataSource();
    }
}
```

En este caso, Spring crea el `DataSource` solo si:

- La clase `DataSource` está disponible en el classpath.
- La aplicación todavía no ha definido su propio bean `DataSource`.

## 5. Personalización

La aplicación tiene prioridad sobre la configuración automática. Para personalizar un componente, se puede declarar el bean correspondiente.

Por ejemplo:

```java
@Configuration
public class MyDatabaseConfiguration {

    @Bean
    public DataSource dataSource() {
        return createCustomDataSource();
    }
}
```

Gracias a `@ConditionalOnMissingBean`, la configuración automática no crea su propia instancia de `DataSource` si ya existe una personalizada.

También es posible modificar muchas configuraciones predeterminadas mediante propiedades. Por ejemplo:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/my_database
spring.datasource.username=my_user
spring.datasource.password=my_password
server.port=8080
```

## 6. Exclusión de la autoconfiguración

Una configuración automática puede desactivarse mediante la propiedad `spring.autoconfigure.exclude`:

```properties
spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration
```

También puede desactivarse desde la anotación principal:

```java
@SpringBootApplication(
    exclude = {
        org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class
    }
)
public class Application {
}
```

Se recomienda excluir una configuración automática solo cuando se conoce el reemplazo personalizado o se quiere evitar que Spring configure ese componente.

## 7. Diagnóstico

Para ver qué configuraciones automáticas se han aplicado y cuáles han sido rechazadas, se puede ejecutar la aplicación con el siguiente nivel de depuración:

```properties
debug=true
```

Otra opción es usar el endpoint de actuator `conditions` si está habilitado `spring-boot-starter-actuator`:

```text
/actuator/conditions
```

Este informe incluye las condiciones positivas y negativas que han decidido si una configuración automática debía aplicarse.

## Preguntas de entrevista

- ¿Qué hace `@SpringBootApplication`?
- ¿Qué diferencia hay entre `@Configuration` y `@SpringBootConfiguration`?
- ¿Cómo decide Spring Boot si debe crear un bean automáticamente?
- ¿Qué ocurre si la aplicación define un bean que coincide con uno de la configuración automática?
- ¿Cuál es la función de `@ConditionalOnMissingBean`?
- ¿Cómo se desactiva una configuración automática?