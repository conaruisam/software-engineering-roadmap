# Dada la siguiente tabla, voy a dar varios casos prácticos y resolverlos.

```sql
CREATE TABLE TRANSFERS (
    ID            NUMBER PRIMARY KEY,
    CUSTOMER_ID   NUMBER,
    AMOUNT        NUMBER,
    STATUS        VARCHAR2(20),
    CREATED_AT    DATE
);
```

# Caso práctico 1: consulta lenta

## Contexto

La tabla `TRANSFERS` contiene 10 millones de registros:

Se ejecuta esta consulta:

```sql
SELECT ID, AMOUNT, CREATED_AT
FROM TRANSFERS
WHERE CUSTOMER_ID = 12345;
```

| Dato                 | Resultado           |
| -------------------- | ------------------- |
| Tiempo de ejecución | 8 segundos          |
| Registros devueltos  | 120                 |
| Plan de ejecución   | `FULL TABLE SCAN` |
| CPU                  | Normal              |
| Bloqueos relevantes  | Ninguno             |

## Reto

¿Cómo investigarías esta consulta? No respondas directamente «añadiría un índice».

- ¿Qué comprobarías primero?
- ¿Qué buscarías en el plan de ejecución?
- ¿Qué hipótesis plantearías?
- ¿Qué solución valorarías y cómo comprobarías que mejora el rendimiento?

## Proceso de diagnóstico

1. Revisaría el plan de ejecución para entender por qué el optimizador realiza un `FULL TABLE SCAN`.
2. Comprobaría las estadísticas de la tabla y de `CUSTOMER_ID`, incluida su cardinalidad, selectividad y distribución.
3. Como solo se devuelven 120 registros, valoraría si un índice B-tree sobre `CUSTOMER_ID` sería adecuado.
4. Compararía el plan antes y después del cambio, junto con las filas estimadas y reales, las lecturas lógicas y físicas, y el tiempo de ejecución.
5. Evaluaría el impacto del índice en las escrituras y su coste de mantenimiento antes de llevarlo a producción.

> En un `FULL TABLE SCAN`, el motor revisa las filas de la tabla para encontrar las coincidencias; en este caso, hasta 10 millones.

## Resolución y decisión final

Como la consulta devuelve solo 120 filas de una tabla de 10 millones, crearía un índice B-tree sobre `CUSTOMER_ID`. Antes de llevarlo a producción, comprobaría que las estadísticas están actualizadas y compararía el plan real, las lecturas y el tiempo de ejecución con y sin el índice.

**Decisión final:** sí, crearía el índice. Confirmaría con las mediciones que mejora la consulta y que el beneficio compensa el coste adicional en las escrituras.

# Caso práctico 2: índice sobre una columna con pocos valores

## Contexto

```sql
SELECT *
FROM TRANSFERS
WHERE STATUS = 'COMPLETED';
```

La tabla contiene 10 millones de registros:

| Estado        | Registros |
| ------------- | --------: |
| `COMPLETED` | 8.500.000 |
| `PENDING`   | 1.000.000 |
| `REJECTED`  |   400.000 |
| `CANCELLED` |   100.000 |

El optimizador realiza un `FULL TABLE SCAN`.

## Reto

¿Crearías un índice B-tree sobre `STATUS`? Defiende tu decisión.

## Análisis

La diferencia de frecuencia entre `COMPLETED` y `CANCELLED` es considerable, así que el índice no beneficiaría por igual a todas las consultas:

- Para `COMPLETED`, que representa la mayoría de las filas, un `FULL TABLE SCAN` probablemente sea más eficiente.
- Para `CANCELLED`, que representa una proporción pequeña, un índice podría ser útil.

La decisión dependería de la selectividad y de las consultas habituales. También valoraría la mejora en lectura frente al coste del índice en las inserciones y su mantenimiento.

## Resolución y decisión final

Un índice sobre `STATUS` podría ser útil para consultas selectivas, como las que buscan `CANCELLED`, pero probablemente no para recuperar la mayoría de las filas con estado `COMPLETED`. Compararía los planes y tiempos de las consultas más habituales, y tendría en cuenta el coste del índice en las inserciones.

**Decisión:** no crearía el índice automáticamente solo porque la consulta haga un `FULL TABLE SCAN`. Lo añadiría si las pruebas demuestran una mejora para la carga de trabajo real y justifican su coste de mantenimiento.

# Caso práctico 3: índice compuesto

## Consulta

```sql
SELECT *
FROM TRANSFERS
WHERE STATUS = 'CANCELLED'
  AND CUSTOMER_ID = 12345;
```

## Datos

