-- =====================================================================
--  Estudio de Tatuajes - Esquema y datos de ejemplo (MySQL 8)
--  Base de datos: estudio_tattoo
-- =====================================================================

DROP DATABASE IF EXISTS estudio_tattoo;
CREATE DATABASE estudio_tattoo
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE estudio_tattoo;

-- ---------------------------------------------------------------------
--  (Opcional) Usuario dedicado para la aplicación, en lugar de root.
--  Usa los mismos valores que pongas en DB_USER / DB_PASSWORD del .env.
-- ---------------------------------------------------------------------
-- CREATE USER IF NOT EXISTS 'estudio_app'@'localhost' IDENTIFIED BY 'cambia_esta_contrasena';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON estudio_tattoo.* TO 'estudio_app'@'localhost';
-- FLUSH PRIVILEGES;

-- ---------------------------------------------------------------------
--  Clientes
--  Password VARCHAR(255): hash BCrypt, nunca texto plano.
--  Rol: CLIENTE (usuario registrado) o ADMIN (gestión del estudio).
-- ---------------------------------------------------------------------
CREATE TABLE `clientes` (
  `ID_Clientes` INT          NOT NULL AUTO_INCREMENT,
  `Nombre`      VARCHAR(45)  NOT NULL,
  `Apellidos`   VARCHAR(45)  NOT NULL,
  `Telefono`    VARCHAR(9)   NULL,
  `Email`       VARCHAR(100) NOT NULL,
  `Password`    VARCHAR(255) NULL,
  `Rol`         VARCHAR(20)  NOT NULL DEFAULT 'CLIENTE',
  PRIMARY KEY (`ID_Clientes`),
  UNIQUE KEY `uk_clientes_email` (`Email`),
  CONSTRAINT `chk_clientes_rol` CHECK (`Rol` IN ('CLIENTE', 'ADMIN'))
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
--  Tatuadores
-- ---------------------------------------------------------------------
CREATE TABLE `tatuadores` (
  `ID_Tatuadores` INT           NOT NULL AUTO_INCREMENT,
  `Nombre`        VARCHAR(45)   NOT NULL,
  `Apellidos`     VARCHAR(45)   NOT NULL,
  `Email`         VARCHAR(100)  NOT NULL,
  `Especialidad`  VARCHAR(45)   NULL,
  `Descripcion`   VARCHAR(1000) NULL,
  `Activo`        BOOLEAN       NOT NULL DEFAULT TRUE,
  PRIMARY KEY (`ID_Tatuadores`),
  UNIQUE KEY `uk_tatuadores_email` (`Email`)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
--  Tatuajes
-- ---------------------------------------------------------------------
--  ID_Clientes: cliente que diseñó el tatuaje (NULL = catálogo del estudio).
--  Precio: lo calcula siempre el backend (60 € + 15 € color + suplemento tamaño).
CREATE TABLE `tatuajes` (
  `ID_Tatuajes` INT           NOT NULL AUTO_INCREMENT,
  `Descripcion` VARCHAR(45)   NULL,
  `Color`       INT           NULL,
  `Tamano`      DECIMAL(10,2) NULL,
  `Precio`      DECIMAL(10,2) NULL,
  `ID_Clientes` INT           NULL,
  PRIMARY KEY (`ID_Tatuajes`),
  INDEX `idx_tatuajes_creador` (`ID_Clientes`),
  CONSTRAINT `fk_tatuajes_creador`
    FOREIGN KEY (`ID_Clientes`) REFERENCES `clientes` (`ID_Clientes`)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
--  Citas
-- ---------------------------------------------------------------------
CREATE TABLE `citas` (
  `ID_Citas`      INT     NOT NULL AUTO_INCREMENT,
  `Fecha`         DATE    NOT NULL,
  `Activo`        BOOLEAN NOT NULL DEFAULT TRUE,
  `ID_Clientes`   INT     NOT NULL,
  `ID_Tatuadores` INT     NOT NULL,
  `ID_Tatuajes`   INT     NOT NULL,
  PRIMARY KEY (`ID_Citas`),
  INDEX `idx_citas_cliente`  (`ID_Clientes`),
  INDEX `idx_citas_tatuador` (`ID_Tatuadores`),
  INDEX `idx_citas_tatuaje`  (`ID_Tatuajes`),
  INDEX `idx_citas_fecha`    (`Fecha`),
  CONSTRAINT `fk_citas_cliente`
    FOREIGN KEY (`ID_Clientes`)   REFERENCES `clientes`   (`ID_Clientes`),
  CONSTRAINT `fk_citas_tatuador`
    FOREIGN KEY (`ID_Tatuadores`) REFERENCES `tatuadores` (`ID_Tatuadores`),
  CONSTRAINT `fk_citas_tatuaje`
    FOREIGN KEY (`ID_Tatuajes`)   REFERENCES `tatuajes`   (`ID_Tatuajes`)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
--  Imágenes de trabajos de cada tatuador (Base64)
--  MEDIUMTEXT: VARCHAR(2000) se quedaba corto para imágenes reales.
-- ---------------------------------------------------------------------
CREATE TABLE `imagenestatus` (
  `ID_Imagen`     INT         NOT NULL AUTO_INCREMENT,
  `ID_Tatuadores` INT         NOT NULL,
  `Descripcion`   VARCHAR(45) NULL,
  `Imagenes`      MEDIUMTEXT  NULL,
  PRIMARY KEY (`ID_Imagen`),
  INDEX `idx_imagenes_tatuador` (`ID_Tatuadores`),
  CONSTRAINT `fk_imagenes_tatuador`
    FOREIGN KEY (`ID_Tatuadores`) REFERENCES `tatuadores` (`ID_Tatuadores`)
) ENGINE=InnoDB;

-- =====================================================================
--  Datos de ejemplo
-- =====================================================================

-- Contraseñas guardadas como hash BCrypt. Credenciales de DEMO (solo desarrollo):
--   juangarcia@example.com    / clave123
--   marialopez@example.com    / password456
--   pedromartinez@example.com / mipass
--   admin@estudiotattoo.com   / Admin1234   (rol ADMIN)
INSERT INTO clientes (Nombre, Apellidos, Telefono, Email, Password, Rol) VALUES
  ('Juan',  'García',   '123456789', 'juangarcia@example.com',    '$2a$10$LyI6H.o45T8bMspuXfnAOeP/ZOdvuJwBggAc0.tcsLROAcjuda84u', 'CLIENTE'),
  ('María', 'López',    '159752346', 'marialopez@example.com',    '$2a$10$VgMGvTP9Z.WqDZxiKOmh3ucBn2PhD2rExuI.IeGw8RacNlzDWxkdC', 'CLIENTE'),
  ('Pedro', 'Martínez', '987654321', 'pedromartinez@example.com', '$2a$10$8cLALky9gM7sqn/KrBTWveDHePoxj32f98Nxy1czrftO1MkqjVur6', 'CLIENTE'),
  ('Admin', 'Estudio',  NULL,        'admin@estudiotattoo.com',   '$2a$10$jgUzjxzQ4uqEwwD6o9TCj.ZGujz2RFmqNzREnXi.ESEeK/p795pqu', 'ADMIN');

INSERT INTO tatuadores (Nombre, Apellidos, Email, Especialidad, Descripcion, Activo) VALUES
  ('Ana', 'Rodríguez', 'anarodriguez@example.com', 'Acuarela',
   'Ana Rodríguez es una talentosa tatuadora especializada en el estilo de acuarela. Con más de 10 años de experiencia en el mundo del tatuaje, Ana ha perfeccionado su técnica para crear obras de arte vibrantes y llenas de vida, que parecen pintadas directamente sobre la piel. Su pasión por los colores y su habilidad para crear transiciones suaves y efectos de degradado hacen que sus tatuajes sean verdaderamente únicos y apreciados por sus clientes. Ana se inspira en la naturaleza y el arte contemporáneo, fusionando ambos mundos para ofrecer diseños personalizados que capturan la esencia y personalidad de cada cliente. Su atención meticulosa al detalle y su compromiso con la calidad aseguran que cada tatuaje no solo sea hermoso, sino también duradero y realizado con los más altos estándares de higiene y seguridad.',
   TRUE),
  ('Carlos', 'Gómez', 'carlosgomez@example.com', 'Blackwork',
   'Carlos Gómez es un destacado tatuador especializado en el estilo de Blackwork. Con una carrera que abarca una década, Carlos ha desarrollado una maestría única en el uso de tinta negra para crear tatuajes impactantes y duraderos. Su enfoque se caracteriza por la precisión en los detalles y la profundidad de los contrastes, logrando piezas que van desde patrones geométricos y mandalas hasta escenas complejas y abstractas. Carlos encuentra su inspiración en el arte tribal, el diseño contemporáneo y la naturaleza, fusionando estos elementos para ofrecer tatuajes que son tanto poderosos como elegantes. Su habilidad para trabajar con sombras, líneas gruesas y finas, y espacios negativos permite que cada tatuaje sea una obra de arte personalizada, adaptada a la visión y deseos de cada cliente.',
   TRUE),
  ('Sofía', 'Hernández', 'sofiahernandez@example.com', 'Realismo',
   'Sofía Hernández es una talentosa tatuadora especializada en el estilo de Realismo. Con 15 años de experiencia en el arte del tatuaje, Sofía ha desarrollado una habilidad excepcional para capturar la esencia de sus sujetos con una precisión asombrosa. Su dominio de los detalles y su capacidad para crear sombras y texturas realistas hacen que sus tatuajes parezcan cobrar vida en la piel. Inspirada por la belleza de la vida cotidiana y las complejidades del mundo natural, Sofía se dedica a transformar fotografías y recuerdos en impresionantes obras de arte. Desde retratos detallados hasta escenas complejas, su trabajo refleja una profunda comprensión de la luz, la sombra y la proporción, resultando en piezas que son tan realistas que parecen salirse del cuerpo.',
   FALSE);

-- Catálogo del estudio (sin creador). Precios = fórmula del backend:
--   Flor     color, 15.5 cm -> 60 + 15 + 30 = 105
--   Dragón   negro, 25.75 cm -> 60 + 30     =  90
--   Calavera color, 20 cm   -> 60 + 15 + 30 = 105
INSERT INTO tatuajes (Descripcion, Color, Tamano, Precio, ID_Clientes) VALUES
  ('Flor',     1, 15.50, 105.00, NULL),
  ('Dragón',   0, 25.75,  90.00, NULL),
  ('Calavera', 1, 20.00, 105.00, NULL);

INSERT INTO imagenestatus (ID_Tatuadores, Descripcion, Imagenes) VALUES
  (1, 'PixelPoder', 'iVBORw0KGgoAAAANSUhEUgAAAAIAAAACCAYAAABytg0kAAAAFklEQVR42mP8z/D/PwMDAwMjjAEAbYQF/x6W+AAAAABJRU5ErkJggg=='),
  (2, 'Emoji', 'iVBORw0KGgoAAAANSUhEUgAAABgAAAAYCAYAAADgdz34AAAABHNCSVQICAgIfAhkiAAAAAlwSFlzAAAApgAAAKYB3X3/OAAAABl0RVh0U29mdHdhcmUAd3d3Lmlua3NjYXBlLm9yZ5vuPBoAAANCSURBVEiJtZZPbBtFFMZ/M7ubXdtdb1xSFyeilBapySVU8h8OoFaooFSqiihIVIpQBKci6KEg9Q6H9kovIHoCIVQJJCKE1ENFjnAgcaSGC6rEnxBwA04Tx43t2FnvDAfjkNibxgHxnWb2e/u992bee7tCa00YFsffekFY+nUzFtjW0LrvjRXrCDIAaPLlW0nHL0SsZtVoaF98mLrx3pdhOqLtYPHChahZcYYO7KvPFxvRl5XPp1sN3adWiD1ZAqD6XYK1b/dvE5IWryTt2udLFedwc1+9kLp+vbbpoDh+6TklxBeAi9TL0taeWpdmZzQDry0AcO+jQ12RyohqqoYoo8RDwJrU+qXkjWtfi8Xxt58BdQuwQs9qC/afLwCw8tnQbqYAPsgxE1S6F3EAIXux2oQFKm0ihMsOF71dHYx+f3NND68ghCu1YIoePPQN1pGRABkJ6Bus96CutRZMydTl+TvuiRW1m3n0eDl0vRPcEysqdXn+jsQPsrHMquGeXEaY4Yk4wxWcY5V/9scqOMOVUFthatyTy8QyqwZ+kDURKoMWxNKr2EeqVKcTNOajqKoBgOE28U4tdQl5p5bwCw7BWquaZSzAPlwjlithJtp3pTImSqQRrb2Z8PHGigD4RZuNX6JYj6wj7O4TFLbCO/Mn/m8R+h6rYSUb3ekokRY6f/YukArN979jcW+V/S8g0eT/N3VN3kTqWbQ428m9/8k0P/1aIhF36PccEl6EhOcAUCrXKZXXWS3XKd2vc/TRBG9O5ELC17MmWubD2nKhUKZa26Ba2+D3P+4/MNCFwg59oWVeYhkzgN/JDR8deKBoD7Y+ljEjGZ0sosXVTvbc6RHirr2reNy1OXd6pJsQ+gqjk8VWFYmHrwBzW/n+uMPFiRwHB2I7ih8ciHFxIkd/3Omk5tCDV1t+2nNu5sxxpDFNx+huNhVT3/zMDz8usXC3ddaHBj1GHj/As08fwTS7Kt1HBTmyN29vdwAw+/wbwLVOJ3uAD1wi/dUH7Qei66PfyuRj4Ik9is+hglfbkbfR3cnZm7chlUWLdwmprtCohX4HUtlOcQjLYCu+fzGJH2QRKvP3UNz8bWk1qMxjGTOMThZ3kvgLI5AzFfo379UAAAAASUVORK5CYII=');

INSERT INTO citas (Fecha, Activo, ID_Clientes, ID_Tatuadores, ID_Tatuajes) VALUES
  ('2024-07-01', TRUE, 1, 2, 3),
  ('2024-07-05', TRUE, 2, 3, 1),
  ('2024-07-10', TRUE, 3, 1, 2);
