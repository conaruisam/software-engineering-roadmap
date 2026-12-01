| Componente | Métrica           | Qué te indica                            |
| ---------- | ------------------ | ----------------------------------------- |
| CPU        | CPU usage          | Si existe presión de procesamiento       |
| JVM        | Heap usage         | Uso de memoria heap                       |
| JVM        | GC activity        | Frecuencia, duración y presión del GC   |
| Tomcat     | Threads busy       | Threads ocupados procesando peticiones    |
| Tomcat     | Threads max        | Capacidad máxima configurada             |
| HikariCP   | Active connections | Conexiones actualmente ocupadas           |
| HikariCP   | Idle connections   | Conexiones disponibles en el pool         |
| HikariCP   | Pending threads    | Threads esperando conseguir una conexión |
| HTTP       | Latency            | Tiempo que tardan las peticiones          |
| HTTP       | Error rate         | Proporción de peticiones fallidas        |

# CASO 1 - Revisión PRO - Pool conexiones BD lleno.

![Metricas ejemplo](assets/metricas.png)

**¿Qué sospechas inicialmente viendo estos datos?**

Que el pool está lleno, eso no significa que haya que subir las conexiones activas, probablemente la querie/queries que se está utilizando está tardando demasiado.

**¿Qué relación existe entre los threads de Tomcat y las conexiones de HikariCP?**
Los threads de TOMCAT acabarán yendo a las conexiones de HikariCP, por tanto  hay algunos que están en Stand By esperando a que se libere una conexion del HikariCP.
En este caso hay 45.

**¿Qué investigarías a continuación?**
Lo que investigaría es si se puede optimizar la querie que se está utilizando

**¿Aumentarías el pool de conexiones de 20 a 50? ¿Por qué?**

De primeras no, habría que analizar bien que está ocurriendo con un execution plan de SQL, ejemplo

**¿Cómo localizarías la causa real del problema?**
Pues habiendo revisado todas estas metricas tienes un poco la causa del problema, está constantement el pool ocupado y hay conexiones pendientes, blanco y en botella

# CASO 2 - Revisión PRO altos hilos de tomcat.

![Segundo error PRO.](assets/METRICAS_2.png)

**¿Cuál es tu primera hipótesis?**

Me mosquea el 88% de CPU, mi primera hipótesis es relacionada con el último cambio que se ha hecho en la última versión que se ha subido del servicio.

El cual parece que ha aumentado el uso de la CPU.

**¿Qué descartas inicialmente y qué no puedes descartar todavía?**

Puedo descartar el POOL de BD, ya que se ve que no tiene problemas, no está encolado ni lleno. Tampoco de los threads que utiliza TOMCAT, hay margen aún.

**¿Cómo investigarías el consumo elevado de CPU en una JVM?**

Realiza varios informes CPU-profilers para ver qué puede estar ocurriendo, miraría el grafana para ver que endpoint o cuales consumen en CPU.

**¿Qué herramientas utilizarías?**

Analizaría estos informes con visual studio code, con intellij, ya que ya tienen integrados para poder revisarlos.

**¿Cómo intentarías identificar si el problema está en código Java, GC, threads o alguna dependencia?**

Revisaría los informes, el consumo de CPU, si hay memory leak, los threads que están utilizando son o no suficientes..., etc

**¿Qué harías con la nueva versión?**

Compararla con la anterior, ver si se han añadido dependencias nuevas, hay bucles que se están realizando innecesarios o qué ha podido causar este problema.

# CASO 3 - Revisión caso PRO - Alto uso del heap, GC frecuencia elevada..

![1795959179883](assets/METRICAS_3.png)

**¿Qué hipótesis plantearías inicialmente?**

Hay alguna colección que se está rellenando constantemente y luego no se está usando o algo así...

**¿Qué significa que el Heap baje del 85% al 45% después de GC?**

Justo eso, que el GC elimina algo en memoria cada vez que actúa que no se está usando, pero a la vez se está llenando.

