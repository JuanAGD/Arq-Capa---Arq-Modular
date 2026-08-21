# Taller Monolito — Inventario / Pedidos / Facturas

Monolito por capas en Spring Boot 4.1 (Java 21) que cubre tres dominios de negocio:
**Inventario**, **Pedidos** y **Facturas**.

## Arquitectura

Arquitectura en **capas técnicas** clásica: un único paquete por tipo de responsabilidad,
compartido por los tres dominios. No hay subpaquetes por dominio; la separación de
responsabilidades se da por capa (controller, service, repository, model, dto), no por área
de negocio.

```
co.usta.taller_monolito
├── TallerMonolitoApplication.java
├── controller          # ProductoController, PedidoController, FacturaController
├── service              # InventarioService, PedidoService, FacturaService (interfaces)
│   └── impl               # InventarioServiceImpl, PedidoServiceImpl, FacturaServiceImpl
├── repository            # ProductoRepository, PedidoRepository, FacturaRepository
├── model                  # Producto, Pedido, PedidoItem, EstadoPedido, Factura, EstadoFactura
├── dto                     # *Request / *Response de los tres dominios
└── exception              # Excepciones + manejo global de errores (@RestControllerAdvice)
```

### Flujo entre capas

```
Controller  →  Service (interfaz)  →  Service.impl  →  Repository  →  Base de datos (H2)
```

Cada `*ServiceImpl` puede invocar a **otro** service (interfaz) cuando la lógica de negocio
cruza dominios, sin acceder nunca directamente al repositorio de otra entidad:

- `PedidoServiceImpl` usa `InventarioService` para validar/descontar stock al crear un pedido
  y restituirlo al cancelar.
- `FacturaServiceImpl` usa `PedidoService` para validar el pedido y marcarlo `FACTURADO`.

### Reglas de negocio implementadas

- **Inventario**: no permite crear un producto con SKU repetido; no permite descontar más stock
  del disponible (`StockInsuficienteException` → HTTP 409).
- **Pedidos**: al crear un pedido se valida y descuenta stock por cada línea; al cancelarlo (solo
  si no está `FACTURADO`) se restituye el stock automáticamente.
- **Facturas**: solo se puede facturar un pedido una vez; se calcula el IVA (19%) sobre el total
  del pedido; una factura se puede anular pero eso no altera el pedido ni el stock (equivalente a
  una nota crédito, fuera del alcance de este taller).

### Manejo de errores

Un único `@RestControllerAdvice` (`exception.GlobalExceptionHandler`) traduce:

| Excepción                     | HTTP |
|--------------------------------|------|
| `ResourceNotFoundException`     | 404  |
| `BusinessException` (y `StockInsuficienteException`) | 409 |
| `MethodArgumentNotValidException` (`@Valid`) | 400  |
| `IllegalArgumentException`      | 400  |
| Cualquier otra excepción        | 500  |

## Cómo ejecutar

```bash
./mvnw spring-boot:run
```

La app queda en `http://localhost:8080`. Consola H2: `http://localhost:8080/h2-console`
(JDBC URL: `jdbc:h2:mem:tallerdb`, usuario `sa`, sin contraseña). Al arrancar se cargan 4
productos de ejemplo (`src/main/resources/data.sql`).

## Endpoints

### Inventario

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/v1/inventario/productos` | Crear producto |
| GET  | `/api/v1/inventario/productos` | Listar productos |
| GET  | `/api/v1/inventario/productos/{id}` | Obtener producto |
| PUT  | `/api/v1/inventario/productos/{id}/reponer-stock` | Reponer stock |

### Pedidos

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/v1/pedidos` | Crear pedido (descuenta stock) |
| GET  | `/api/v1/pedidos` | Listar pedidos |
| GET  | `/api/v1/pedidos/{id}` | Obtener pedido |
| PUT  | `/api/v1/pedidos/{id}/cancelar` | Cancelar pedido (restituye stock) |

### Facturas

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/v1/facturas?pedidoId={id}` | Generar factura para un pedido |
| GET  | `/api/v1/facturas` | Listar facturas |
| GET  | `/api/v1/facturas/{id}` | Obtener factura |
| PUT  | `/api/v1/facturas/{id}/anular` | Anular factura |

## Flujo de prueba sugerido

```bash
# 1. Ver productos de ejemplo
curl http://localhost:8080/api/v1/inventario/productos

# 2. Crear un pedido (usa el id 1 y 2 de los productos de ejemplo)
curl -X POST http://localhost:8080/api/v1/pedidos \
  -H "Content-Type: application/json" \
  -d '{
        "clienteNombre": "Ana Perez",
        "clienteDocumento": "123456",
        "items": [
          { "productoId": 1, "cantidad": 2 },
          { "productoId": 2, "cantidad": 1 }
        ]
      }'

# 3. Facturar el pedido (con el id devuelto arriba)
curl -X POST "http://localhost:8080/api/v1/facturas?pedidoId=1"

# 4. Consultar la factura generada
curl http://localhost:8080/api/v1/facturas/1
```

> **Nota**: en este entorno de generación no fue posible descargar las dependencias de Maven
> Central para compilar el proyecto (el sandbox no tiene acceso a ese repositorio), por lo que
> te recomiendo correr `./mvnw clean compile` en tu máquina como primer paso para confirmar
> que todo compila antes de seguir extendiendo el taller.
# Arq-Capa---Arq-Modular