- La tabla tiene 10 millones de registros.
- `STATUS` tiene 4 valores distintos; `CANCELLED` representa el 1 %.
- `CUSTOMER_ID` tiene 500.000 clientes distintos.
- El cliente `12345` tiene 120 transferencias, de las cuales solo 2 están canceladas.

## Alternativas

| Opción | Índice                   |
| ------- | ------------------------- |
| A       | `(STATUS)`              |
| B       | `(CUSTOMER_ID)`         |
| C       | `(CUSTOMER_ID, STATUS)` |

## Reto

¿Qué alternativa estudiarías primero y por qué?

Ten en cuenta:

- La selectividad de cada columna.
- El número de entradas que recorrería el motor.
- El orden de las columnas en un índice compuesto.

## Resolución y decisión final

Estudiaría primero la opción **B: `(CUSTOMER_ID)`**. `CUSTOMER_ID` es la columna más selectiva: en vez de recorrer los 10 millones de registros, el índice permitiría localizar las 120 transferencias del cliente y comprobar cuáles están canceladas.

`STATUS` tiene pocos valores distintos y, por sí sola, `CANCELLED` coincide con 100.000 registros. Por eso no empezaría creando un índice solo sobre esa columna.

Como siguiente paso, compararía la opción B con el índice compuesto **`(CUSTOMER_ID, STATUS)`**: este podría reducir la búsqueda directamente a las dos filas coincidentes. La elección final dependería de las mediciones, de las consultas habituales y del coste de mantenimiento.

## Caso práctico 4: regla del prefijo izquierdo

Considera el siguiente índice compuesto:

```sql
CREATE INDEX IDX_TRANSFERS
    ON TRANSFERS (CUSTOMER_ID, STATUS, CREATED_AT);
```

Evalúa si cada consulta puede aprovecharlo según la **regla del prefijo izquierdo**:

### Consultas

1. ```sql
   WHERE CUSTOMER_ID = 12345
   ```
2. ```sql
   WHERE STATUS = 'CANCELLED'
   ```
3. ```sql
   WHERE CUSTOMER_ID = 12345
     AND STATUS = 'CANCELLED'
   ```
4. ```sql
   WHERE CUSTOMER_ID = 12345
     AND STATUS = 'CANCELLED'
     AND CREATED_AT >= DATE '2026-01-01'
   ```

### Respuestas

| Consulta | ¿Puede aprovechar el índice? | Motivo                                              |
| -------- | ------------------------------ | --------------------------------------------------- |
| 1        | Sí                            | Filtra por la primera columna del índice.          |
| 2        | No                             | No filtra por la primera columna (`CUSTOMER_ID`). |
| 3        | Sí                            | Filtra por las dos primeras columnas, en orden.     |
| 4        | Sí                            | Filtra por las tres columnas, en orden.             |

### Razonamiento

El índice está ordenado por `CUSTOMER_ID`, luego por `STATUS` y finalmente por `CREATED_AT`. Por eso, las consultas pueden aprovecharlo cuando sus condiciones empiezan por la primera columna y siguen, si hace falta, con las siguientes.

La consulta 2 filtra solo por `STATUS`, así que no cumple el prefijo izquierdo del índice.

> Que una consulta pueda aprovechar un índice no significa que el optimizador siempre lo elija; la decisión depende del plan y del coste estimado.

# Caso práctico 5: distribución de datos y estadísticas

## Contexto

La tabla `TRANSFERS` contiene 10 millones de registros, distribuidos de la siguiente manera:

| `CUSTOMER_ID` | Registros |
| --------------- | --------: |
| `12345`       |   500.000 |
| `23456`       |       100 |
| `34567`       |        20 |
| Otros clientes  | 9.499.880 |

Se ejecutan estas consultas:

```sql
SELECT *
FROM TRANSFERS
WHERE CUSTOMER_ID = 12345;
```

```sql
SELECT *
FROM TRANSFERS
WHERE CUSTOMER_ID = 23456;
```

## Preguntas

- ¿Utilizarías un índice en ambas consultas? ¿Por qué?
- ¿Por qué son importantes las estadísticas del optimizador?
- ¿Qué papel pueden desempeñar los histogramas?

No, en la primera query utilizaría el TABLE ACCESS FULL, y en la segunda el INDEX RANGE SCAN.
Básicamente porque el rendimiento que va a perder realizando la querie la primera consulta no tiene sentido al tener una selectividad tan alta, mientras que en la segunda pasa justo lo contrario, la selectividad es baja en comparación ahí sí que interesa que vaya por índice.

Justo por eso es tan importante el optimizer para poder elegir correctamente entre INDEX RANGE SCAN o TABLE ACCESS FULL, ¿cómo sabe el optimizer? Aquí los histogramas ayudan al optimizador a conocer la distribución de los valores y estimar mejor cuántas filas devolverá cada consulta.



