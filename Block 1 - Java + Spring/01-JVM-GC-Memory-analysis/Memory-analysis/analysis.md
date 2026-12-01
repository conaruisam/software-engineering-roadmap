
| Herramienta                          | Qué investiga                                       | Cuándo la utilizarías                 |
| ------------------------------------ | ---------------------------------------------------- | --------------------------------------- |
| **CPU Profiler**               | Métodos que consumen CPU                            | CPU elevada                             |
| **JFR (Java Flight Recorder)** | CPU, allocations, GC, threads, locks, I/O            | Diagnóstico global de rendimiento      |
| **JMC (Java Mission Control)** | Analiza grabaciones JFR                              | Investigar eventos y hotspots           |
| **Heap Dump**                  | Objetos retenidos, memoria, referencias              | Sospecha de memory leak                 |
| **Thread Dump**                | Estado y stack de los threads                        | Bloqueos, deadlocks, threads bloqueados |
| **GC Logs**                    | Frecuencia, duración, tipos y comportamiento del GC | Problemas de GC y memoria               |
| **VisualVM**                   | Monitorización y profiling                          | Diagnóstico visual general             |
| `jcmd`                             | Comandos de diagnóstico sobre la JVM                | Inspección desde consola               |


Dependiendo de la situación que tenga nuestro aplicació analizar unas cosas u otras.

El CPU Profiler
