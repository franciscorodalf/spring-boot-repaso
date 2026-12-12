BEGIN;

DROP TABLE IF EXISTS juegos;
DROP TABLE IF EXISTS categorias;

CREATE TABLE categorias (
    id INTEGER PRIMARY KEY,
    nombre TEXT NOT NULL UNIQUE CHECK (length(trim(nombre)) BETWEEN 1 AND 60),
    descripcion TEXT NOT NULL CHECK (length(trim(descripcion)) BETWEEN 1 AND 200)
) STRICT;

CREATE TABLE juegos (
    id INTEGER PRIMARY KEY,
    nombre TEXT NOT NULL CHECK (length(trim(nombre)) BETWEEN 1 AND 120),
    precio_centimos INTEGER NOT NULL CHECK (precio_centimos BETWEEN 0 AND 1000000),
    min_jugadores INTEGER NOT NULL CHECK (min_jugadores BETWEEN 1 AND 20),
    max_jugadores INTEGER NOT NULL CHECK (max_jugadores BETWEEN min_jugadores AND 20),
    duracion_minutos INTEGER NOT NULL CHECK (duracion_minutos BETWEEN 1 AND 600),
    categoria_id INTEGER NOT NULL REFERENCES categorias (id)
) STRICT;

INSERT INTO categorias (id, nombre, descripcion) VALUES
    (1, 'Estrategia', 'Juegos de planificar y gestionar recursos'),
    (2, 'Cooperativo', 'Todos los jugadores juegan juntos contra el juego'),
    (3, 'Familiar', 'Reglas sencillas y partidas cortas'),
    (4, 'Deducción', 'Hay que descubrir información oculta'),
    (5, 'Party', 'Juegos para grupos grandes');

INSERT INTO juegos (
    id, nombre, precio_centimos, min_jugadores, max_jugadores, duracion_minutos, categoria_id
) VALUES
    (1, 'Isla de Bruma', 3500, 2, 4, 75, 1),
    (2, 'Puertos de Bruma', 2900, 2, 5, 60, 1),
    (3, 'Misión Lunar', 2900, 1, 4, 45, 2),
    (4, 'Rescate Polar', 4200, 2, 6, 90, 2),
    (5, 'Bosque de Dados', 1800, 2, 4, 30, 3),
    (6, 'Carrera de Cometas', 1500, 2, 6, 25, 3),
    (7, 'Enigma de Medianoche', 2300, 3, 5, 45, 4),
    (8, 'Frontera de Bruma', 3100, 2, 4, 60, 1),
    (9, 'Nido de papel', 1500, 2, 5, 35, 3),
    (10, 'Rutas del viento', 2900, 2, 5, 60, 1);

COMMIT;
