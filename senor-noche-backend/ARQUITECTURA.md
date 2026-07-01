# El Señor de la Noche — Guía de Arquitectura y Despliegue

## Arquitectura general

```
┌─────────────────────────────────────────────────────┐
│  FRONTEND  (HTML + CSS + JS)                        │
│  Archivo: el_senor_de_la_noche_POS.html             │
│  Se abre en cualquier navegador                     │
└────────────────────┬────────────────────────────────┘
                     │ HTTP REST (JSON)
                     ▼
┌─────────────────────────────────────────────────────┐
│  BACKEND  Spring Boot 3 · Java 21                   │
│  Puerto: 8080                                       │
│  Endpoints: /api/productos  /api/pedidos            │
│             /api/comandas   /api/kpis               │
└────────────────────┬────────────────────────────────┘
                     │ JDBC / JPA
                     ▼
┌─────────────────────────────────────────────────────┐
│  BASE DE DATOS  PostgreSQL 15                       │
│  Base: senor_noche    Puerto: 5432                  │
│  Tablas: categorias · productos · pedidos           │
│          pedido_items · comandas                    │
│  Vistas: vw_ventas_diarias · vw_kpis_cocina         │
└────────────────────┬────────────────────────────────┘
                     │ DirectQuery o Import
                     ▼
┌─────────────────────────────────────────────────────┐
│  POWER BI  Desktop / Service                        │
│  Conecta a las vistas SQL para dashboards           │
└─────────────────────────────────────────────────────┘
```

---

## 1. Requisitos previos

| Herramienta | Versión mínima | Descarga |
|---|---|---|
| Java JDK | 21 | https://adoptium.net |
| Maven | 3.9 | https://maven.apache.org |
| PostgreSQL | 15 | https://www.postgresql.org |
| Power BI Desktop | Última | https://powerbi.microsoft.com |

---

## 2. Configurar PostgreSQL

```sql
-- Ejecutar como superusuario (psql -U postgres)
CREATE DATABASE senor_noche;
CREATE USER pos_user WITH PASSWORD 'pos_password';
GRANT ALL PRIVILEGES ON DATABASE senor_noche TO pos_user;
\c senor_noche
GRANT ALL ON SCHEMA public TO pos_user;

-- Luego ejecutar el archivo schema.sql:
-- psql -U pos_user -d senor_noche -f schema.sql
```

---

## 3. Ejecutar el backend

```bash
# Clonar / descomprimir el proyecto
cd senor-noche-backend

# Compilar y ejecutar
mvn spring-boot:run

# El servidor queda en: http://localhost:8080
```

Para producción, generar el JAR:
```bash
mvn package -DskipTests
java -jar target/pos-backend-1.0.0.jar
```

---

## 4. Endpoints REST — Referencia rápida

### Productos
```
GET    /api/productos           → Lista productos activos (para cajero)
GET    /api/productos/admin     → Lista todos (para admin)
POST   /api/productos           → Crear producto
PUT    /api/productos/{id}      → Editar producto
PATCH  /api/productos/{id}/toggle → Activar / desactivar
```

**Body para crear/editar producto:**
```json
{
  "nombre": "Completo Especial",
  "categoriaId": 1,
  "emoji": "🌭",
  "precio": 3200,
  "stock": 40
}
```

### Pedidos
```
POST   /api/pedidos             → Procesar pago (crea pedido + comanda)
GET    /api/pedidos             → Últimos 10 pedidos
GET    /api/pedidos/{id}        → Detalle de un pedido
```

**Body para procesar pago (tarjeta):**
```json
{
  "tipoEntrega": "LOCAL",
  "metodoPago": "TARJETA",
  "items": [
    { "productoId": 1, "cantidad": 2 },
    { "productoId": 3, "cantidad": 1 }
  ]
}
```

**Body para pago en efectivo:**
```json
{
  "tipoEntrega": "LLEVAR",
  "metodoPago": "EFECTIVO",
  "montoRecibido": 5000,
  "items": [
    { "productoId": 2, "cantidad": 1 }
  ]
}
```

### Comandas (cocina)
```
GET    /api/comandas             → Comandas activas (no entregadas)
PATCH  /api/comandas/{id}/avanzar → Avanza al siguiente estado
```

**Flujo de estados:**
```
EN_PREPARACION → LISTO_LOCAL (si LOCAL)
             → LISTO_LLEVAR (si LLEVAR)
             → ENTREGADO
```

### KPIs
```
GET    /api/kpis/resumen        → Totales, promedios, métricas
```

**Respuesta ejemplo:**
```json
{
  "totalPedidos": 42,
  "totalVentas": 189500,
  "promedioMinutos": 8.3,
  "pedidosTarjeta": 30,
  "pedidosEfectivo": 12,
  "pedidosLocal": 25,
  "pedidosLlevar": 17
}
```

