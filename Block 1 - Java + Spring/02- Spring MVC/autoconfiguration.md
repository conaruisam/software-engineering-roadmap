# Autoconfiguración en Spring Boot

La **autoconfiguración** permite a Spring Boot crear y configurar automáticamente beans a partir de:

- Las dependencias presentes en el classpath.
- Las propiedades configuradas por la aplicación.
- Los beans que ya haya definido el propio desarrollador.
- Las condiciones del contexto de ejecución.

Por ejemplo, si Spring MVC y un servidor embebido como Tomcat están disponibles, Spring Boot puede configurar `DispatcherServlet`, el servidor web y otros componentes necesarios. La configuración se puede sustituir o modificar mediante propiedades o beans personalizados.

## 1. Punto de entrada

Una aplicación Spring Boot suele comenzar con `@SpringBootApplication`:

```java
@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

`@SpringBootApplication` es una anotación compuesta que incluye:

```java
@SpringBootConfiguration
@EnableAutoConfiguration
@ComponentScan
public class Application {
}
```

| Anotación | Función |
| --- | --- |
| `@SpringBootConfiguration` | Identifica la clase como configuración de Spring. Es una especialización de `@Configuration`. |
| `@EnableAutoConfiguration` | Activa el mecanismo de autoconfiguración de Spring Boot. |
| `@ComponentScan` | Busca componentes dentro del paquete de la clase principal y sus subpaquetes. |

El escaneo puede encontrar clases anotadas con `@Component`, `@Service`, `@Repository`, `@Controller` y `@RestController`. Las clases situadas fuera del paquete configurado no se descubrirán automáticamente.

## 2. Cómo funciona la autoconfiguración

El mecanismo sigue este proceso:

1. Spring Boot obtiene las clases de configuración automática disponibles.
2. `AutoConfigurationImportSelector` selecciona las candidatas.
3. Spring evalúa sus condiciones.
4. Solo las configuraciones cuyo conjunto de condiciones se cumple se procesan.
5. Se crean los beans predeterminados siempre que no exista ya una sustitución definida por la aplicación.

Las clases candidatas suelen registrarse en metadatos internos de las dependencias de Spring Boot. No todas las clases disponibles se convierten necesariamente en beans.

## 3. Condiciones de autoconfiguración

Las condiciones permiten que una configuración predeterminada sea aplicada solo cuando sea apropiada.

| Anotación | Condición |
| --- | --- |
| `@ConditionalOnClass` | Una clase indicada está disponible en el classpath. |
| `@ConditionalOnMissingClass` | Una clase indicada no está disponible en el classpath. |
| `@ConditionalOnBean` | Ya existe un bean compatible. |
| `@ConditionalOnMissingBean` | Todavía no existe un bean compatible. |
| `@ConditionalOnProperty` | Una propiedad cumple la condición indicada. |
| `@ConditionalOnWebApplication` | El contexto corresponde a una aplicación web. |
| `@ConditionalOnResource` | Existe un recurso determinado. |

Ejemplo:

```java
@Configuration
@ConditionalOnClass(DataSource.class)
@ConditionalOnMissingBean(DataSource.class)
public class DefaultDataSourceConfiguration {

    @Bean
    public DataSource dataSource() {
        return createDefaultDataSource();
    }
}
```

El bean solo se crea si `DataSource` está disponible en el classpath y la aplicación todavía no ha definido otro bean compatible.

> `@ConditionalOnMissingBean` comprueba el contexto de beans hasta ese punto del proceso. Definir el bean personalizado antes o en una configuración de usuario evita que la configuración automática cree el predeterminado.

## 4. `@ConditionalOnProperty`

`@ConditionalOnProperty` permite activar una configuración a partir de una propiedad.

```java
@Configuration
@ConditionalOnProperty(
    name = "app.audit.enabled",
    havingValue = "true",
    matchIfMissing = false
)
public class AuditConfiguration {