**¿Sospecharías de un memory leak? ¿Por qué?**

Sip, sospecharía de un memory leak, porque el GC elimina de manera periódica un valor parecido a lo anterior.

También puede ser que realiza demasiadas alocamientos a objetos temporales la aplicación.

**¿Qué métricas revisarías ahora?**

Esta vez sí que sería necesario realizar varios heap-dump, revisar que ocupa tanto o que se va llenando y se va borrando. También un CPU-Profiler, para ver en qué está gastando,

aunque viendo las métricas, lo más probable es que sea realocando la basura.

**¿Cómo utilizarías los GC logs en esta investigación?**

Revisar que información es la que esttá borrando constantemente.

**¿Qué información buscarías en un JFR?**

En qué gasta la CPU, allocation profiling: qué clases generan más objetos, allocation rate: qué patrones de creación de objetos se producen.

**¿Qué solución plantearías si descubrieses que la aplicación genera enormes cantidades de objetos temporales?**

Revisar si realmente tiene sentido generar esos objetos temporales, y si es así porque no ese está utilizando.

# CASO 4 - Revisión caso PRO - Alto consumo CPU.

![1795962733781](assets/METRICAS_4.png)**ipótesis:** ¿Qué sospechas inicialmente y qué descartas provisionalmente?

Lo primero de todo, alarma el gasto de CPU, y el tamaño del heap.

Lo segundo, el POOL de conexiones lo veo estable, y los hilos de TOMCAT también, a priori.

El tiempo de respuesta quizás es algo a tener en cuenta, no es muy bajo.

**Herramientas:** ¿Qué herramientas utilizarías y en qué orden?

CPU - Profilers + JFR, para revisar en qué está gastando la memoria.

Creo que por el heap elevado también revisaría logs de GC  y heapdumps

GC Logs por supuesto.

**Investigación:** ¿Qué información concreta buscarías para encontrar el origen?

Con JMC (Java Mission Control), revisaría el methodProfiler a ver si somos capaz de encontrar si hay algun o algunos métodos que están consumiendo gran parte de la CPU, también revisar los GC allocators.

VisualVM, me gusta un poco más para analizar los datos, ver qué está ocupando tanto en el heap y a qué colleciones hacen referencia.

**Resolución:** ¿Cómo decidirías qué cambiar y cómo verificarías que la solución funciona?

Depende de lo que ocurra, aquí viendo los datos no está del todo claro, pueden ser varias cosas.

Si hay que atajar un método que está yendo demasiado lento o que está haciendo cosas innecesarias, o que se están rellenando listas de manera innecesaria.


# CASO 6 - Revisión caso PRO - Alto consumo CPU.



![1796164519575](assets/metricas_5.png)


**¿Qué hipótesis planteas inicialmente?**

Que el TOMCAT tenga 190 peticiones esperando, huele bastante mal.

La CPU no parece tener problemas, 28%.

Tiempo de respuesta 12 segundos..., hay 12 peticiones en el POOL de BD activas, lo cual no parece extraño, a priori.

**¿Qué investigarías primero y por qué?**

Creo que la cosa llama directamente a revisar los hilos de ejecución, no es normal tener 190 peticiones a la espera, revisaría si ocurre algún deadlock,

que es la sensación que me da. Un deadlock es que un hilo está a la espera de otro y no avanza ninguno, básicamente.

**¿Qué herramientas utilizarías?**

Thread-dumps, con VisualVM mismo. O directamente con jcmd generar los informes.

**¿Qué buscarías concretamente en los Thread Dumps?**

Buscaría en qué estado se encuentran.

**¿Cómo distinguirías un deadlock de otros bloqueos?**

El propio thread dump te lo indica, si está bloqueado esperando la tarea de otro hilo, con BLOCKED.

**¿Cómo solucionarías el problema y validarías la solución?**

Revisaría si se ha subido algo a producción relacionado con compartir variables entre hilos, a ver si realmente están sincronizadas o no y si se puede cumplir la condición de manera más rapida.
