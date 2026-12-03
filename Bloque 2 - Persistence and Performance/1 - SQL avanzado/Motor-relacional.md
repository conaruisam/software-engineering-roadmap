# Cómo funciona el motor relacional y un execution plan

El motor relacional transforma una sentencia SQL en operaciones que leen y procesan datos. La consulta indica **qué** resultado se necesita; el optimizador decide **cómo** obtenerlo.

## Etapas

![1796307563730](assets/analisis_motor.png)

1. **SQL Statement:** la aplicación envía una consulta al motor.
2. **Parsing y validación:** el motor comprueba la sintaxis, verifica que tablas y columnas existan, valida tipos y permisos, y construye una representación interna de la consulta. Si hay errores, la ejecución se detiene aquí.
3. **Optimizer:** genera y compara estrategias posibles usando índices, restricciones y estadísticas (por ejemplo, número estimado de filas y distribución de valores). Puede elegir el orden de los `JOIN`, el método para combinarlos y si conviene un índice o un recorrido completo.
4. **Execution Plan:** es la estrategia seleccionada, representada normalmente como un árbol o una secuencia de operadores. Puede incluir búsquedas o recorridos de tablas e índices, filtros, joins, ordenamientos y agrupaciones. El plan estimado muestra lo que el motor prevé; un plan real, cuando está disponible, incluye métricas de la ejecución.
5. **Execution:** el ejecutor realiza los operadores del plan, lee páginas o bloques mediante las estructuras de almacenamiento, aplica filtros y joins, y entrega las filas resultantes a la aplicación.

## Qué observar en un plan

- **Acceso a datos:** un recorrido completo puede ser adecuado si se necesitan muchas filas; un índice puede ayudar cuando se buscan pocas filas, aunque depende del costo estimado y del motor.
- **Joins y orden de operaciones:** revisa cómo se combinan las tablas y qué algoritmos se usan.
- **Filas estimadas frente a reales:** diferencias grandes pueden indicar estadísticas desactualizadas o estimaciones imprecisas.
- **Costo y lecturas:** son estimaciones o métricas cuya interpretación depende del motor; no equivalen necesariamente al tiempo real.

El optimizador busca un plan eficiente, pero el resultado puede variar según los datos, las estadísticas, los índices, la configuración y la carga del sistema. Los formatos de los planes también cambian entre motores de bases de datos.

## Diferencia entre `full table scan` e `index scan`

![1796307826888](assets/fulltablescanvs-indexscan.png)

- **Full table scan (recorrido completo de la tabla):** el motor lee todas las filas de la tabla o todas las páginas que contienen sus datos. Puede ser eficiente cuando se necesita una gran proporción de las filas o cuando la tabla es pequeña, ya que evita recorridos adicionales al índice y a la tabla.
- **Index scan (recorrido de índice):** el motor utiliza un índice para localizar las filas que pueden cumplir el filtro. Puede reducir las filas leídas y es útil para consultas selectivas, aunque a veces debe volver a la tabla para obtener el resto de columnas. Algunos índices contienen todas las columnas necesarias y permiten evitar esa búsqueda adicional.

Ninguno de los dos métodos es siempre mejor. El optimizador compara el costo estimado y elige el plan según la selectividad del filtro, el índice disponible, las columnas solicitadas, las estadísticas y el tamaño de los datos.

Lo que hay que preguntarse es, el plan de ejecución es el eficiente, si por ejemplo deseo ver el 70% de datos de una tabla.
