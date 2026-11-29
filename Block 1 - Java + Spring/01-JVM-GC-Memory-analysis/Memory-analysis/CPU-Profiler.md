# CPU Profiler

## ¿Qué es un CPU profiler?

Un **CPU profiler** registra el trabajo ejecutado por una aplicación y muestra dónde consume tiempo de CPU. Su objetivo principal es detectar los métodos calientes (hot methods), es decir, aquellos que se ejecutan con frecuencia o mantienen la CPU ocupada durante mucho tiempo.

No debe confundirse con una herramienta de memoria: un profiler de CPU no identifica fugas de memoria por sí solo. Lo utilizamos para encontrar cuellos de botella en la ejecución de código.

## ¿Qué información aporta?

- Métodos que consumen más tiempo de CPU.
- Profundidad y frecuencia de las llamadas.
- Relaciones padre-hijo entre métodos.
- Hilos que están ejecutando más trabajo.
- Diferencias entre muestreo y instrumentación.
- Conexión entre consumo de CPU, latencia y carga del sistema.

## Muestreo frente a instrumentación

| Técnica | Funcionamiento | Ventajas | Inconvenientes |
|---|---|---|---|
| Muestreo | Toma stacks de forma periódica | Bajo impacto y adecuada para producción | Puede omitir métodos muy breves |
| Instrumentación | Añade mediciones a la ejecución | Más precisa para métodos instrumentados | Puede modificar el rendimiento y la carga |

En Java es habitual comenzar con perfiles de muestreo y aumentar el nivel de detalle solo cuando sea necesario.

## Interpretación del resultado

Una gráfica de una CPU profiler muestra normalmente los stacks de llamadas:

- **Self time:** tiempo gastado directamente dentro del método.
- **Total time:** tiempo del método y de las llamadas que realiza.
- **Hot method:** método con alto tiempo propio o muchos hits de muestreo.
- **Call tree:** muestra cómo las llamadas llegan a un método.
- **Flame graph:** resume visualmente muchos stacks y facilita localizar patrones.

No conviene optimizar únicamente por el método situado más arriba en una gráfica. Hay que comprobar si representa trabajo útil, si se puede optimizar, si se repite innecesariamente y si pertenece al cuello de botella real.

## Uso típico

1. Reproduce el escenario con carga representativa.
2. Mide la utilización de CPU y establece una línea base.
3. Crea un perfil durante unos segundos o minutos según la carga.
4. Identifica hot methods y hilos relevantes.
5. Comprueba el origen de las llamadas.
6. Optimiza una parte concreta del código.
7. Repite la prueba y compara los resultados.

## Ejemplo de decisiones

- Si JSON ocupa mucho CPU, revisa serialización, deserialización y transformaciones.
- Si crypto o hashing dominan, valida si el algoritmo o su frecuencia son adecuados.
- Si aparecen muchos waits o bloques, la CPU puede no ser el verdadero problema: revisa I/O, locks y pools.
- Si GC consume mucho tiempo, analiza asignaciones y revisa configuración de memoria además del profiler de CPU.

## Profiler de CPU con JDK

El JDK incluye herramientas útiles para obtener perfiles sin depender necesariamente de productos externos:

- `jcmd`: solicita acciones y datos al proceso Java.
- `jhsdb`: inspección avanzada del proceso y la JVM.
- `jstack`: permite obtener stacks de los hilos.
- **Java Flight Recorder (JFR):** registra eventos de la JVM y de la aplicación con bajo impacto.
- **jfr:** procesa, convierte y analiza grabaciones JFR.

## ### **Java Flight Recorder (JFR)**

**Java Flight Recorder (JFR)** es un mecanismo de perfiles y diagnóstico integrado en Java. Graba eventos continuos o dirigidos de bajo impacto producidos por la JVM y por la aplicación.

### Para qué sirve

- Perfilar el consumo de CPU.
- Analizar latencia y tiempos de ejecución.
- Estudiar asignaciones de memoria y actividad de GC.
- Identificar bloqueos, contenciones y esperas en hilos.
- Analizar excepciones, sockets, archivos y acceso a bases de datos.
- Obtener información útil durante pruebas o en producción.

### Cómo funciona

JFR escribe eventos en una grabación binaria (`.jfr`). Cada evento incluye datos como hora, hilo, duración y stack trace cuando corresponde. Los perfiles pueden ejecutarse con una configuración de grabación y un nivel de detalle determinados.

