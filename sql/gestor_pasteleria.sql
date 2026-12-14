CREATE DATABASE gestor_pasteleria;
USE gestor_pasteleria;

CREATE TABLE pedidos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fecha_pedido DATETIME,
    fecha_entrega DATETIME,
    estado VARCHAR(30),
    total DOUBLE
);

CREATE TABLE productos_pedido (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT,
    tipo_producto VARCHAR(30),
    nombre VARCHAR(100),
    precio_base DOUBLE,
    cantidad INT,
    tiempo_preparacion_min INT,
    sabor VARCHAR(60),
    tamano VARCHAR(40),
    dedicatoria VARCHAR(150),
    recargo DOUBLE,
    FOREIGN KEY (pedido_id) REFERENCES pedidos(id)
);
