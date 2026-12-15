CREATE DATABASE IF NOT EXISTS gestor_pasteleria

  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE gestor_pasteleria;

DROP TABLE IF EXISTS productos_pedido;

CREATE TABLE productos_pedido (

                                  id         INT AUTO_INCREMENT PRIMARY KEY,

                                  tipo        VARCHAR(30)  NOT NULL,

                                  nombre       VARCHAR(100) NOT NULL,

                                  telefono      VARCHAR(20)  NOT NULL DEFAULT '',

                                  precio_base     DECIMAL(10,2) NOT NULL CHECK (precio_base > 0),

                                  minutos_base    INT      NOT NULL CHECK (minutos_base > 0),

                                  fecha_pedido    DATE     NOT NULL,

                                  fecha_entrega    DATE     NOT NULL,

                                  porciones      INT      NULL,

                                  tematica      VARCHAR(100) NULL,

                                  mensaje_escrito   VARCHAR(200) NULL,

                                  recargo_diseno   DECIMAL(10,2) NULL,

                                  stock_disponible  INT      NULL,

                                  cantidad_solicitada INT      NULL,

                                  descuento_mayorista DECIMAL(5,2) NULL,


                                  CONSTRAINT chk_tipo  CHECK (tipo IN ('Pastel Personalizado', 'Pastel Vitrina')),

                                  CONSTRAINT chk_fechas CHECK (fecha_entrega >= fecha_pedido)

);