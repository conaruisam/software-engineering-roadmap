# Garbage Collector (GC)

## 1. What is it?

El Garbage Collector recupera memoria eliminando objetos que ya no son alcanzables desde las raíces activas de la JVM.

## 2. Internal Architecture

> Importante: No todos los recolectores funcionan exactamente con el mismo algoritmo.

| Recolector            | Implementación                | Idea central                                                         | Enfoque principal                                                                                          |
| --------------------- | ------------------------------ | -------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------- |
| **Serial GC**   | JVM HotSpot (OpenJDK / Oracle) | Utiliza un solo hilo para la recolección.                           | Simplicidad y heaps pequeños.                                                                             |
| **Parallel GC** | JVM HotSpot (OpenJDK / Oracle) | Utiliza varios hilos durante la recolección.                        | Maximizar el throughput.                                                                                   |
| **G1 GC**       | JVM HotSpot (OpenJDK / Oracle) | Divide el heap en regiones y prioriza las que contienen más basura. | Equilibrio entre throughput y pausas predecibles. Es el predeterminado en muchas configuraciones actuales. |
| **ZGC**         | JVM HotSpot (OpenJDK / Oracle) | Realiza la mayor parte del trabajo de forma concurrente.             | Latencia muy baja en heaps grandes.                                                                        |

## 3. How does it work?

| Concepto             | Descripción                                                                               |
| -------------------- | ------------------------------------------------------------------------------------------ |
| **GC Roots**   | Objetos desde los cuales se determina qué objetos siguen siendo alcanzables.              |
| **Mark**       | Identifica y marca los objetos alcanzables.                                                |
| **Sweep**      | Recupera la memoria ocupada por los objetos no alcanzables.                                |
| **Compaction** | Reorganiza la memoria para eliminar fragmentación. No todos los recolectores la utilizan. |

## 4. Practical examples

<details>
<summary>Ver diagrama de memoria del heap y alcanzabilidad</summary>

![Esquema de memoria del heap y objetos alcanzables](./assets/JVM%20Heap%20Memory.png)

</details>

## 5. Configuration

## 6. Common problems

## 7. Troubleshooting

| Herramienta                    | Utilidad                                                 |
| ------------------------------ | -------------------------------------------------------- |
| **Grafana**              | Visualizar métricas de memoria y GC.                    |
| **JConsole**             | Inspeccionar la JVM y el uso de memoria.                 |
| **VisualVM**             | Monitorizar y analizar aplicaciones Java.                |
| **jcmd**                 | Ejecutar diagnósticos sobre la JVM.                     |
| **Eclipse MAT**          | Analizar heap dumps e identificar referencias retenidas. |
| **Java Flight Recorder** | Registrar y analizar el comportamiento y el rendimiento. |

## 8. Performance considerations

| Recolector            | Enfoque principal                                                                                          |
| --------------------- | ---------------------------------------------------------------------------------------------------------- |
| **Serial GC**   | Simplicidad y heaps pequeños.                                                                             |
| **Parallel GC** | Maximizar el throughput.                                                                                   |
| **G1 GC**       | Equilibrio entre throughput y pausas predecibles. Es el predeterminado en muchas configuraciones actuales. |
| **ZGC**         | Latencia muy baja en heaps grandes.                                                                        |

## 9. Interview questions

## 10. References
