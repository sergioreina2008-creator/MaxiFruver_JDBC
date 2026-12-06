-- MaxiFruver Express | MySQL 8.0+
-- Modelo lógico para catálogo, pedidos y seguimiento. No incluye pagos ni inventario en tiempo real.
CREATE DATABASE IF NOT EXISTS maxifruver_express
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE maxifruver_express;

CREATE TABLE categorias (
  id_categoria INT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(80) NOT NULL,
  descripcion VARCHAR(255) NULL,
  activa BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (id_categoria),
  CONSTRAINT uq_categorias_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE clientes (
  id_cliente INT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombres VARCHAR(100) NOT NULL,
  apellidos VARCHAR(100) NOT NULL,
  telefono VARCHAR(20) NOT NULL,
  correo VARCHAR(150) NULL,
  fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_cliente),
  INDEX ix_clientes_telefono (telefono)
) ENGINE=InnoDB;

CREATE TABLE estados_pedido (
  id_estado TINYINT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(40) NOT NULL,
  descripcion VARCHAR(160) NULL,
  PRIMARY KEY (id_estado),
  CONSTRAINT uq_estados_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE productos (
  id_producto INT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_categoria INT UNSIGNED NOT NULL,
  nombre VARCHAR(120) NOT NULL,
  descripcion VARCHAR(500) NULL,
  unidad_venta VARCHAR(20) NOT NULL,
  precio DECIMAL(12,2) NOT NULL,
  disponible BOOLEAN NOT NULL DEFAULT TRUE,
  imagen_url VARCHAR(500) NULL,
  fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_producto),
  INDEX ix_productos_categoria (id_categoria),
  INDEX ix_productos_nombre (nombre),
  CONSTRAINT ck_productos_precio CHECK (precio >= 0),
  CONSTRAINT ck_productos_unidad CHECK (unidad_venta IN ('kg','unidad','bandeja')),
  CONSTRAINT fk_productos_categoria FOREIGN KEY (id_categoria)
    REFERENCES categorias (id_categoria) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE pedidos (
  id_pedido BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  numero_pedido VARCHAR(24) NOT NULL,
  id_cliente INT UNSIGNED NOT NULL,
  id_estado TINYINT UNSIGNED NOT NULL,
  modalidad ENUM('entrega','recogida') NOT NULL,
  direccion_entrega VARCHAR(220) NULL,
  referencia_entrega VARCHAR(220) NULL,
  fecha_pedido DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  subtotal DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  observacion VARCHAR(500) NULL,
  PRIMARY KEY (id_pedido),
  CONSTRAINT uq_pedidos_numero UNIQUE (numero_pedido),
  INDEX ix_pedidos_cliente_fecha (id_cliente, fecha_pedido),
  INDEX ix_pedidos_estado (id_estado),
  CONSTRAINT ck_pedidos_subtotal CHECK (subtotal >= 0),
  CONSTRAINT ck_pedidos_direccion CHECK (modalidad = 'recogida' OR direccion_entrega IS NOT NULL),
  CONSTRAINT fk_pedidos_cliente FOREIGN KEY (id_cliente)
    REFERENCES clientes (id_cliente) ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_pedidos_estado FOREIGN KEY (id_estado)
    REFERENCES estados_pedido (id_estado) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE detalle_pedido (
  id_detalle BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_pedido BIGINT UNSIGNED NOT NULL,
  id_producto INT UNSIGNED NOT NULL,
  cantidad DECIMAL(10,3) NOT NULL,
  precio_unitario DECIMAL(12,2) NOT NULL,
  subtotal_linea DECIMAL(14,2) GENERATED ALWAYS AS (ROUND(cantidad * precio_unitario, 2)) STORED,
  PRIMARY KEY (id_detalle),
  CONSTRAINT uq_detalle_pedido_producto UNIQUE (id_pedido, id_producto),
  INDEX ix_detalle_producto (id_producto),
  CONSTRAINT ck_detalle_cantidad CHECK (cantidad > 0),
  CONSTRAINT ck_detalle_precio CHECK (precio_unitario >= 0),
  CONSTRAINT fk_detalle_pedido FOREIGN KEY (id_pedido)
    REFERENCES pedidos (id_pedido) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto)
    REFERENCES productos (id_producto) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE historial_estados (
  id_historial BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_pedido BIGINT UNSIGNED NOT NULL,
  id_estado TINYINT UNSIGNED NOT NULL,
  fecha_cambio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  comentario VARCHAR(255) NULL,
  PRIMARY KEY (id_historial),
  INDEX ix_historial_pedido_fecha (id_pedido, fecha_cambio),
  CONSTRAINT fk_historial_pedido FOREIGN KEY (id_pedido)
    REFERENCES pedidos (id_pedido) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_historial_estado FOREIGN KEY (id_estado)
    REFERENCES estados_pedido (id_estado) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

INSERT INTO estados_pedido (nombre, descripcion) VALUES
 ('Recibido','Pedido registrado por el sistema'),
 ('En preparación','Productos en alistamiento'),
 ('En camino','Pedido despachado para entrega'),
 ('Listo para recoger','Pedido disponible en el punto de recogida'),
 ('Entregado','Pedido completado'),
 ('Cancelado','Pedido cancelado');
