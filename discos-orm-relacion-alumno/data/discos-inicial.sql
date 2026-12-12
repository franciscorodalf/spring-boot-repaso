BEGIN;

DROP TABLE IF EXISTS discos;
DROP TABLE IF EXISTS artistas;

CREATE TABLE artistas (
    id INTEGER PRIMARY KEY,
    nombre TEXT NOT NULL UNIQUE CHECK (length(trim(nombre)) BETWEEN 1 AND 80),
    pais TEXT NOT NULL CHECK (length(trim(pais)) BETWEEN 1 AND 60),
    anio_inicio INTEGER NOT NULL CHECK (anio_inicio BETWEEN 1900 AND 2100)
) STRICT;

CREATE TABLE discos (
    id INTEGER PRIMARY KEY,
    titulo TEXT NOT NULL CHECK (length(trim(titulo)) BETWEEN 1 AND 120),
    genero TEXT NOT NULL CHECK (length(trim(genero)) BETWEEN 1 AND 40),
    anio_publicacion INTEGER NOT NULL CHECK (anio_publicacion BETWEEN 1900 AND 2100),
    precio_centimos INTEGER NOT NULL CHECK (precio_centimos BETWEEN 0 AND 1000000),
    num_canciones INTEGER NOT NULL CHECK (num_canciones BETWEEN 1 AND 100),
    artista_id INTEGER NOT NULL REFERENCES artistas (id)
) STRICT;

INSERT INTO artistas (id, nombre, pais, anio_inicio) VALUES
    (1, 'Aurora Vega', 'Chile', 2010),
    (2, 'Los Cometas', 'Argentina', 1970),
    (3, 'Marea Baja', 'Uruguay', 1958),
    (4, 'Voltio', 'Argentina', 1972),
    (5, 'Sol de Invierno', 'Chile', 2020);

INSERT INTO discos (
    id, titulo, genero, anio_publicacion, precio_centimos, num_canciones, artista_id
) VALUES
    (1, 'Luces del Norte', 'Pop', 2015, 1599, 12, 1),
    (2, 'Noches de Neón', 'Rock', 1978, 1899, 10, 2),
    (3, 'Ciudad de Piedra', 'Rock', 1974, 1299, 9, 2),
    (4, 'Viento Azul', 'Jazz', 1962, 2199, 7, 3),
    (5, 'Ruta Infinita', 'Rock', 1981, 1299, 11, 2),
    (6, 'Luces de Cristal', 'Pop', 2019, 1799, 14, 1),
    (7, 'Eco del Valle', 'Jazz', 1975, 1999, 6, 3),
    (8, 'Tormenta Eléctrica', 'Rock', 1974, 1499, 12, 4),
    (9, 'Última Luz', 'Rock', 1979, 1599, 8, 4),
    (10, 'Sombras de Jazz', 'Jazz', 1970, 2499, 5, 3);

COMMIT;
