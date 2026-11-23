# Garbage Collector (GC)

## 1. What is it?

El Garbage Collector recupera memoria eliminando objetos que ya no son alcanzables desde las raíces activas de la JVM.

La idea fundamental es que la mayoría de los objetos Java tienen una vida muy corta.

## 2. Internal Architecture

> Importante: No todos los recolectores funcionan exactamente con el mismo algoritmo.

### Heap

| Área | Descripción |
| --- | --- |
| **Young Generation** | Espacio donde se crean los objetos. |
| **Eden** | Primer lugar donde los objetos pasan al crearse. |
| **Survivor S0 / S1** | Espacios alternativos utilizados por los objetos que sobreviven a una recolección joven. |
| **Old Generation** | Espacio al que pueden promocionarse los objetos que sobreviven a suficientes recolecciones de la generación joven. |

G1 utiliza regiones que desempeñan roles Young y Old. ZGC también tiene un modelo generacional en sus versiones generacionales, pero su organización interna es diferente.

ZGC se centra en regiones gestionadas con marcado y reubicación concurrentes.

### Recolectores

| Recolector | Implementación | Idea central | Enfoque principal |
| --- | --- | --- | --- |
| **Serial GC** | JVM HotSpot (OpenJDK / Oracle) | Utiliza un solo hilo para la recolección. | Simplicidad y heaps pequeños. |
| **Parallel GC** | JVM HotSpot (OpenJDK / Oracle) | Utiliza varios hilos durante la recolección. | Maximizar el throughput. |
| **G1 GC** | JVM HotSpot (OpenJDK / Oracle) | Divide el heap en regiones y prioriza las que contienen más basura. | Equilibrio entre throughput y pausas predecibles. Es el predeterminado en muchas configuraciones actuales. |
| **ZGC** | JVM HotSpot (OpenJDK / Oracle) | Realiza la mayor parte del trabajo de forma concurrente. | Latencia muy baja en heaps grandes. |

## 3. How does it work?

### Ciclo de vida de un objeto

1. **Creación del objeto:** se asigna memoria, normalmente en Eden.
2. **Eden necesita espacio:** el GC ejecuta una recolección de objetos jóvenes.
3. **Identificación de objetos vivos:** analiza qué objetos siguen siendo alcanzables desde las raíces de GC.
4. **Supervivencia:** los objetos vivos se copian a una región Survivor o se promocionan a Old Generation, según el recolector y sus criterios.
5. **Repetición:** en posteriores recolecciones pueden seguir sobreviviendo, cambiar de región o promocionarse.

### Operaciones principales

| Concepto | Descripción |
| --- | --- |
| **GC Roots** | Objetos desde los cuales se determina qué objetos siguen siendo alcanzables. |
| **Mark** | Identifica y marca los objetos alcanzables. |
| **Sweep** | Recupera la memoria ocupada por los objetos no alcanzables. |
| **Compaction** | Reorganiza la memoria para eliminar fragmentación. No todos los recolectores la utilizan. |

### Tipos de recolección

| Concepto | Significado habitual |
| --- | --- |
| **Minor GC** | Recolección de la generación joven. |
| **Major GC** | Suele referirse a recolección de Old Generation, pero su uso varía. |
| **Full GC** | Recolección de mayor alcance del heap, habitualmente incluyendo ambas generaciones y pudiendo implicar otras operaciones. |

No todos los recolectores utilizan estos términos de la misma manera.

![Esquema de memoria del heap y objetos alcanzables](<./assets/HOW%20GC%20Works.png>)

## 4. Practical examples

| Recolector | Características |
| --- | --- |
| **G1 GC (Garbage First)** | Divide el heap en regiones, identifica regiones Young y Old, realiza evacuaciones de objetos vivos, utiliza marcado concurrente para identificar objetos vivos en el heap y tiene fases STW y fases concurrentes. |
| **ZGC** | Diseñado para conseguir pausas muy reducidas, incluso con heaps grandes, realiza la mayor parte del trabajo de manera concurrente, utiliza técnicas de marcado y reubicación concurrentes, emplea load barriers y mecanismos de referencias coloreadas y reduce considerablemente el tiempo de las pausas STW. ZGC es generacional desde JDK 21. |

<details>
<summary>Ver diagrama de memoria del heap y alcanzabilidad</summary>

![Esquema de memoria del heap y objetos alcanzables](<./assets/JVM%20Heap%20Memory.png>)

</details>

## 5. Configuration

## 6. Common problems

## 7. Troubleshooting

| Herramienta | Utilidad |
| --- | --- |
| **Grafana** | Visualizar métricas de memoria y GC. |
| **JConsole** | Inspeccionar la JVM y el uso de memoria. |
| **VisualVM** | Monitorizar y analizar aplicaciones Java. |
| **jcmd** | Ejecutar diagnósticos sobre la JVM. |
| **Eclipse MAT** | Analizar heap dumps e identificar referencias retenidas. |
| **Java Flight Recorder** | Registrar y analizar el comportamiento y el rendimiento. |

## 8. Performance considerations

### STW (Stop-the-World)

Durante determinadas fases del GC, los hilos tienen que detenerse para permitir que trabaje de forma segura. Esto no significa que todos los tipos de GC lo hagan de la misma manera, pero si ocurre puede experimentar la aplicación un aumento de latencia en sus peticiones.

| Recolector | Enfoque principal |
| --- | --- |
| **Serial GC** | Simplicidad y heaps pequeños. |
| **Parallel GC** | Maximizar el throughput. |
| **G1 GC** | Equilibrio entre throughput y pausas predecibles. Es el predeterminado en muchas configuraciones actuales. |
| **ZGC** | Latencia muy baja en heaps grandes. |

## 9. Interview questions

## 10. References

- [Garbage Collector - Adictos al Trabajo](https://adictosaltrabajo.com/2015/06/02/garbage-collector/)
- ChatGPT, Gemini.