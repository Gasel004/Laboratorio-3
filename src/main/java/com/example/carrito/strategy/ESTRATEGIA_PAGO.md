# Patrón Strategy — Estrategias de Pago

## ¿Qué es esto y por qué existe?

Cuando llegó la Fase 2 y tuvimos que meter pagos al carrito, nos enfrentamos a un problema clásico: teníamos múltiples formas de pagar (tarjeta, PayPal, efectivo) y cada una se comporta distinto. La tarjeta a veces falla, PayPal también, efectivo siempre sale bien. Y seguro en el futuro llegan más métodos (cripto, transferencia, etc.).

Podríamos haber hecho un monolito con un `if-else` gigante:

```java
if (metodo == TARJETA) { /* lógica de tarjeta */ }
else if (metodo == PAYPAL) { /* lógica de paypal */ }
else if (metodo == EFECTIVO) { /* lógica de efectivo */ }
```

Pero eso apesta por varias razones:
- Cada vez que agreguemos un método, tocamos código existente.
- La clase crece sin control.
- Mezclamos la lógica de negocio con la selección del método.
- Se viola el principio abierto/cerrado (open/closed).

La solución fue usar el **patrón Strategy**.

## ¿Qué es el patrón Strategy en criollo?

Imagina que tienes un restaurante y cada chef cocina el mismo plato pero con su propio estilo. El cliente pide un plato y tú le asignas el chef indicado. Cada chef sabe exactamente cómo preparar ese plato, y si mañana llega un chef nuevo, solo le dices "tú cocinas esto" y ya está, sin modificar la cocina.

En código es lo mismo: defines una interfaz común (`EstrategiaPago`) que todos los métodos de pago deben implementar. Cada clase se encarga de su propia lógica (tarjetero, paypalero, efectivista). Luego tienes un registro o "maestro de cocina" (`EstrategiaPagoRegistry`) que sabe qué chef le toca a cada método.

## ¿Por qué Strategy y no otro patrón?

Nos planteamos otras opciones antes de decidirnos:

- **Simple Factory**: Una fábrica que crea el objeto según el método. El problema es que solo resuelve la creación, pero no la ejecución. La lógica de "cómo se procesa el pago" sigue embebida en el servicio o en la fábrica misma. Con Strategy, cada implementación es autocontenida y puede tener su propio comportamiento (probabilidad de éxito, validaciones, llamadas a APIs externas, etc.).

- **Command**: Sirve más para encolar operaciones y deshacerlas (undo/redo). Nosotros no necesitamos deshacer pagos ni encolarlos. Necesitamos que el comportamiento varíe según el método de pago, no según una petición diferida.

- **Template Method**: Similar, pero basado en herencia. Te obliga a tener una clase abstracta con métodos hook. Strategy es más flexible porque usa composición, no herencia. Puedes cambiar la estrategia en tiempo de ejecución sin crear una jerarquía de clases.

Al final, **Strategy** ganó porque:
- Aísla cada algoritmo de pago en su propia clase.
- Podemos cambiar el comportamiento sin tocar el servicio que lo usa.
- Es trivial agregar nuevos métodos: creas una clase, implementas la interfaz, y la registras.

## Cómo lo implementamos

### La interfaz base

`EstrategiaPago` es el contrato. Dos métodos:

```java
Pago procesarPago(Orden orden);
MetodoPago metodoSoportado();
```

- `procesarPago` recibe la orden y devuelve un `Pago` con el resultado.
- `metodoSoportado` le dice al registry qué método atiende esta estrategia.

### Las implementaciones

Tres clases, todas anotadas con `@Component` para que Spring las detecte automáticamente:

| Clase | Método | Probabilidad de éxito |
|---|---|---|
| `PagoTarjetaStrategy` | TARJETA | 90% |
| `PagoPaypalStrategy` | PAYPAL | 85% |
| `PagoEfectivoStrategy` | EFECTIVO | 100% |

