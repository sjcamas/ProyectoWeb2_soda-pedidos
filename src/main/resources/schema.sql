CREATE TABLE IF NOT EXISTS usuarios (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario  VARCHAR(30)  NOT NULL,
    contrasena      VARCHAR(100) NOT NULL,
    nombre_completo VARCHAR(80) NOT NULL,
    rol             VARCHAR(20) NOT NULL,
    UNIQUE KEY uq_usuarios_username (nombre_usuario)
    ) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS productos (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre_producto VARCHAR(60) NOT NULL,
    descripcion     VARCHAR(500),
    precio          DECIMAL(10,2) NOT NULL,
    disponible      BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE KEY uq_productos_productname (nombre_producto)
    ) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pedidos (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre_cliente  VARCHAR(60) NOT NULL,
    fecha_creacion  DATETIME DEFAULT CURRENT_TIMESTAMP,
    estado          VARCHAR(20) NOT NULL,
    id_usuario      BIGINT NOT NULL,
    total           DECIMAL(10,2) NOT NULL DEFAULT 0,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id)
    ) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS detalles_pedido (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id       BIGINT NOT NULL,
    posicion        INT NOT NULL,
    producto_id     BIGINT NOT NULL,
    nombre_producto VARCHAR(60) NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    cantidad        INT NOT NULL,
    subtotal        DECIMAL(12,2) NOT NULL,
    UNIQUE KEY uq_detalles_pedido_posicion (pedido_id, posicion),
    CONSTRAINT fk_detalles_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE,
    CONSTRAINT fk_detalles_producto FOREIGN KEY (producto_id) REFERENCES productos(id)
    ) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;