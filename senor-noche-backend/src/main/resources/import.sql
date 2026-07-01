-- 1. Insertamos las categorías primero (porque los productos las necesitan)
INSERT INTO categorias (nombre, activo, creado_en) VALUES ('Completos', true, CURRENT_TIMESTAMP);
INSERT INTO categorias (nombre, activo, creado_en) VALUES ('Papas', true, CURRENT_TIMESTAMP);
INSERT INTO categorias (nombre, activo, creado_en) VALUES ('Bebestibles', true, CURRENT_TIMESTAMP);
INSERT INTO categorias (nombre, activo, creado_en) VALUES ('Combos', true, CURRENT_TIMESTAMP);

-- 2. Insertamos los productos apuntando a los IDs de las categorías (1, 2, 3, 4)
INSERT INTO productos (nombre, categoria_id, emoji, precio, stock, activo, creado_en, actualizado_en) VALUES ('Completo Italiano', 1, '🌭', 2500, 50, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO productos (nombre, categoria_id, emoji, precio, stock, activo, creado_en, actualizado_en) VALUES ('Completo Dinamico', 1, '🌭', 2700, 50, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO productos (nombre, categoria_id, emoji, precio, stock, activo, creado_en, actualizado_en) VALUES ('Papas medianas', 2, '🍟', 1800, 30, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO productos (nombre, categoria_id, emoji, precio, stock, activo, creado_en, actualizado_en) VALUES ('Bebida lata 350cc', 3, '🥤', 1200, 0, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO productos (nombre, categoria_id, emoji, precio, stock, activo, creado_en, actualizado_en) VALUES ('Combo Completo y Papa', 4, '🎁', 3900, 20, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);