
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


## 7. `AutoConfigurationImportSelector`

- Participa en la selección de las configuraciones automáticas.
- Descubre las candidatas disponibles.
- Permite aplicar filtros y mecanismos de selección.
- Las condiciones de Spring determinan posteriormente qué configuraciones y beans pueden aplicarse.

## 8. `application.properties`, perfiles y bootstrap

### Externalización de la configuración

Externalizar la configuración significa mantener fuera del código Java los valores que pueden cambiar entre entornos o que contienen información sensible. Spring puede obtenerlos de archivos, variables de entorno, argumentos de inicio o sistemas externos.

Esta separación permite utilizar la misma aplicación en desarrollo, pruebas y producción sin recompilarla. Además, facilita mantener fuera del repositorio datos sensibles como contraseñas de base de datos, claves de acceso o credenciales de servicios externos.

No conviene considerar que guardar una contraseña en `application.properties` la hace segura. Si el archivo forma parte del repositorio o del artefacto desplegado, también se distribuirá con él. Para datos sensibles es preferible utilizar variables de entorno, secretos administrados por la plataforma o un servicio especializado de gestión de configuración.

### `application.properties` o `application.yml`

Estos archivos contienen la configuración externa de la aplicación: puerto del servidor, conexión a bases de datos, niveles de logging y otras propiedades. Spring Boot los busca, entre otros lugares, en el directorio raíz, en `src/main/resources` y en rutas indicadas mediante argumentos o variables de entorno.

Las propiedades pueden variar por entorno o convertirse en clases Java mediante `@ConfigurationProperties`:

```java
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private String name;

    // getters y setters
}
```

El valor `app.name` de `application.properties` o `application.yml` se enlaza automáticamente con la propiedad `name` de la clase.

### Perfiles

Los perfiles permiten activar configuraciones específicas según el entorno:

```properties
spring.profiles.active=dev
```

También pueden seleccionarse al iniciar la aplicación:

```text
java -jar app.jar --spring.profiles.active=prod
```

También puede definirse mediante una variable de entorno o una propiedad JVM:

```text
SPRING_PROFILES_ACTIVE=prod
-Dspring.profiles.active=prod
```

Spring carga, además del archivo base `application.properties`, el archivo específico del perfil activo, por ejemplo `application-dev.properties` o `application-prod.properties`. Las propiedades del perfil pueden sobrescribir las del archivo base.

Por ejemplo, si `application.yml` contiene:

```yaml
server:
  port: 8080

spring:
  application:
    name: mi-aplicacion
```

Y `application-dev.yml` contiene:

```yaml
server:
  port: 8081
```

Al activar el perfil `dev`, Spring utiliza el puerto `8081` porque el archivo específico sobrescribe la propiedad `server.port` del archivo base.

Las propiedades no se sustituyen por completo. Spring combina ambos archivos y mantiene `spring.application.name` si no está definido en `application-dev.yml`. Si una propiedad aparece en ambos archivos y tiene valores diferentes, la propiedad específica del perfil activo tiene prioridad.

Conviene evitar incluir datos sensibles como contraseñas en archivos versionados; es preferible usar variables de entorno o un gestor de secretos.

### Bootstrap

`bootstrap.properties` o `bootstrap.yml` se usaba principalmente en aplicaciones basadas en Spring Cloud para cargar configuración remota y establecer parámetros necesarios antes de que se iniciara el contexto principal.

En los modelos modernos de Spring Boot y Spring Cloud, el archivo bootstrap suele no ser necesario. Muchas configuraciones remotas se cargan ahora a través de `application.properties`, `application.yml` o de mecanismos específicos de configuración y descubrimiento de servicios.

El archivo de bootstrap y `spring.config.import` no deben confundirse: el primero forma parte del contexto antiguo de Spring Cloud, mientras que `spring.config.import` permite importar configuración externa desde el contexto normal de Spring Boot.

### `@Value` frente a `@ConfigurationProperties`

`@Value` permite inyectar una propiedad individual:

```java
@Component
public class ApiClient {

    private final String baseUrl;

    public ApiClient(@Value("${app.api.base-url}") String baseUrl) {
        this.baseUrl = baseUrl;
    }
}
```

Es adecuada para uno o unos pocos valores aislados. Si se utiliza con propiedades opcionales, puede proporcionarse un valor predeterminado:

```java
@Value("${app.api.timeout:5000}")
private int timeout;
```

`@ConfigurationProperties` agrupa varias propiedades relacionadas en una clase tipada:

```java
@ConfigurationProperties(prefix = "app.kafka")
public record KafkaProperties(
    String bootstrapServers,
    String topic,
    String groupId,
    boolean autoCommit
) {
}
```

Las propiedades de ejemplo serían:

```properties
app.kafka.bootstrap-servers=localhost:9092
app.kafka.topic=orders
app.kafka.group-id=order-service
app.kafka.auto-commit=false
```

La clase debe activarse en el contexto con `@EnableConfigurationProperties(KafkaProperties.class)` o con `@ConfigurationPropertiesScan`.

`@ConfigurationProperties` es preferible para configuraciones extensas o estructuradas, ya que proporciona nombres coherentes, validación y una forma más sencilla de reutilizar y probar la configuración.

### Organización de una configuración de Kafka

Cuando existen muchas propiedades relacionadas, conviene agruparlas en una clase inmutable de tipo `@ConfigurationProperties`. Por ejemplo:

```java
@ConfigurationProperties(prefix = "app.kafka")
@Validated
public record KafkaProperties(
    @NotBlank String bootstrapServers,
    @NotBlank String topic,
    @NotBlank String groupId,
    boolean autoCommit
) {
}
```

La clase puede inyectarse en un servicio mediante constructor:

```java
@Service
public class KafkaProducerService {

    private final KafkaProperties properties;

    public KafkaProducerService(KafkaProperties properties) {
        this.properties = properties;
    }

    public void send(String message) {
        // Crear o utilizar el productor de Kafka con properties.bootstrapServers()
        // y properties.topic().
    }
}
```

Esta organización mantiene las propiedades centralizadas y evita que el servicio utilice cadenas literales como `@Value("${...}")` repetidas por el código.

## 9. Diagnóstico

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
- ¿Por qué es importante externalizar la configuración de una aplicación?
- Si `application.yml` define el puerto `8080` y `application-dev.yml` define `8081`, ¿qué puerto se utiliza con el perfil `dev` y qué ocurre con las demás propiedades?
- ¿Qué diferencia existe entre `@Value` y `@ConfigurationProperties`?
- ¿Cómo se activa el perfil `prod` sin modificar el código?
- ¿Cómo organizarías varias propiedades de Kafka y cómo las utilizarías desde un servicio?
