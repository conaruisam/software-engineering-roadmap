Práctica 1.1 — Heap Dump Analysis

Objetivo: investigar la memoria de una JVM y justificar qué objetos mantienen viva la memoria.

## 1. Histogram

Las cinco clases con más instancias observadas son:

| Clase | Instancias |
|---|---:|
| byte[] | 34,616 |
| java.lang.String | 33,428 |
| java.util.HashMap$Node | 14,354 |
| java.lang.Object[] | 12,134 |
| java.util.concurrent.ConcurrentHashMap$Node | Pendiente de indicar |

## 2. Dominator Tree

Ordenados por Retained Heap:

| Objeto o grupo | Shallow Heap | Retained Heap | Porcentaje |
|---|---:|---:|---:|
| jdk.internal.loader.ClassLoaders$AppClassLoader (Instance) | 96 B | 2.85 MB | 25.5 % |
| java.util.ArrayList (Instance) | 24 B | 2.47 MB | 22.0 % |
| java.lang.Object[] (Array) | 11 KB | 2.47 MB | 22.0 % |
| javafx.scene.Scene (Instance) | 408 B | 2.02 MB | 18.0 % |
| com.sun.prism.d3d.D3DContext (Instance) | 160 B | 1.51 MB | 13.5 % |

El AppClassLoader es el mayor dominador: retiene aproximadamente 2.85 MB de los objetos cargados por la aplicación. Los objetos JavaFX de escena y contexto gráfico también conservan una cantidad considerable de memoria.

## 3. Ruta hacia GC Roots

Se ha seleccionado una cadena de referencias que comienza en `javafx.css.Rule`:

| Paso | Objeto | Tipo | Shallow Heap | Retained Heap |
|---:|---|---|---:|---:|
| 1 | javafx.css.Rule | Instance | 40 B | 3 KB |
| 2 | java.util.ArrayList | Instance | 24 B | 2 KB |
| 3 | java.lang.Object[] | Array | 32 B | 2 KB |
| 4 | javafx.css.Declaration | Instance | 32 B | 1 KB |
| 5 | com.sun.javafx.css.ParsedValueImpl | Instance | 32 B | 1 KB |
| 6 | com.sun.javafx.css.ParsedValueImpl[] | Array | 24 B | 1 KB |
| 7 | com.sun.javafx.css.ParsedValueImpl | Instance | 32 B | 568 B |
| 8 | com.sun.javafx.css.ParsedValueImpl[][] | Array | 24 B | 536 B |

La cadena muestra que los objetos CSS están vinculados a colecciones y estructuras JavaFX. Por tanto, aunque su peso individual sea pequeño, permanecen vivos mientras exista una referencia alcanzable desde una raíz de GC.

## 4. Diagnóstico

Es necesario completar el número de instancias de `ConcurrentHashMap$Node` y identificar claramente en cada paso la raíz de GC y los campos que enlazan los objetos. La ruta obtenida no permite afirmar por sí sola que exista una fuga de memoria: 
el objeto puede mantenerse vivo porque JavaFX lo utiliza activamente.