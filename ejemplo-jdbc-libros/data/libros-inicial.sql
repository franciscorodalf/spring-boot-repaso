BEGIN;

CREATE TABLE libros (
    id INTEGER PRIMARY KEY,
    titulo TEXT NOT NULL,
    autor TEXT NOT NULL,
    paginas INTEGER NOT NULL
) STRICT;

INSERT INTO libros (titulo, autor, paginas) VALUES
    ('El mar de Ana', 'Ana Ruiz', 300),
    ('La isla', 'Luis Gil', 150),
    ('El mar de fondo', 'Ana Ruiz', 450),
    ('Noche', 'Luis Gil', 150),
    ('Mapas', 'Eva Sol', 90);

COMMIT;
