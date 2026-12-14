-- CREACION DE BASE DE DATOS Y TABLAS

CREATE DATABASE IF NOT EXISTS impresora3d
    DEFAULT CHARACTER SET utf8mb4;
USE impresora3d;
CREATE TABLE IF NOT EXISTS insumo (
                                      id_insumo INT AUTO_INCREMENT PRIMARY KEY,
                                      tipo VARCHAR(20) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    cantidad INT NOT NULL,
    precio INT NOT NULL,
    rango_bajo_temperatura INT NULL,
    rango_alto_temperatura INT NULL,
    uso_filamento VARCHAR(255) NULL,
    longitud_onda INT NULL,
    uso_dental BOOLEAN NULL
    );


CREATE TABLE IF NOT EXISTS impresora (
                                         id_impresora INT AUTO_INCREMENT PRIMARY KEY,
                                         tipo VARCHAR(20) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    costo_inicial INT NOT NULL,
    vida_util INT NOT NULL,
    consumo_electrico INT NOT NULL,
    velocidad_maxima INT NULL,
    temperatura_maxima INT NULL,
    camara_cerrada BOOLEAN NULL,
    longitud_onda INT NULL,
    para_resina_dental BOOLEAN NULL
    );



CREATE TABLE IF NOT EXISTS cotizacion (
                                          id_cotizacion INT AUTO_INCREMENT PRIMARY KEY,
                                          id_impresora INT NOT NULL,
                                          id_insumo INT NOT NULL,
                                          nombre_impresora VARCHAR(150) NOT NULL,
    nombre_insumo VARCHAR(150) NOT NULL,
    horas_impresion DOUBLE NOT NULL,
    cantidad_material DOUBLE NOT NULL,
    costo_material DECIMAL(18,2) NOT NULL,
    costo_maquina DECIMAL(18,2) NOT NULL,
    total DECIMAL(18,2) NOT NULL
    );

-- INSERCION DE DATOS DE EJEMPLO

START TRANSACTION;

INSERT INTO impresora (id_impresora, tipo, nombre, costo_inicial, vida_util,
                       consumo_electrico, velocidad_maxima, temperatura_maxima, camara_cerrada,
                       longitud_onda, para_resina_dental)
VALUES
    (1, 'Filamento', 'Ender 3', 250000, 5000, 350, 180, 255, FALSE, NULL, NULL),
    (2, 'Filamento', 'Bambu Lab A1', 450000, 6000, 350, 500, 300, FALSE, NULL, NULL),
    (3, 'Resina', 'Elegoo Mars 5', 350000, 4000, 60, NULL, NULL, NULL, 405, FALSE);

INSERT INTO insumo (id_insumo, tipo, nombre, cantidad, precio,
                    rango_bajo_temperatura, rango_alto_temperatura, uso_filamento,
                    longitud_onda, uso_dental)
VALUES
    (1, 'Filamento', 'PLA Negro', 1000, 18000, 190, 220, 'Uso general', NULL, NULL),
    (2, 'Filamento', 'PETG Blanco', 1000, 22000, 230, 250, 'Piezas funcionales', NULL, NULL),
    (3, 'Resina', 'Resina estándar', 1000, 28000, NULL, NULL, NULL, 405, FALSE),
    (4, 'Resina', 'Resina transparente', 1000, 32000, NULL, NULL, NULL, 405, FALSE);

INSERT INTO cotizacion (id_cotizacion, id_impresora, id_insumo,
                        nombre_impresora, nombre_insumo, horas_impresion, cantidad_material,
                        costo_material, costo_maquina, total)
VALUES
    (1, 1, 1, 'Ender 3', 'PLA Negro', 5, 150, 2700.00, 250.00, 2950.00),
    (2, 2, 2, 'Bambu Lab A1', 'PETG Blanco', 4, 200, 4400.00, 300.00, 4700.00),
    (3, 3, 3, 'Elegoo Mars 5', 'Resina estándar', 3, 100, 2800.00, 262.50, 3062.50),
    (4, 3, 4, 'Elegoo Mars 5', 'Resina transparente', 2.5, 80, 2560.00, 218.75, 2778.75);

COMMIT;
