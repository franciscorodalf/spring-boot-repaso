package ies.ejemplo.libros.mapper;

import ies.ejemplo.libros.model.Libro;
import ies.ejemplo.libros.repository.entity.LibroEntity;

public final class LibroEntityMapper {
    private LibroEntityMapper() {
    }

    public static Libro toDomain(LibroEntity entity) {
        return new Libro(entity.getIdFila(), entity.getTituloFila(), entity.getAutorFila(), entity.getPaginasFila());
    }
}
