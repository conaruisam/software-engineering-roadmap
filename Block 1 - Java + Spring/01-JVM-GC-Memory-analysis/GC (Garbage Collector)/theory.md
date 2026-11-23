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

La idea fundamental es que la mayoría de los objetos Java tienen una vida muy corta.

El Garbage Collector, tiene así varios bloques en memoria:

**Young Generation.**

- Es el espacio donde se crean los objetos en memoria.

  - Eden. En concreto es donde pasan por primera vez.
  - Survivors. S0 y S1, espacios aalternativos que sobreviven a la recolección.
- Old Generation

  - Si una variable sobrevive lo suficiente a la recolección, según el GC que esté actuando, la meterá en la Old generation, es decir, que será más accesible

![Esquema de memoria del heap y objetos alcanzables](<./assets/HOW%20GC%20Works_2.png>)

## Ciclo de vida de un objeto

1. Creación del objeto

   Se asigna memoria, normalmente en Eden.
2. Eden necesita espacio

   El GC ejecuta una recolección de objetos jóvenes.
3. Identificación de objetos vivos

   Analiza qué objetos siguen siendo alcanzables desde las raíces de GC.
4. Supervivencia

   Los objetos vivos se copian a una región Survivor o se promocionan a Old Generation, según el recolector y sus criterios.
5. Repetición

   En posteriores recolecciones pueden seguir sobreviviendo, cambiar de región o promocionarse.

## Minor GC, Major GC y Full GC.

Aquí hay una distinción que debes conocer para entrevistas.
Término	Significado habitual
Minor GC	Recolección de la generación joven.
Major GC	Suele referirse a recolección de Old Generation, pero su uso varía.
Full GC	Recolección de mayor alcance del heap, habitualmente incluyendo ambas generaciones y pudiendo implicar otras operaciones.

No todos los recolectores utilizan estos términos de la misma manera

| Concepto             | Descripción                                                                               |
| -------------------- | ------------------------------------------------------------------------------------------ |
| **GC Roots**   | Objetos desde los cuales se determina qué objetos siguen siendo alcanzables.              |
| **Mark**       | Identifica y marca los objetos alcanzables.                                                |
| **Sweep**      | Recupera la memoria ocupada por los objetos no alcanzables.                                |
| **Compaction** | Reorganiza la memoria para eliminar fragmentación. No todos los recolectores la utilizan. |
## 4. Ejemplos de GC

# G1 GC (Garbage First)
Divide el heap en regiones y prioriza aquellas con mayor cantidad de memoria recuperable.

Características:
- Divide el heap en regiones.
- Identifica regiones Young y Old.
- Realiza evacuaciones de objetos vivos.
- Utiliza marcado concurrente para identificar objetos vivos en el heap.
- Tiene fases STW y fases concurrentes.

# ZGC 
Diseñado para conseguir pausas muy reducidas, incluso con heaps grandes, realizando la mayor parte del trabajo de manera concurrente

Características:
- Utiliza técnicas de marcado y reubicación concurrentes.
- Emplea load barriers y mecanismos de referencias coloreadas.
- Reduce considerablemente el tiempo de las pausas STW.
- Existe ZGC generacional desde JDK 21.

## 5. Practical examples

<details>
<summary>Ver diagrama de memoria del heap y alcanzabilidad</summary>

![Esquema de memoria del heap y objetos alcanzables](<./assets/JVM%20Heap%20Memory.png>)

</details>

## 7. Configuration

## 8. Common problems

## 9. Troubleshooting



| Herramienta                    | Utilidad                                                 |
| ------------------------------ | -------------------------------------------------------- |
| **Grafana**              | Visualizar métricas de memoria y GC.                    |
| **JConsole**             | Inspeccionar la JVM y el uso de memoria.                 |
| **VisualVM**             | Monitorizar y analizar aplicaciones Java.                |
| **jcmd**                 | Ejecutar diagnósticos sobre la JVM.                     |
| **Eclipse MAT**          | Analizar heap dumps e identificar referencias retenidas. |
| **Java Flight Recorder** | Registrar y analizar el comportamiento y el rendimiento. |

## 10. Performance considerations

| Recolector            | Enfoque principal                                                                                          |
| --------------------- | ---------------------------------------------------------------------------------------------------------- |
| **Serial GC**   | Simplicidad y heaps pequeños.                                                                             |
| **Parallel GC** | Maximizar el throughput.                                                                                   |
| **G1 GC**       | Equilibrio entre throughput y pausas predecibles. Es el predeterminado en muchas configuraciones actuales. |
| **ZGC**         | Latencia muy baja en heaps grandes.                                                                        |

## STW (Stop-the-World) VS Concurrente

Durante determinadas fases del GC, los hilos tienen que detenerse para permitir que trabaje de forma segura. Esto no significa que todos los tipos de GC lo hagan de la misma manera, pero si ocurre puede experimentar la aplicación un aumento de latencia en sus peticiones.

Puede sino trabajar de manera concurrente y estar constantemente 

## 11. Interview questions

## 12. References

https://adictosaltrabajo.com/2015/06/02/garbage-collector/
