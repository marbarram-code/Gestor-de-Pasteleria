Gestor pasteleria
 · SQL
CREATE DATABASE gestor_pasteleria;
USE gestor_pasteleria;
 
CREATE TABLE clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(15),
    nombre VARCHAR(100),
    telefono VARCHAR(25),
    email VARCHAR(100)
);
 
CREATE TABLE pedidos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT,
    fecha_pedido DATETIME,
    fecha_entrega DATETIME,
    estado VARCHAR(30),
    total DOUBLE,
    FOREIGN KEY (cliente_id) REFERENCES clientes(id)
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
 
INSERT INTO clientes (rut, nombre, telefono, email)
VALUES ('11111111-1', 'Camila Rojas', '911111111', 'camila@correo.cl');