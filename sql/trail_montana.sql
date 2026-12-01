DROP DATABASE IF EXISTS trail_montana;
CREATE DATABASE trail_montana CHARACTER SET utf8mb4;
USE trail_montana;

CREATE TABLE organizador (
    idorganizador INT AUTO_INCREMENT PRIMARY KEY,
    nombre        VARCHAR(60) NOT NULL,
    telefono      VARCHAR(15)
);

-- 1:N  un organizador organiza muchas carreras
CREATE TABLE carrera (
    idcarrera     INT AUTO_INCREMENT PRIMARY KEY,
    nombre        VARCHAR(80) NOT NULL,
    distancia_km  INT NOT NULL,
    fecha         DATE NOT NULL,
    idorganizador INT NOT NULL,
    FOREIGN KEY (idorganizador) REFERENCES organizador(idorganizador)
);

CREATE TABLE corredor (
    idcorredor INT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(60) NOT NULL,
    telefono   VARCHAR(15)
);

-- Tabla intermedia N:M con atributos propios (dorsal y tiempo)
CREATE TABLE inscripcion (
    idinscripcion  INT AUTO_INCREMENT PRIMARY KEY,
    idcarrera      INT NOT NULL,
    idcorredor     INT NOT NULL,
    dorsal         INT NOT NULL,
    tiempo_minutos INT NULL,          -- NULL hasta que termina la carrera
    UNIQUE (idcarrera, idcorredor),   -- evita inscribirse dos veces
    FOREIGN KEY (idcarrera)  REFERENCES carrera(idcarrera)   ON DELETE CASCADE,
    FOREIGN KEY (idcorredor) REFERENCES corredor(idcorredor) ON DELETE CASCADE
);