Cada una usa `Math.random()` contra la probabilidad definida para decidir si el pago es `COMPLETADO` o `FALLIDO`. En el mundo real, aquí iría la integración con la pasarela de pago real (conexión HTTP, validación de tarjeta, etc.), pero para propósitos del proyecto la simulación nos funciona.

### El registro (Registry)

`EstrategiaPagoRegistry` es un `@Component` que Spring inyecta con todas las implementaciones de `EstrategiaPago` que encuentre en el classpath. Las guarda en un `EnumMap<MetodoPago, EstrategiaPago>`, que es básicamente un mapa optimizado para enums.

El constructor recibe un `List<EstrategiaPago>` (Spring lo inyecta automáticamente) y las registra llamando a `metodoSoportado()`:

```java
public EstrategiaPagoRegistry(List<EstrategiaPago> lista) {
    for (EstrategiaPago e : lista) {
        estrategias.put(e.metodoSoportado(), e);
    }
}
```

Luego, cuando alguien necesita una estrategia, usa `registry.obtener(metodo)`. Si el método no está registrado, lanza una excepción clara.

### Cómo se usa en el servicio

En `PagoServiceImpl.procesarPago()`:

1. Buscamos la orden y verificamos que esté `PENDIENTE`.
2. Convertimos el parámetro a `MetodoPago`.
3. Pedimos la estrategia: `EstrategiaPago estrategia = registry.obtener(metodo);`
4. Ejecutamos: `Pago pago = estrategia.procesarPago(orden);`
5. **Si el pago es COMPLETADO**: recorremos los items de la orden, verificamos stock y descontamos. Luego marcamos la orden como `PAGADA`.
6. **Si el pago es FALLIDO**: guardamos el pago con estado `FALLIDO`, la orden sigue `PENDIENTE` y el stock no se toca.

Punto clave: **el stock se descuenta solo si el pago se completa**. No al crear la orden. Esto evita que apartemos inventario falsamente.

## Flujo completo

```
Carrito → Checkout → Orden PENDIENTE
                            ↓
                  Usuario selecciona método de pago
                            ↓
                  PagoService.procesarPago(dto)
                            ↓
                  EstrategiaPagoRegistry.obtener(metodo)
                            ↓
                  estrategia.procesarPago(orden)  ← aquí se ejecuta la lógica específica
                            ↓
               ┌─ COMPLETADO → descontar stock → orden PAGADA
               └─ FALLIDO → orden sigue PENDIENTE, stock intacto
```

La orden puede tener **múltiples intentos de pago** (relación `@OneToMany` con `Pago`). Si el primero falla, el usuario puede intentar con otro método sin problemas.

## Ventajas de este enfoque

**1. Extensibilidad ridículamente fácil**
Quieres agregar pago con cripto? Creas `PagoCriptoStrategy implements EstrategiaPago`, le pones `@Component`, implementas `procesarPago` y `metodoSoportado` devolviendo `CRIPTO`. El registry lo agarra solo. Cero cambios en código existente.

**2. Cada estrategia es independiente**
Si mañana PayPal cambia su API, solo modificas `PagoPaypalStrategy`. El resto del sistema ni se entera.

**3. Testeable**
Puedes probar cada estrategia por separado. También puedes mockear el registry en los tests del servicio.

**4. Open/Closed Principle**
El sistema está abierto para extensión (nuevas estrategias) pero cerrado para modificación. No tocas las clases existentes.

**5. Separación de preocupaciones**
El servicio de pago no sabe ni necesita saber cómo se procesa cada método. Solo pide una estrategia y la ejecuta.

## En resumen

El patrón Strategy nos permitió manejar la lógica de pagos de forma limpia, extensible y mantenible. Cuando empezó el proyecto con solo CRUD de productos y carrito, no sabíamos que los pagos se iban a poner tan interesantes. Pero al diseñar con este patrón, meter la funcionalidad de pagos fue pan comido. Y si mañana alguien dice "necesitamos pagar con Google Pay o con transferencia", el código ya está listo para recibirlo sin drama.

Eso es todo, compa. Si alguien más se integra al proyecto, ya sabe dónde mirar para entender cómo funcionan los pagos.
