# Herramientas de análisis de una aplicación Java

La herramienta adecuada depende del síntoma que se esté observando. Antes de elegir una, conviene establecer una hipótesis y medir el estado de la aplicación durante la incidencia.

| Herramienta                          | Qué investiga                                   | Cuándo utilizarla                                         |
| ------------------------------------ | ------------------------------------------------ | ---------------------------------------------------------- |
| **CPU Profiler**               | Métodos y stacks que consumen tiempo de CPU     | Uso de CPU elevado o latencia de procesamiento             |
| **JFR (Java Flight Recorder)** | CPU, asignaciones, GC, threads, locks e I/O      | Diagnóstico global y correlación temporal                |
| **JMC (Java Mission Control)** | Visualización y análisis de grabaciones JFR    | Investigar eventos, hotspots y relaciones temporales       |
| **Heap Dump**                  | Objetos vivos, referencias y memoria retenida    | Sospecha de fuga de memoria o crecimiento anormal del heap |
| **Thread Dump**                | Estado y stack traces de los threads             | Deadlocks, bloqueos o saturación de hilos                 |
| **GC Logs**                    | Frecuencia, duración y tipo de actividad del GC | Problemas de GC y presión de memoria                      |
| **VisualVM**                   | Monitorización local y profiling                | Exploración visual general en entornos locales            |
| `jcmd`                             | Diagnósticos de la JVM desde consola            | Inspección rápida de un proceso Java                     |

## Selección según el síntoma

### CPU elevada

1. Compara el consumo de CPU con una línea base.
2. Revisa si el problema procede de código Java, GC, I/O o dependencias nativas.
3. Utiliza un **CPU Profiler** o **JFR** para identificar los métodos más activos.
4. Correlaciona los resultados con endpoints lentos y la carga recibida.

### Memoria elevada

1. Revisa el uso del heap y los registros del GC.
2. Utiliza **GC Logs** y **JFR** para estudiar la frecuencia de las recolecciones y la tasa de asignación.
3. Si el heap crece entre ciclos de GC o aparece una posible fuga, toma varios **Heap Dumps** a lo largo del tiempo.
4. Compara los dumps para confirmar qué objetos aumentan y qué referencias los mantienen vivos.

### Threads bloqueados

1. Obtén uno o varios **Thread Dumps** en momentos representativos.
2. Busca threads en estado `BLOCKED` o `WAITING`.
3. Identifica su stack trace y las dependencias que están esperando.
4. Comprueba si existe un deadlock, es decir, varios threads que esperan recursos retenidos entre sí.

### GC excesivo

1. Revisa en los **GC Logs** la frecuencia y duración de las pausas.
2. Usa **JFR** para analizar la tasa de asignación y las pausas.
3. Comprueba si hay una fuga real o si la aplicación genera demasiados objetos temporales.
4. Solo después de identificar la causa debes ajustar el tamaño del heap o los parámetros del GC.

## Flujo general de diagnóstico

1. **Medir:** recopila métricas antes de cambiar el sistema.
2. **Aislar:** determina si el síntoma se origina en CPU, memoria, threads, I/O o una dependencia.
3. **Capturar:** recoge el artefacto adecuado, como JFR, GC logs o heap/thread dumps.
4. **Analizar:** relaciona los resultados con una carga conocida y con cambios recientes.
5. **Hipótesis:** propone una causa basada en evidencia, no solo en correlaciones.
6. **Validar:** aplica un cambio pequeño y compara una nueva medida con la línea base.

## Ejemplos prácticos

### Profiling de CPU con JMC

He utilizado JMC para analizar una grabación JFR obtenida con un microservicio propio y he añadido un comportamiento anómalo a un endpoint. Fue relativamente fácil identificar el método implicado mediante el análisis de profiling.

![1796161493609](assets/Anomalia_MethodProfiling.png)

### Análisis de una colección retenida

Con VisualVM, he analizado una colección llena. Al tomar un heap dump, se pudo identificar que un objeto retenía una cantidad considerable de memoria. La clave fue localizar las referencias que mantenían vivos esos objetos.

![Heapdump](assets/heap-dump.png)
