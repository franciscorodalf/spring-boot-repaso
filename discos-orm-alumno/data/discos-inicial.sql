BEGIN;

DROP TABLE IF EXISTS discos;

CREATE TABLE discos (
    id INTEGER PRIMARY KEY,
    titulo TEXT NOT NULL CHECK (length(trim(titulo)) BETWEEN 1 AND 120),
    artista TEXT NOT NULL CHECK (length(trim(artista)) BETWEEN 1 AND 80),
    genero TEXT NOT NULL CHECK (length(trim(genero)) BETWEEN 1 AND 40),
    anio_publicacion INTEGER NOT NULL CHECK (anio_publicacion BETWEEN 1900 AND 2100),
    precio_centimos INTEGER NOT NULL CHECK (precio_centimos BETWEEN 0 AND 1000000),
    num_canciones INTEGER NOT NULL CHECK (num_canciones BETWEEN 1 AND 100)
) STRICT;

INSERT INTO discos (
    id, titulo, artista, genero, anio_publicacion, precio_centimos, num_canciones
) VALUES
    (1, 'Luces del Norte', 'Aurora Vega', 'Pop', 2015, 1599, 12),
    (2, 'Noches de Neón', 'Los Cometas', 'Rock', 1978, 1899, 10),
    (3, 'Ciudad de Piedra', 'Los Cometas', 'Rock', 1974, 1299, 9),
    (4, 'Viento Azul', 'Marea Baja', 'Jazz', 1962, 2199, 7),
    (5, 'Ruta Infinita', 'Los Cometas', 'Rock', 1981, 1299, 11),
    (6, 'Luces de Cristal', 'Aurora Vega', 'Pop', 2019, 1799, 14),
    (7, 'Eco del Valle', 'Marea Baja', 'Jazz', 1975, 1999, 6),
    (8, 'Tormenta Eléctrica', 'Voltio', 'Rock', 1974, 1499, 12),
    (9, 'Última Luz', 'Voltio', 'Rock', 1979, 1599, 8),
    (10, 'Sombras de Jazz', 'Marea Baja', 'Jazz', 1970, 2499, 5);

COMMIT;
