# JVM (Java Virtual Machine)

Responsabilidades principales.

- Gestionar hilos.
- Cargar clases.
- Gestionar memoria.
- Ejecutar bytecode mediante interprente y compilación JIT (Just in time)
- Ejecutar GC (Garbage collector)

## Areas de memoria.

- Heap. Memoria compartida entre hilos, almacena objetos y arrays.
- Java stack. Una por hilo, contiene frames de ejecución.
- PC Register. Registra la posición de ejecución de cada hilo
- Metaspace. Almacena metadatos de clases. Catálogo estructural y de código bytecode de las clases cargadas, NO unicamente el bytecode.
- Native method stack. Soporta la ejecución de métodos nativos. (Funciones escritas en otros lenguajes, normalmente C, C++, lenguajes de más bajo nivel...)

# Orden de ejecución.

1. **El planificador de hilos (*Thread Scheduler* / SO):** asigna tiempo de CPU al hilo ( *thread* ) que va a llevar a cabo la ejecución y activa su contexto (incluyendo su pila y su registro de programa). Ten en cuenta que este planificador actúa de forma continua, no solo al principio.
1. **El *ClassLoader* y el subsistema de carga/enlace:** cuando el código necesita una clase aún no cargada, el *ClassLoader* la localiza y carga, se verifica el *bytecode* y se resuelven/enlazan sus estructuras para que sus metadatos queden listos en  *Metaspace* .
1. **El *PC Register* de cada hilo:** lleva la cuenta de **qué instrucción exacta toca ejecutar a continuación** dentro de ese hilo (apuntando a la instrucción de *bytecode* actual o a la siguiente instrucción nativa si corre un método `native`).
1. **El *Execution Engine* (Intérprete + Compiladores JIT):** toma la instrucción indicada por el *PC Register* y la ejecuta. Al principio el **intérprete** ejecuta el *bytecode* y recoge métricas/perfiles; cuando un método o bucle se vuelve "caliente", los compiladores **JIT (C1 / C2)** generan código máquina nativo y lo guardan en la **Code Cache** para acelerar futuras ejecuciones.

<details>
<summary>Ver diagrama de memoria de la JVM y el Garbage Collector</summary>

![Esquema de memoria de la JVM y el Garbage Collector](./JVM_MEMORY_GC.png)

</details>
