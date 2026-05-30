# Carrito de Compras — Spring Boot

Aplicación monolítica de carrito de compras con Spring Boot 3.2.5, JPA/Hibernate y MySQL.

## Ejecución

```bash
mvn spring-boot:run
```

La app inicia en `http://localhost:8081`.

## Endpoints

### Fase 1 — Carrito y Productos
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/productos` | Lista productos |
| POST | `/carrito/crear` | Crea carrito vacío |
| POST | `/carrito/agregar` | Agrega producto |
| GET | `/carrito/{id}` | Obtiene carrito |

### Fase 2 — Órdenes y Pagos
| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/orden/crear/{carritoId}` | Crea orden desde carrito |
| GET | `/orden/{id}` | Obtiene orden |
| GET | `/orden` | Lista órdenes (filtros: clienteId, estado) |
| POST | `/orden/cancelar/{id}` | Cancela orden pendiente |
| POST | `/pago/procesar` | Procesa pago (Strategy Pattern) |
| GET | `/pago/{id}` | Obtiene pago |
| GET | `/pago/orden/{ordenId}` | Pagos de una orden |

## Base de datos

Por defecto usa H2 en memoria. H2 Console: `http://localhost:8081/h2-console`.

Para MySQL, descomentar las propiedades en `application.properties` y crear la BD:

```sql
CREATE DATABASE IF NOT EXISTS carrito_db;
```

## Patrón de diseño

Los pagos usan **Strategy Pattern** con 3 implementaciones: TARJETA, PAYPAL, EFECTIVO.
(#___#)