---

## 5. Conectar el frontend al backend

En el archivo HTML del POS, reemplaza la clase `DB` (que usaba localStorage) por llamadas `fetch` a la API:

```javascript
// Ejemplo: cargar productos desde la API
async function cargarProductos() {
  const resp = await fetch('http://localhost:8080/api/productos');
  const productos = await resp.json();
  // renderizar...
}

// Ejemplo: procesar pago
async function procesarPago(datos) {
  const resp = await fetch('http://localhost:8080/api/pedidos', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(datos)
  });
  if (!resp.ok) {
    const err = await resp.json();
    throw new Error(err.message);
  }
  return resp.json();
}

// Ejemplo: avanzar comanda
async function avanzarComanda(id) {
  const resp = await fetch(`http://localhost:8080/api/comandas/${id}/avanzar`, {
    method: 'PATCH'
  });
  return resp.json();
}
```

---

## 6. Power BI — Integración paso a paso

### 6.1 Instalar el driver PostgreSQL para Power BI
1. Descargar **Npgsql** (driver ODBC/OLEDB para PostgreSQL):
   https://github.com/npgsql/npgsql/releases
2. Instalar y reiniciar Power BI Desktop.

### 6.2 Conectar Power BI a PostgreSQL
1. Abrir Power BI Desktop → **Obtener datos** → **Base de datos** → **PostgreSQL**.
2. Servidor: `localhost`  Puerto: `5432`
3. Base de datos: `senor_noche`
4. Usuario: `pos_user`  Contraseña: `pos_password`
5. Seleccionar las tablas y vistas que necesites.

### 6.3 Tablas / vistas recomendadas para importar

| Objeto SQL | Uso en Power BI |
|---|---|
| `vw_ventas_diarias` | Gráfico de ventas por día/producto/categoría |
| `vw_kpis_cocina` | Tiempo promedio de preparación por día |
| `pedidos` | Tabla de hechos principal |
| `pedido_items` | Detalle de productos vendidos |
| `productos` | Tabla de dimensión (catálogo) |
| `categorias` | Tabla de dimensión |

### 6.4 Medidas DAX útiles

```dax
-- Ventas totales
Ventas Totales = SUM(pedidos[total])

-- Ticket promedio
Ticket Promedio = DIVIDE([Ventas Totales], COUNTROWS(pedidos))

-- Pedidos hoy
Pedidos Hoy = CALCULATE(
    COUNTROWS(pedidos),
    DATESINPERIOD(pedidos[creado_en], TODAY(), -1, DAY)
)

-- % pagos con tarjeta
% Tarjeta = DIVIDE(
    CALCULATE(COUNTROWS(pedidos), pedidos[metodo_pago] = "TARJETA"),
    COUNTROWS(pedidos)
)

-- Tiempo promedio de entrega (minutos)
Promedio Entrega = AVERAGE(vw_kpis_cocina[promedio_minutos])

-- Producto más vendido
Top Producto = 
TOPN(1, VALUES(pedido_items[nombre]),
    CALCULATE(SUM(pedido_items[cantidad])))
```

### 6.5 Dashboards sugeridos

**Panel 1 — Ventas del día**
- KPI: Ventas totales · Número de pedidos · Ticket promedio
- Gráfico de barras: Ventas por categoría
- Gráfico de torta: Tarjeta vs Efectivo
- Tabla: Últimos 10 pedidos

**Panel 2 — Cocina / Operaciones**
- KPI: Tiempo promedio de entrega · % pedidos en meta (≤10 min)
- Gráfico de línea: Tiempo de entrega por hora del día
- Tabla: Comandas con tiempo fuera de meta

**Panel 3 — Inventario**
- Tabla: Stock actual por producto
- Alerta visual: productos con stock < 5
- Gráfico: Unidades vendidas por producto (semana)

---

## 7. Estructura de archivos del proyecto

```
senor-noche-backend/
├── pom.xml
└── src/main/
    ├── java/com/senornoche/
    │   ├── PosApplication.java         ← main
    │   ├── config/Config.java          ← CORS + manejo errores
    │   ├── model/                      ← Entidades JPA
    │   │   ├── Categoria.java
    │   │   ├── Producto.java
    │   │   ├── Pedido.java
    │   │   ├── PedidoItem.java
    │   │   └── Comanda.java
    │   ├── dto/DTOs.java               ← Request/Response DTOs
    │   ├── repository/Repositories.java ← JPA Repositories
    │   ├── service/Services.java       ← Lógica de negocio
    │   └── controller/Controllers.java ← Endpoints REST
    └── resources/
        ├── application.properties      ← Configuración
        └── schema.sql                  ← Esquema BD + datos iniciales
```
