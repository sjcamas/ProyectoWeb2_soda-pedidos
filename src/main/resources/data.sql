INSERT INTO usuarios (nombre_usuario, contrasena, nombre_completo, rol)
VALUES ('admin', '$2a$10$Foa3L012jvnCWs9QEFeoROr7uonD9N25h.BWx/ygw41xZrdp4CI4e',
        'Administrador del negocio', 'ADMIN') -- admin123
    ON DUPLICATE KEY UPDATE nombre_usuario = nombre_usuario;

INSERT INTO usuarios (nombre_usuario, contrasena, nombre_completo, rol)
VALUES ('cajero', '$2a$10$wCDNvgpueUagiRQElhZisOs42VOLOpxYMpmmSGeL5JcRTyRmzkzmK',
        'Cajero del negocio', 'CAJERO') -- cajero123
    ON DUPLICATE KEY UPDATE nombre_usuario = nombre_usuario;