# Proxies en Spring

Los proxies son objetos intermedios que Spring crea alrededor de ciertos beans para añadir comportamiento antes o después de ejecutar sus métodos.

Spring los usa principalmente para implementar características declarativas como:

- `@Transactional`: gestión de transacciones.
- `@Cacheable`: almacenamiento en caché.
- `@Async`: ejecución asíncrona.
- Seguridad y aspectos AOP.

## Tipos de proxy

- **JDK Dynamic Proxy**: se usa cuando el bean implementa interfaces. Spring genera una implementación dinámica de esas interfaces.
- **CGLIB Proxy**: se usa para clases sin una interfaz o cuando se configura `proxyTargetClass = true`. Spring crea una subclase del bean.

Por defecto, Spring Boot suele usar CGLIB para clases concretas y proxies basados en interfaces en algunos escenarios.

## Ejemplo con `@Transactional`

```java
@Service
public class TransferService {

    private final AccountRepository accountRepository;

    public TransferService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        Account from = accountRepository.findById(fromId)
            .orElseThrow(() -> new IllegalArgumentException("Cuenta origen no encontrada"));

        Account to = accountRepository.findById(toId)
            .orElseThrow(() -> new IllegalArgumentException("Cuenta destino no encontrada"));

        from.withdraw(amount);
        to.deposit(amount);

        accountRepository.save(from);
        accountRepository.save(to);
    }
}
```

Cuando se llama al método desde otro bean, Spring intercepta la llamada mediante el proxy:

1. Abre una transacción.
2. Ejecuta el método.
3. Hace `commit` si finaliza correctamente.
4. Hace `rollback` si se produce una excepción marcada como apropiada para revertir.

![Flujo de una llamada transaccional a través del proxy de Spring](./assets/TRANSACTIONAL.png)

El proxy inicia la transacción antes de ejecutar el método y, según el resultado y las reglas de rollback, la confirma o la revierte.

Por defecto, `@Transactional` hace rollback para excepciones no comprobadas (`RuntimeException` y `Error`). Para las excepciones comprobadas se puede configurarlo así:

```java
@Transactional(rollbackFor = Exception.class)
```

## Limitación de autocall

Las anotaciones transaccionales no se aplican cuando un método de un bean llama directamente a otro método del mismo bean, porque no pasa por el proxy:

```java
@Service
public class OrderService {

    public void process() {
        save(); // Llamada interna: el proxy no intercepta save()
    }

    @Transactional
    public void save() {
        // ...
    }
}
```

Para solucionarlo, puedes separar los métodos en beans diferentes o inyectar el bean en sí mismo con cuidado. También puedes usar aspectos o `AopContext`, aunque no suele ser la opción preferida.

## Propagación de transacciones

La propagación indica cómo se comporta una operación transaccional cuando se ejecuta dentro de otra transacción. Se configura con `propagation`:

```java
@Transactional(propagation = Propagation.REQUIRES_NEW)
```

### Propagaciones principales

- **`REQUIRED`**: predeterminada. Usa la transacción existente; si no existe, crea una nueva.
- **`REQUIRES_NEW`**: suspende la transacción actual y crea una transacción independiente.
- **`SUPPORTS`**: usa una transacción existente si hay una; si no, ejecuta sin transacción.
- **`NOT_SUPPORTED`**: suspende la transacción actual y ejecuta sin transacción.
- **`MANDATORY`**: exige una transacción existente y lanza una excepción si no la hay.
- **`NEVER`**: exige que no exista una transacción y lanza una excepción si existe.
- **`NESTED`**: crea un punto de guardado dentro de la transacción existente. Si hay soporte JDBC y JTA adecuado, puede revertir solo el trabajo interno.

## Ejemplo de propagaciones

```java
@Service
public class RegistrationService {

    private final AuditService auditService;

    public RegistrationService(AuditService auditService) {
        this.auditService = auditService;
    }

    @Transactional
    public void registerUser(User user) {
        // Operación principal

        auditService.logAudit(user); // Por defecto usa REQUIRED

        // Si logAudit falla con RuntimeException, el rollback
        // también puede afectar a la transacción principal.
    }
}

@Service
class AuditService {

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAudit(User user) {
        // Esta operación se ejecuta en una transacción independiente.
    }
}
```

Con `REQUIRES_NEW`, el registro de auditoría puede confirmarse aunque después falle la operación principal. Sin embargo, debe tenerse cuidado con posibles resultados inconsistentes, ya que las transacciones no pueden deshacerse de forma coordinada si son independientes.

## Visibilidad y aislamiento

Además de la propagación, una transacción puede configurar su aislamiento:

```java
@Transactional(isolation = Isolation.READ_COMMITTED)
```

Los niveles comunes son:

- `READ_UNCOMMITTED`
- `READ_COMMITTED`
- `READ_REPEATABLE_READ`
- `SERIALIZABLE`

El aislamiento disponible también depende de la base de datos. En aplicaciones normales, `READ_COMMITTED` suele ser el valor predeterminado.

## Resumen

- El proxy intercepta llamadas y añade comportamiento técnico.
- `@Transactional` controla el inicio, confirmación y reversión de una transacción.
- Solo las llamadas externas al bean pasan normalmente por el proxy.
- `REQUIRED` es el comportamiento predeterminado y suele ser suficiente.
- `REQUIRES_NEW` crea una transacción independiente.
- `NESTED` permite guardar parcialmente el trabajo dentro de una transacción existente.
