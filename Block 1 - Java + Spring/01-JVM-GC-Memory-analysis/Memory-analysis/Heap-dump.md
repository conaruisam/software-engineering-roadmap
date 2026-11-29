# Ejercicio: generar y analizar un heap dump

En este ejercicio generé un **heap dump** de una JVM en ejecución y lo abrí con la extensión **HeapLens HPROF Viewer** de VS Code para inspeccionar su contenido.

## Generar el heap dump

Desde esta carpeta ejecuté `jcmd`, sustituyendo `7656` por el PID del proceso Java que se quiere analizar:

```shell
jcmd 7232 GC.heap_dump C:\Users\super\heapdump.hprof
```

El comando creó el archivo `heapdump.hprof` en la carpeta actual. `jcmd` confirmó que el volcado se había generado correctamente.

![Generación del heap dump con jcmd](./assets/generating_heapdump.png)

## Inspeccionar el volcado

Abrí `heapdump.hprof` con HeapLens y ejecuté el análisis para consultar el resumen del heap y las advertencias del analizador.

| Métrica del análisis | Valor observado |
| ---------------------- | --------------: |
| Heap alcanzable        |        11,19 MB |
| Heap total             |        13,74 MB |
| Objetos                |         211.207 |
| Clases                 |           6.627 |
| Arrays                 |          70.407 |
| GC Roots               |           3.154 |

El informe también señaló como elementos con mayor retención `java.lang.Object[]` (33,9 %), `byte[]` (27,2 %) y `java.util.ArrayList` (25,7 %).

![Resumen del análisis en HeapLens](./assets/Checking_Heapdump.png)

## Qué aporta el ejercicio

Un heap dump permite observar los objetos presentes en la memoria y analizar qué referencias los mantienen alcanzables. Las advertencias del visor sirven como pistas para investigar, pero **no demuestran por sí solas que exista una fuga de memoria**: hay que interpretarlas según la aplicación y su carga de trabajo.
