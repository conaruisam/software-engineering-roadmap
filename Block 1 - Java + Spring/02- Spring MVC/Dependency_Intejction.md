# Inversión de Control (IoC) y Inyección de Dependencias (DI)

**Inversión de Control (IoC)** es un principio que hace que la creación y coordinación de los objetos deje de estar bajo el control directo de la aplicación y pase a un contenedor o framework. En Spring, el contenedor IoC administra los objetos que necesita la aplicación.

**Inyección de Dependencias (DI)** es una forma de aplicar IoC: las dependencias que necesita una clase se proporcionan desde fuera, en lugar de que la clase las cree internamente con `new`. Por ejemplo, un servicio puede recibir su repositorio a través del constructor.

Esta separación facilita el desacoplamiento, la reutilización y las pruebas, porque las dependencias pueden sustituirse o configurarse sin modificar la clase que las utiliza.




## Contenedor IoC: `BeanFactory` y `ApplicationContext`

**`BeanFactory`** es la infraestructura básica de Spring para almacenar definiciones de beans, crearlos y resolver sus dependencias. **`ApplicationContext`** es la interfaz de contenedor que se utiliza habitualmente: amplía `BeanFactory` con funciones como eventos, acceso a recursos y mensajes internacionalizados. Por eso, en una aplicación normal se trabaja con el contexto de la aplicación y no directamente con `BeanFactory`.

Al arrancar, el `ApplicationContext` carga la configuración y prepara los beans. Por defecto, crea durante el inicio los beans singleton que no sean *lazy*; los beans con inicialización perezosa se crean cuando se necesitan. `BeanFactory` puede proporcionar creación bajo demanda, aunque el comportamiento exacto depende de cómo se configure y use el contenedor.

## ¿Quién escanea y registra los beans?

La configuración de Spring activa el escaneo de componentes. Se puede habilitar con `@ComponentScan`; en Spring Boot, normalmente lo activa `@SpringBootApplication`. El escáner busca clases dentro de los paquetes configurados y registra las que llevan estereotipos como `@Component`, `@Service`, `@Repository` o `@Controller`. También se pueden registrar beans explícitamente mediante métodos anotados con `@Bean` dentro de una clase `@Configuration`.

El registro guarda una **definición** (metadatos sobre cómo crear el bean); no significa necesariamente que ya exista una instancia. En Spring Boot, el paquete de la clase con `@SpringBootApplication` y sus subpaquetes suelen ser la base del escaneo. Si una clase queda fuera de esos paquetes, habrá que configurar el escaneo o registrarla de otra manera.

## ¿Quién crea los objetos y asigna las dependencias?

El contenedor crea los beans y, al construir cada uno, resuelve sus dependencias. Para la inyección por constructor, busca un bean compatible con el tipo de cada parámetro y se lo pasa al constructor. Si hay más de un candidato compatible, se puede indicar cuál usar con `@Primary` o `@Qualifier`; si no encuentra ninguno, la aplicación normalmente no podrá iniciar.

```java
@Service
class PedidoService {
	private final PedidoRepository repository;

	PedidoService(PedidoRepository repository) {
		this.repository = repository;
	}
}
```

Para que este ejemplo funcione, `PedidoRepository` también debe estar disponible como bean, por ejemplo, mediante un estereotipo reconocido, una configuración `@Bean` o la configuración de Spring Data. Spring construye `PedidoService` y le entrega esa dependencia; la clase no necesita crearla con `new`.

## ¿Cómo se obtiene un bean?

Lo habitual es solicitarlo **indirectamente**: declarar la dependencia en el constructor de otro bean y dejar que Spring la inyecte. Así el contenedor resuelve el grafo de objetos al crear los componentes. También se puede llamar a `applicationContext.getBean(...)`, pero esto acopla el código al contenedor y suele reservarse para casos de infraestructura, no para la lógica habitual de negocio.

Por defecto, el alcance es `singleton`: hay una instancia por definición de bean dentro de cada contenedor, no necesariamente una única instancia para toda la JVM. Otros alcances, como `prototype`, se pueden configurar cuando el caso lo requiere.