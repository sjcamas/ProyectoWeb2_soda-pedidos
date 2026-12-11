INSERT INTO usuarios (nombre_usuario, contrasena, nombre_completo, rol)
VALUES ('admin', '$2a$10$Foa3L012jvnCWs9QEFeoROr7uonD9N25h.BWx/ygw41xZrdp4CI4e',
        'Administrador del negocio', 'ADMIN') -- admin123
    ON DUPLICATE KEY UPDATE nombre_usuario = nombre_usuario;

INSERT INTO usuarios (nombre_usuario, contrasena, nombre_completo, rol)
VALUES ('cajero', '$2a$10$wCDNvgpueUagiRQElhZisOs42VOLOpxYMpmmSGeL5JcRTyRmzkzmK',
        'Cajero del negocio', 'CAJERO') -- cajero123
    ON DUPLICATE KEY UPDATE nombre_usuario = nombre_usuario;

INSERT INTO productos (nombre_producto, descripcion, precio, disponible) VALUES
    ('Casado de pollo',   'Arroz, frijoles, ensalada y platano maduro', 3500.00, TRUE),
    ('Casado de carne',   'Arroz, frijoles, ensalada y picadillo',      4000.00, TRUE),
    ('Gallo pinto',       'Con huevo y natilla',                        2500.00, TRUE),
    ('Arroz con pollo',   'Porcion individual con ensalada',            3200.00, TRUE),
    ('Empanada de queso', 'Hecha en casa',                              1200.00, TRUE),
    ('Refresco natural',  'Vaso de 12 onzas',                           1000.00, TRUE),
    ('Cafe negro',        'Taza de 8 onzas',                             800.00, TRUE),
    ('Flan casero',       'Porcion individual',                         1500.00, TRUE)
    ON DUPLICATE KEY UPDATE nombre_producto = nombre_producto;