JFR suele tener menos impacto que soluciones externas porque forma parte de la JVM. Sin embargo, el impacto depende de la configuración: registrar muchos stacks o eventos adicionales puede aumentar la sobrecarga.

### Ejemplo básico

Iniciar una grabación para un proceso existente:

```bash
jcmd <PID> JFR.start name=cpu-profile duration=60s filename=cpu-profile.jfr settings=profile
```

Ejecutar un método y detener una grabación existente:

```bash
jcmd <PID> JFR.stop name=cpu-profile
```

Volver a mostrar grabaciones activas:

```bash
jcmd <PID> JFR.check
```

Ejecutar JFR al iniciar la aplicación:

```bash
java -XX:StartFlightRecording=duration=60s,filename=cpu-profile.jfr,settings=profile -jar app.jar
```

### Abrir la grabación

El archivo puede abrirse desde herramientas compatibles con JFR, como JDK Mission Control. También puede consultar un resumen desde consola:

```bash
jfr summary cpu-profile.jfr
jfr print cpu-profile.jfr
```

Para mostrar una categoría concreta:

```bash
jfr print --events jdk.ExecutionSample cpu-profile.jfr
jfr print --events jdk.ThreadPark,jdk.JavaMonitorEnter cpu-profile.jfr
```

### Eventos interesantes

- `jdk.ExecutionSample`: una muestra del stack ejecutado en CPU.
- `jdk.NativeMethodSample`: muestra la ejecución en métodos nativos.
- `jdk.ObjectAllocationInNewTLAB`: información de asignaciones.
- `jdk.GarbageCollection`: actividad de GC.
- `jdk.JavaMonitorEnter`: espera por locks de monitor Java.
- `jdk.ThreadPark`: estados de espera de hilos.
- `jdk.SocketRead`, `jdk.SocketWrite`: operaciones de red.

### Perfil de CPU con JFR

JFR permite localizar dónde consume CPU el programa usando muestras de ejecución. En JDK Mission Control, un flame graph o un call tree permite distinguir:

- Métodos ejecutados directamente por la JVM.
- Métodos propios de la aplicación.
- Métodos de bibliotecas o frameworks.
- Hilos con mayor uso de CPU.

Para obtener mejores resultados:

- Usa `settings=profile` en lugar de una configuración mínima.
- Graba solo el tiempo necesario para representar la carga.
- Incluye una carga realista y evita introducir esperas artificiales.
- Filtra por intervalo de tiempo y por hilo.
- Compara antes y después de una optimización.

### Buenas prácticas

- Comienza con un perfil corto y baja carga.
- Recolecta suficiente evidencia antes de cambiar el código.
- Combina JFR con métricas de CPU, GC, latencia y throughput.
- No uses JFR como sustituto de las pruebas de carga.
- Evita grabaciones excesivamente largas si necesitas transferir o procesar mucho volumen.
- Protege las grabaciones: pueden incluir información sensible procedente de stacks o rutas de aplicación.

## Diferencias entre CPU profiler y heap dump

| Aspecto | CPU profiler | Heap dump |
|---|---|---|
| Pregunta principal | ¿Dónde se ejecuta el código y cuánto tiempo consume? | ¿Qué objetos están retenidos en memoria? |
| Momento | Periodo continuo o muestreo | Instantánea |
| Detección | Métodos calientes y latencia por CPU | Objetos vivos, dominators y referencias |
| Impacto | Bajo o moderado según configuración | Pausas y archivos grandes posibles |

## Advertencias

- Un stack frecuente no implica necesariamente que exista un bug.
- La optimización prematura puede reducir la legibilidad sin mejorar el throughput.
- Las cargas síncronas y asíncronas requieren perfiles distintos.
- JFR permite correlación temporal con GC y eventos de I/O.
- Optimizar CPU no soluciona cuellos de botella causados por bases de datos, red o bloqueo.

## Resumen

Un CPU profiler ayuda a localizar qué código consume tiempo de CPU y por qué puede ser lento. JFR integra eventos de muestreo de CPU, memoria, GC, locks y I/O en una sola grabación. Para diagnosticar correctamente hay que reproducir la carga, medir, perfilar y validar el cambio con una comparación posterior.

