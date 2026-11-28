# Programación orientada a aspectos (AOP)

**AOP** (*Aspect-Oriented Programming*, o programación orientada a aspectos) es un enfoque para separar comportamientos que afectan a varios componentes —por ejemplo, transacciones, seguridad o logging— de la lógica principal de cada clase.

Así se evita repetir ese comportamiento transversal dentro de cada método de negocio.

## Conceptos principales

- **Aspecto:** agrupa el comportamiento transversal.
- **Join point:** punto de ejecución donde podría aplicarse el comportamiento; en Spring AOP suele ser la ejecución de un método.
- **Pointcut:** regla que selecciona los métodos a los que se aplicará el aspecto.
- **Advice:** acción que se ejecuta en esos puntos, por ejemplo, antes, después o alrededor de una llamada.

## AOP en Spring

Spring AOP aplica habitualmente los aspectos mediante **proxies**. El proxy intercepta una llamada que cumple el pointcut, ejecuta el advice y después delega la llamada al objeto original. Por ejemplo, `@Transactional` aplica lógica transaccional alrededor de un método sin que este tenga que abrir o confirmar la transacción directamente.

Para que el advice se ejecute, la llamada debe pasar por el proxy. Por eso, una autoinvocación —un método del bean que llama directamente a otro método del mismo bean— no activa por sí sola el comportamiento del proxy.

En [el ciclo de vida de un bean](./bean-lifecycle.md#ejemplo-de-transactional) se muestra un ejemplo de `@Transactional` y el flujo de la llamada a través del proxy.

## Ejemplo: medir la duración de los servicios

Imagina que queremos medir cuánto tarda cada método de la capa de servicios sin añadir cronómetros y logs a cada método. Un aspecto con advice `@Around` puede hacerlo de forma transversal:

```java
package com.hotel.service;

import org.springframework.stereotype.Service;

@Service
public class ReservationService {
    public String confirm(long reservationId) {
        // Aquí iría la lógica para confirmar la reserva.
        return "Reserva " + reservationId + " confirmada";
    }
}
```

```java
package com.hotel.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceTimingAspect {
    private static final Logger log = LoggerFactory.getLogger(ServiceTimingAspect.class);

    @Around("execution(* com.hotel.service..*.*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long elapsedMillis = (System.nanoTime() - start) / 1_000_000;
            log.info("{} tardó {} ms", joinPoint.getSignature().toShortString(), elapsedMillis);
        }
    }
}
```

Cuando un componente invoca `ReservationService.confirm(42L)` a través del bean gestionado por Spring, el proxy ejecuta este flujo:

1. El advice empieza a medir el tiempo.
2. `joinPoint.proceed()` invoca el método original.
3. El bloque `finally` registra la duración, tanto si el método termina correctamente como si lanza una excepción.
4. El resultado o la excepción original se devuelve al llamador.

El pointcut `execution(* com.hotel.service..*.*(..))` selecciona métodos de clases dentro de `com.hotel.service` y sus subpaquetes. Para usar este ejemplo en Spring Boot, añade la dependencia `spring-boot-starter-aop`; el aspecto debe estar dentro de un paquete detectado por el escaneo de componentes. En Spring sin la configuración automática de Boot, habilita los proxies de AOP con `@EnableAspectJAutoProxy`.
