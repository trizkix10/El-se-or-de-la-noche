-- ============================================================
-- EL SEÑOR DE LA NOCHE — Esquema SQL
-- Base de datos: PostgreSQL 15+ (también compatible con MySQL 8+)
-- ============================================================

-- ----------------------------------------------------------------
-- 1. CATEGORÍAS
-- ----------------------------------------------------------------
CREATE TABLE categorias (
    id          SERIAL PRIMARY KEY,
    nombre      VARCHAR(60)  NOT NULL UNIQUE,
    activo      BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en   TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------
-- 2. PRODUCTOS
-- ----------------------------------------------------------------
CREATE TABLE productos (
    id          SERIAL PRIMARY KEY,
    nombre      VARCHAR(120) NOT NULL,
    categoria_id INT         NOT NULL REFERENCES categorias(id),
    emoji       VARCHAR(8)   NOT NULL DEFAULT '🍽️',
    precio      INT          NOT NULL CHECK (precio > 0),   -- en CLP (pesos sin decimales)
    stock       INT          NOT NULL DEFAULT 0 CHECK (stock >= 0),
    activo      BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en   TIMESTAMP    NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------
-- 3. PEDIDOS
-- ----------------------------------------------------------------
CREATE TYPE tipo_entrega  AS ENUM ('LOCAL', 'LLEVAR');
CREATE TYPE metodo_pago   AS ENUM ('TARJETA', 'EFECTIVO');
CREATE TYPE estado_pedido AS ENUM ('PAGADO', 'ANULADO');

CREATE TABLE pedidos (
    id              SERIAL PRIMARY KEY,
    numero          CHAR(5)       NOT NULL UNIQUE,          -- '00001', '00002'…
    tipo_entrega    tipo_entrega  NOT NULL,
    metodo_pago     metodo_pago   NOT NULL,
    total           INT           NOT NULL CHECK (total >= 0),
    voucher         VARCHAR(20),                            -- solo para TARJETA
    monto_recibido  INT,                                    -- solo para EFECTIVO
    vuelto          INT,                                    -- solo para EFECTIVO
    estado          estado_pedido NOT NULL DEFAULT 'PAGADO',
    creado_en       TIMESTAMP     NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------
-- 4. DETALLE DE PEDIDOS
-- ----------------------------------------------------------------
CREATE TABLE pedido_items (
    id          SERIAL PRIMARY KEY,
    pedido_id   INT NOT NULL REFERENCES pedidos(id) ON DELETE CASCADE,
    producto_id INT NOT NULL REFERENCES productos(id),
    nombre      VARCHAR(120) NOT NULL,   -- snapshot del nombre al momento de la venta
    precio      INT          NOT NULL,   -- snapshot del precio al momento de la venta
    emoji       VARCHAR(8)   NOT NULL,
    cantidad    INT          NOT NULL CHECK (cantidad > 0),
    subtotal    INT          NOT NULL    -- precio * cantidad
);

-- ----------------------------------------------------------------
-- 5. COMANDAS (pantalla de cocina)
-- ----------------------------------------------------------------
CREATE TYPE estado_comanda AS ENUM (
    'EN_PREPARACION',
    'LISTO_LOCAL',
    'LISTO_LLEVAR',
    'ENTREGADO'
);

CREATE TABLE comandas (
    id              SERIAL PRIMARY KEY,
    pedido_id       INT           NOT NULL UNIQUE REFERENCES pedidos(id),
    estado          estado_comanda NOT NULL DEFAULT 'EN_PREPARACION',
    hora_creacion   TIMESTAMP     NOT NULL DEFAULT NOW(),
    hora_entrega    TIMESTAMP
);

-- ----------------------------------------------------------------
-- ÍNDICES útiles para reportes y filtros frecuentes
-- ----------------------------------------------------------------
CREATE INDEX idx_pedidos_creado_en    ON pedidos(creado_en);
CREATE INDEX idx_pedidos_metodo       ON pedidos(metodo_pago);
CREATE INDEX idx_pedido_items_pedido  ON pedido_items(pedido_id);
CREATE INDEX idx_comandas_estado      ON comandas(estado);
CREATE INDEX idx_productos_categoria  ON productos(categoria_id);

-- ----------------------------------------------------------------
-- DATOS INICIALES
-- ----------------------------------------------------------------
INSERT INTO categorias (nombre) VALUES
    ('Completos'),
    ('Papas'),
    ('Bebestibles'),
    ('Combos');

INSERT INTO productos (nombre, categoria_id, emoji, precio, stock) VALUES
    ('Completo Italiano',    1, '🌭', 2500, 50),
    ('Completo Dinamico',    1, '🌭', 2700, 50),
    ('Papas medianas',       2, '🍟', 1800, 30),
    ('Bebida lata 350cc',    3, '🥤', 1200,  0),
    ('Combo Completo y Papa',4, '🎁', 3900, 20);

-- ----------------------------------------------------------------
-- VISTA para Power BI — ventas diarias por producto
-- ----------------------------------------------------------------
CREATE VIEW vw_ventas_diarias AS
SELECT
    DATE(p.creado_en)   AS fecha,
    cat.nombre          AS categoria,
    pi.nombre           AS producto,
    pi.emoji,
    SUM(pi.cantidad)    AS unidades_vendidas,
    SUM(pi.subtotal)    AS total_vendido,
    p.metodo_pago,
    p.tipo_entrega
FROM pedido_items pi
JOIN pedidos  p   ON p.id  = pi.pedido_id
JOIN productos pr ON pr.id = pi.producto_id
JOIN categorias cat ON cat.id = pr.categoria_id
WHERE p.estado = 'PAGADO'
GROUP BY DATE(p.creado_en), cat.nombre, pi.nombre, pi.emoji, p.metodo_pago, p.tipo_entrega;

-- VISTA para Power BI — KPIs de cocina (tiempos)
CREATE VIEW vw_kpis_cocina AS
SELECT
    DATE(c.hora_creacion)                                        AS fecha,
    COUNT(*)                                                     AS total_comandas,
    AVG(EXTRACT(EPOCH FROM (c.hora_entrega - c.hora_creacion))/60)::NUMERIC(6,2)
                                                                 AS promedio_minutos,
    MAX(EXTRACT(EPOCH FROM (c.hora_entrega - c.hora_creacion))/60)::NUMERIC(6,2)
                                                                 AS max_minutos,
    COUNT(*) FILTER (WHERE EXTRACT(EPOCH FROM (c.hora_entrega - c.hora_creacion))/60 <= 10)
                                                                 AS en_meta
FROM comandas c
WHERE c.hora_entrega IS NOT NULL
GROUP BY DATE(c.hora_creacion);
