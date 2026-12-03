# Cómo funciona el motor relacional y un execution plan

El motor relacional transforma una sentencia SQL en operaciones que leen y procesan datos. La consulta indica **qué** resultado se necesita; el optimizador decide **cómo** obtenerlo.

## Etapas

![1796307563730](assets/analisis_motor.png)

1. **SQL Statement:** la aplicación envía una consulta al motor.
2. **Parsing y validación:** el motor comprueba la sintaxis, verifica que tablas y columnas existan, valida tipos y permisos, y construye una representación interna de la consulta. Si hay errores, la ejecución se detiene aquí.
3. **Optimizer:** genera y compara estrategias posibles usando índices, restricciones y estadísticas (por ejemplo, número estimado de filas y distribución de valores). Puede elegir el orden de los `JOIN`, el método para combinarlos y si conviene un índice o un recorrido completo.

   Entre esas estadísticas, los **histogramas** resumen cómo se distribuyen los valores de una columna. Permiten estimar cuántas filas coincidirán con un filtro o una condición de rango, y así calcular la selectividad y el coste esperado de distintas alternativas. Por ejemplo, si un valor aparece con mucha más frecuencia que los demás, el histograma puede ayudar al optimizador a estimar esa diferencia y a elegir entre usar un índice o recorrer la tabla. Estas estimaciones dependen de que las estadísticas estén actualizadas y pueden ser menos precisas cuando hay correlación entre columnas.

   Por ejemplo, Oracle admite varios tipos de histogramas:

   - **Frequency Histogram:** registra la frecuencia de los valores individuales cuando la distribución lo permite.
   - **Top-Frequency Histogram:** representa los valores más frecuentes y agrupa el resto.
   - **Hybrid Histogram:** combina información de frecuencia y distribución para estimaciones más precisas.
    
4. **Execution Plan:** es la estrategia seleccionada, representada normalmente como un árbol o una secuencia de operadores. Puede incluir búsquedas o recorridos de tablas e índices, filtros, joins, ordenamientos y agrupaciones. El plan estimado muestra lo que el motor prevé; un plan real, cuando está disponible, incluye métricas de la ejecución.
5. **Execution:** el ejecutor realiza los operadores del plan, lee páginas o bloques mediante las estructuras de almacenamiento, aplica filtros y joins, y entrega las filas resultantes a la aplicación.

Para profundizar en cómo interpretar los operadores y sus métricas, consulta la [guía del plan de ejecución](./execution-plan-theory.md).

