# Shallow Heap vs. Retained Heap

## Conceptos

| Concepto | Definición |
| --- | --- |
| **Shallow heap** | Memoria ocupada por el objeto en sí. No incluye la memoria ocupada por los objetos a los que hace referencia. |
| **Retained heap** | Memoria que se liberaría si el objeto dejara de ser alcanzable. Incluye los objetos que solo se mantienen vivos a través de él y que no tienen otras referencias activas. |

**Ejemplo:** una lista puede ocupar poco shallow heap y tener un retained heap grande si mantiene muchos elementos. Los elementos con otras referencias activas no se liberarían al eliminar la lista.

## Ejemplo del tamaño de SH y RH

![shvshp](assets/HeapMemory.png)

## Dominator Tree

El **Dominator Tree** representa los objetos del heap y las relaciones de dominancia entre ellos.

Un objeto domina a otro si todas las rutas desde las GC Roots hasta ese segundo objeto pasan por el primero.

En el ejemplo anterior, si A deja de ser alcanzable, los objetos dominados por A pueden dejar de ser alcanzables y ser liberados. Las referencias compartidas con otros objetos no dominados por A pueden seguir impidiendo su liberación.

## Path to GC Roots

**Path to GC Roots** es el análisis que permite encontrar una ruta entre un objeto retenido y las raíces desde las cuales se mantiene alcanzable.

Las GC Roots pueden incluir, entre otras:

- Referencias de variables locales en stacks de hilos activos.
- Referencias de clases y campos estáticos.
- Referencias JNI.
- Referencias internas de la JVM.
## ¿Qué es un Memory Leak?

Es un error de software en el cual reservamos memoria de objetos, cuando realmente ya no la necesitamos.

## ¿Qué es un Memory Leak?

Un **memory leak** es un crecimiento acumulativo de memoria no deseado causado por objetos que siguen siendo alcanzables desde una GC Root aunque ya no sean necesarios para la aplicación.

El GC solo puede liberar objetos que no son alcanzables; por eso, un objeto mantenido por una colección, caché o referencia estática puede seguir ocupando memoria aunque ya no se use.

No todo aumento de memoria es un memory leak: el uso del heap puede crecer debido a una carga mayor, a una tasa de asignaciones más alta o a un límite de heap insuficiente. Para confirmar una fuga hay que observar si el heap mantiene un crecimiento progresivo después de varias ejecuciones de GC bajo cargas comparables.

| Indicio | Interpretación |
| --- | --- |
| Crecimiento continuo del heap después del GC | Puede indicar una fuga de memoria. |
| Frecuencia o duración elevada del GC | Puede indicar presión de memoria o cambios muy frecuentes en el heap. |
| OutOfMemoryError | Puede aparecer como consecuencia de una fuga, pero también por una asignación inesperadamente grande, una carga excesiva o un heap insuficiente. |
| Objetos acumulados con un retained heap elevado | Pueden revelar dónde se está reteniendo memoria innecesariamente. |

Ejemplos habituales:

- Colecciones que almacenan objetos sin eliminarlos.
- Cachés sin políticas de expiración o límites de tamaño.
- Listeners o callbacks que no eliminan sus registros.
- Referencias estáticas a objetos con vida limitada.
- Sesiones o recursos que no se cierran o eliminan correctamente.

## ¿Cómo identificar un Memory Leak?

El análisis suele seguir este flujo:

| Paso | Acciones |
| --- | --- |
| **1. Detectar el problema** | Observar métricas de heap, frecuencia de GC, pausas, latencia y errores OutOfMemoryError. |
| **2. Observar la evolución** | Comprobar el heap después de cada GC bajo cargas comparables. |
| **3. Obtener heap dumps** | Capturar varios estados de memoria para comparar su evolución. |
| **4. Analizar el Dominator Tree** | Identificar los objetos que mantienen más memoria retenida. |
| **5. Seguir Path to GC Roots** | Averiguar por qué los objetos siguen siendo alcanzables. |
| **6. Encontrar la causa y corregirla** | Revisar colecciones, cachés, listeners, referencias estáticas, sesiones y ciclos de vida. |

En este ejemplo se puede revisar el Dominator Tree del heap dump generado.

![Heapdump](assets/heapdump_dominatortree.png)

## Cómo interpretarlo

Un memory leak en Java puede producirse cuando existen objetos innecesarios pero todavía alcanzables desde una GC Root, normalmente a través de referencias mantenidas por la aplicación.

Los objetos que pierden todas sus referencias deberían poder ser considerados basura y liberarse en una recolección posterior. Que el heap esté lleno no implica por sí mismo que exista un memory leak.

![Memory leak](assets/Memory_leak.png)

## Referencias

- [Eclipse MAT: Shallow Heap vs. Retained Heap](https://dzone.com/articles/eclipse-mat-shallow-heap-retained-heap)
