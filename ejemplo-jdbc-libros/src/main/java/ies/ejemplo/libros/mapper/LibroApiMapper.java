package ies.ejemplo.libros.mapper;

import ies.ejemplo.libros.controller.api.LibroRequest;
import ies.ejemplo.libros.controller.api.LibroResponse;
import ies.ejemplo.libros.controller.api.ResumenAutorResponse;
import ies.ejemplo.libros.model.DatosLibro;
import ies.ejemplo.libros.model.Libro;
import ies.ejemplo.libros.model.ResumenAutor;

public final class LibroApiMapper {
    private LibroApiMapper() {
    }

    public static DatosLibro toDomain(LibroRequest request) {
        return new DatosLibro(request.titulo(), request.autor(), request.paginas());
    }

    public static LibroResponse toApi(Libro libro) {
        return new LibroResponse(libro.getIdentificador(), libro.getTitulo(), libro.getAutor(), libro.getPaginas());
    }

    public static ResumenAutorResponse toApi(ResumenAutor resumen) {
        return new ResumenAutorResponse(resumen.autor(), resumen.totalLibros());
    }
}
