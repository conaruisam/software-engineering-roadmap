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

## Cardinalidad y selectividad

- **Cardinalidad:** indica cuántas filas produce un resultado o cuántos valores distintos contiene una columna. Por ejemplo, una tabla con 1000 filas tiene una cardinalidad de 1000 filas; una columna con 10 valores distintos tiene una cardinalidad distinta de 10.
- **Selectividad:** indica qué proporción de filas cumple un filtro. Se expresa como fracción o porcentaje. Por ejemplo, si 700 de 1000 filas cumplen `pais = 'ES'`, la selectividad es 0,70 (70 %).

La cardinalidad también puede referirse a la cantidad de filas estimada u obtenida en cada operación del plan. La selectividad mide el efecto de un filtro: una cardinalidad inicial de 1000 filas y una selectividad de 0,70 producen aproximadamente 700 filas.

En general, una baja selectividad significa que el filtro devuelve pocas filas y puede favorecer un índice. Una alta selectividad significa que devuelve muchas filas y puede favorecer un recorrido completo. El optimizador utiliza ambas ideas junto con estadísticas, índices y tamaño de los datos, por lo que no existe una regla fija basada únicamente en el porcentaje.