    @Bean
    public AuditService auditService() {
        return new AuditService();
    }
}
```

En este ejemplo:

- `app.audit.enabled=true` activa `AuditConfiguration`.
- Si la propiedad no existe y `matchIfMissing=false`, la condición no se cumple.
- Con `matchIfMissing=true`, la condición podría cumplirse aunque la propiedad no estuviera definida.

## 5. Personalización de la configuración

Una aplicación puede declarar su propio bean para reemplazar el predeterminado:

```java
@Configuration
public class MyDatabaseConfiguration {

    @Bean
    public DataSource dataSource() {
        return createCustomDataSource();
    }
}
```

Si la configuración automática usa `@ConditionalOnMissingBean(DataSource.class)`, no crea su bean predeterminado cuando ya existe una implementación personalizada.

La personalización también puede hacerse mediante propiedades:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/my_database
spring.datasource.username=my_user
spring.datasource.password=my_password
server.port=8080
```

## 6. Excluir una configuración automática

Una configuración automática puede desactivarse mediante la propiedad:

```properties
spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration
```

También puede excluirse en la anotación principal:

```java
@SpringBootApplication(
    exclude = {
        org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class
    }
)
public class Application {
}
```

Se recomienda excluir una configuración solo cuando se proporciona explícitamente un reemplazo o se conoce que el componente no debe configurarse.

## 7. Configuración externa

Externalizar la configuración significa mantener fuera del código Java los valores que pueden cambiar entre entornos.

Spring Boot puede leer configuración desde:

- `application.properties` o `application.yml`.
- Archivos específicos de perfil.
- Variables de entorno.
- Argumentos de ejecución.
- Propiedades del sistema JVM.
- Configuración remota proporcionada por Spring Cloud u otras plataformas.

Esto permite desplegar la misma aplicación con distintos valores para desarrollo, pruebas y producción.

### Archivos base

```yaml
server:
  port: 8080

spring:
  application:
    name: mi-aplicacion
```

Los archivos habituales se colocan en `src/main/resources` o se importan desde otras ubicaciones mediante `spring.config.location` o `spring.config.import`.

Externalizar una contraseña no garantiza que esté protegida: si el archivo se incluye en el repositorio o en el artefacto, cualquier persona con acceso podrá leerlo. Para secretos conviene utilizar variables de entorno, gestores de secretos o sistemas administrados por la plataforma.

## 8. Perfiles

Los perfiles permiten cargar configuraciones diferentes según el entorno. El perfil activo se puede indicar en `application.properties`:

```properties
spring.profiles.active=dev
```

O al ejecutar la aplicación:

```text
java -jar app.jar --spring.profiles.active=prod
```

También admite variables de entorno y propiedades JVM:

```text
SPRING_PROFILES_ACTIVE=prod
-Dspring.profiles.active=prod
```

Spring combina `application.yml` con el archivo específico del perfil activo, como `application-dev.yml` o `application-prod.yml`.

### Ejemplo

`application.yml`:

```yaml
server:
  port: 8080

spring:
  application:
    name: mi-aplicacion
```

`application-dev.yml`:

```yaml
server:
  port: 8081
```

Con el perfil `dev`, el puerto será `8081`. Spring mantiene las propiedades del archivo base que no han sido sobrescritas, así que `spring.application.name` seguirá valiendo `mi-aplicacion`.

Si una propiedad aparece en ambos archivos con valores diferentes, prevalece la definida en el archivo del perfil activo. El orden exacto puede depender de si existen varios archivos, perfiles o fuentes externas, porque Spring aplica una jerarquía de precedencia.

## 9. Acceso a propiedades

### `@Value`

`@Value` obtiene una propiedad concreta:

```java
@Component
public class ApiClient {

    public ApiClient(
        @Value("${app.api.base-url}") String baseUrl,
        @Value("${app.api.timeout:5000}") int timeout
    ) {
        // Inicializar el cliente.
    }
}
```

El valor después de `:` es un valor predeterminado. Por ejemplo, si `app.api.timeout` no existe, se utiliza `5000`.

`@Value` es útil para pocos valores aislados. Para configuraciones grandes no ofrece validación estructurada ni facilita agrupar propiedades relacionadas.

### `@ConfigurationProperties`

`@ConfigurationProperties` vincula un grupo de propiedades con una clase tipada:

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

Configuración:

```properties
app.kafka.bootstrap-servers=localhost:9092
app.kafka.topic=orders
app.kafka.group-id=order-service
app.kafka.auto-commit=false
```

Spring transforma el nombre de la propiedad de formato kebab-case, como `bootstrap-servers`, al componente `bootstrapServers` del record.

Para registrar la clase se puede utilizar `@ConfigurationPropertiesScan` en la clase principal:

```java
@SpringBootApplication
@ConfigurationPropertiesScan
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

También puede activarse una clase concreta con `@EnableConfigurationProperties(KafkaProperties.class)`.

## 10. Ejemplo completo de configuración de Kafka

Se puede validar la configuración y mantenerla centralizada:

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

El registro se realiza mediante escaneo:

```java
@SpringBootApplication
@ConfigurationPropertiesScan
public class Application {
}
```

El servicio recibe la configuración mediante inyección de constructor:

```java
@Service
public class KafkaProducerService {

    private final KafkaProperties properties;

    public KafkaProducerService(KafkaProperties properties) {
        this.properties = properties;
    }

    public void send(String message) {
        // Utilizar properties.bootstrapServers(), properties.topic(), etc.
    }
}
```

Esta organización evita cadenas `@Value("${...}")` dispersas y permite reutilizar, validar y probar la configuración como una unidad.

## 11. `bootstrap.properties` y `bootstrap.yml`

En aplicaciones antiguas basadas en Spring Cloud, `bootstrap.properties` o `bootstrap.yml` se utilizaban para cargar configuración remota antes de iniciar el contexto principal.

En Spring Boot moderno, el contexto principal puede cargar directamente configuraciones externas mediante `application.properties`, `application.yml` y `spring.config.import`.

`bootstrap.yml` y `spring.config.import` no deben confundirse:

- El archivo bootstrap pertenece al modelo antiguo de Spring Cloud.
- `spring.config.import` importa configuración externa dentro del arranque normal de Spring Boot.

## 12. Diagnóstico de la autoconfiguración

La propiedad `debug=true` añade al arranque un informe que muestra qué configuraciones automáticas positivas y negativas han sido evaluadas:

```properties
debug=true
```

Si se utiliza Spring Boot Actuator, el endpoint `/actuator/conditions` ofrece un informe más detallado:

```properties
management.endpoints.web.exposure.include=health,conditions
```

El informe puede indicar:

- Configuraciones aplicadas.
- Configuraciones excluidas.
- Condiciones positivas que se cumplen.
- Condiciones negativas que impiden la creación de beans.

## 13. Resumen

- `@SpringBootApplication` combina configuración, autoconfiguración y escaneo de componentes.
- Las configuraciones automáticas son candidatas que solo se aplican si cumplen sus condiciones.
- `@ConditionalOnMissingBean` permite que los beans personalizados tengan prioridad.
- Las propiedades externas permiten cambiar el comportamiento sin recompilar.
- Los perfiles permiten combinar una configuración base con ajustes específicos de entorno.
- `@Value` sirve para propiedades individuales y `@ConfigurationProperties` para grupos estructurados.
- Excluir una configuración requiere reemplazar correctamente el comportamiento que proporciona.

## Preguntas de entrevista

- ¿Qué hace `@SpringBootApplication`?
- ¿Qué diferencia hay entre `@SpringBootConfiguration`, `@Configuration` y `@EnableAutoConfiguration`?
- ¿Qué papel tiene `AutoConfigurationImportSelector`?
- ¿Cómo decide Spring Boot si una configuración automática debe aplicarse?
- ¿Qué ocurre si se define un bean personalizado para un componente ya configurado automáticamente?
- ¿Qué diferencia hay entre `@ConditionalOnBean` y `@ConditionalOnMissingBean`?
- ¿Por qué es importante externalizar la configuración?
- Si `application.yml` define el puerto `8080` y `application-dev.yml` define `8081`, ¿qué puerto se utiliza con el perfil `dev`?
- ¿Qué diferencia existe entre `@Value` y `@ConfigurationProperties`?
- ¿Cómo se activa el perfil `prod` sin modificar el código?
- ¿Cómo organizarías varias propiedades relacionadas, como las de Kafka?
