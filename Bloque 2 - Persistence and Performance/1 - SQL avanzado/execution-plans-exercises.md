# Caso práctico 1: consulta lenta

## Contexto

La tabla `TRANSFERS` contiene 10 millones de registros:

```sql
CREATE TABLE TRANSFERS (
    ID            NUMBER PRIMARY KEY,
    CUSTOMER_ID   NUMBER,
    AMOUNT        NUMBER,
    STATUS        VARCHAR2(20),
    CREATED_AT    DATE
);
```

Se ejecuta esta consulta:

```sql
SELECT ID, AMOUNT, CREATED_AT
FROM TRANSFERS
WHERE CUSTOMER_ID = 12345;
```

| Dato | Resultado |
|---|---|
| Tiempo de ejecución | 8 segundos |
| Registros devueltos | 120 |
| Plan de ejecución | `FULL TABLE SCAN` |
| CPU | Normal |
| Bloqueos relevantes | Ninguno |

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
SELECT *
FROM TRANSFERS
WHERE STATUS = 'COMPLETED';

La tabla contiene 10 millones de registros:

| Estado | Registros |
|---|---:|
| `COMPLETED` | 8.500.000 |
| `PENDING` | 1.000.000 |
| `REJECTED` | 400.000 |
| `CANCELLED` | 100.000 |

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

| Opción | Índice |
|---|---|
| A | `(STATUS)` |
| B | `(CUSTOMER_ID)` |
| C | `(CUSTOMER_ID, STATUS)` |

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



## Caso práctico 4.

Dado este índice:

```sql
CREATE INDEX IDX_TRANSFERS
    ON TRANSFERS (CUSTOMER_ID, STATUS, CREATED_AT);
```

Tenemos cuatro consultas:
```sql
Consulta 1
WHERE CUSTOMER_ID = 12345
```

Consulta 2
```sql
WHERE STATUS = 'CANCELLED'
```
Consulta 3
```sql
WHERE CUSTOMER_ID = 12345
AND STATUS = 'CANCELLED'
```
Consulta 4
```sql
WHERE CUSTOMER_ID = 12345
AND STATUS = 'CANCELLED'
AND CREATED_AT >= DATE '2026-01-01'
```
Ejercicio: Leftmost Prefix Rule
Selecciona qué ocurriría en cada consulta.
Consulta 1

Condiciones de la consulta 1

- Sí, puede aprovechar el índice --- Respuesta
- No, no puede aprovecharlo
- Depende del plan y las condiciones

Consulta 2

Condiciones de la consulta 2

Sí, puede aprovechar el índice
No, no puede aprovecharlo --- Respuesta
Depende del plan y las condiciones

Consulta 3

Condiciones de la consulta 3

Sí, puede aprovechar el índice --- Respuesta
No, no puede aprovecharlo
Depende del plan y las condiciones

Consulta 4

Condiciones de la consulta 4

Sí, puede aprovechar el índice --- Respuesta
No, no puede aprovecharlo
Depende del plan y las condiciones


Explica el razonamiento

Es el ejemplo perfecto para enseñar que el orden del índice importa.

    ON TRANSFERS (CUSTOMER_ID, STATUS, CREATED_AT);
