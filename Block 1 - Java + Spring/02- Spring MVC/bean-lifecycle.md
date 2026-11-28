# Ciclo de vida de un bean en Spring

Un **bean** es un objeto cuya creación y ciclo de vida administra el contenedor de Spring, normalmente un `ApplicationContext`. Por defecto, los beans tienen scope `singleton`: Spring mantiene una instancia por contexto.

## Etapas del ciclo de vida

1. **Registro de definiciones.** Spring descubre las clases anotadas (`@Component`, `@Service`, `@Repository`, `@Controller`) y los métodos `@Bean`. Registra qué objetos debe crear y cómo configurarlos. En esta etapa aún no necesariamente existen las instancias.
2. **Preparación del contexto.** Spring permite que los `BeanFactoryPostProcessor` modifiquen definiciones y registra los `BeanPostProcessor` que participarán en la creación de los beans.
3. **Creación e inyección.** Al iniciar el contexto, Spring crea los singleton no perezosos. Para inyección por constructor, resuelve y crea primero las dependencias necesarias y luego invoca el constructor del bean. Después completa la inyección por setter o campo, si se usa. Por eso el orden sigue las dependencias, no una secuencia arbitraria.
4. **Callbacks `Aware` (si aplican).** Spring puede proporcionar información del contenedor a interfaces como `BeanNameAware` o `ApplicationContextAware`.
5. **Inicialización.** Se ejecutan los `BeanPostProcessor` antes de la inicialización, los métodos `@PostConstruct`, `InitializingBean.afterPropertiesSet()` y el método de inicialización configurado con `@Bean(initMethod = "...")`, si existen.
6. **Postprocesamiento después de la inicialización.** Se ejecutan los `BeanPostProcessor` después de los callbacks de inicialización. Algunos pueden envolver el bean en un proxy; si ocurre, Spring expone ese proxy como referencia del bean. No todos los beans reciben uno. Para más información, consulta [Proxies en Spring](./Proxies.md).
7. **Uso.** Otros componentes obtienen la referencia administrada por Spring. Si es un proxy, las llamadas pasan por él antes de llegar al objeto original.
8. **Destrucción.** Al cerrar el contexto, Spring ejecuta los callbacks de destrucción de los singleton, como `@PreDestroy`, `DisposableBean.destroy()` y el método configurado con `destroyMethod`.

Los pasos opcionales solo ocurren si el bean usa esos mecanismos. Beans independientes pueden inicializarse en distinto orden. Un bean `@Lazy` se crea cuando se solicita por primera vez, no necesariamente durante el arranque.

## Ejemplo: de su registro al cierre

Esta configuración registra dos definiciones de bean. `NotificationService` necesita `SmsGateway`, así que Spring crea e inicializa primero la dependencia.

```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class AppConfig {

    @Bean
    SmsGateway smsGateway() {
        return new SmsGateway();
    }

    @Bean
    NotificationService notificationService(SmsGateway smsGateway) {
        return new NotificationService(smsGateway);
    }
}
```

Los beans usan el constructor para recibir sus dependencias y callbacks para mostrar la inicialización y la destrucción:

```java
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

class SmsGateway {

    SmsGateway() {
        System.out.println("SmsGateway: constructor");
    }

    @PostConstruct
    void initialize() {
        System.out.println("SmsGateway: inicializado");
    }

    void send(String message) {
        System.out.println("SMS enviado: " + message);
    }

    @PreDestroy
    void close() {
        System.out.println("SmsGateway: destruido");
    }
}

class NotificationService {
    private final SmsGateway smsGateway;

    NotificationService(SmsGateway smsGateway) {
        this.smsGateway = smsGateway;
        System.out.println("NotificationService: constructor");
    }

    @PostConstruct
    void initialize() {
        System.out.println("NotificationService: inicializado");
    }

    void notifyUser() {
        smsGateway.send("Tu reserva está confirmada");
    }

    @PreDestroy
    void close() {
        System.out.println("NotificationService: destruido");
    }
}
```

Al crear el contexto, Spring registra y crea los singleton no perezosos. Al cerrarlo, Spring destruye los beans:

```java
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main {
    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            context.getBean(NotificationService.class).notifyUser();
        } // try-with-resources cierra el contexto y dispara la destrucción
    }
}
```

El orden relevante de salida será:

```text
SmsGateway: constructor
SmsGateway: inicializado
NotificationService: constructor
NotificationService: inicializado
SMS enviado: Tu reserva está confirmada
NotificationService: destruido
SmsGateway: destruido
```

El bean dependiente se destruye antes que su dependencia. En una aplicación Spring Boot, el contexto normalmente se cierra cuando la aplicación se detiene. Los beans `prototype` no reciben automáticamente callbacks de destrucción de Spring.
