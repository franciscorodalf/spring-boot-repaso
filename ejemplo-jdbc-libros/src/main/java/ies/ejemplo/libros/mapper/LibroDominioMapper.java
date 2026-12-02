package ies.ejemplo.libros.mapper;

import ies.ejemplo.libros.model.DatosLibro;
import ies.ejemplo.libros.model.Libro;
import ies.ejemplo.libros.model.NuevoLibro;

public final class LibroDominioMapper {
    private LibroDominioMapper() {
    }

    public static NuevoLibro aNuevoLibro(DatosLibro datos) {
        return new NuevoLibro(datos.tituloSolicitado(), datos.autorSolicitado(), datos.paginasSolicitadas());
    }

    public static Libro aLibro(long id, DatosLibro datos) {
        return new Libro(id, datos.tituloSolicitado(), datos.autorSolicitado(), datos.paginasSolicitadas());
    }
}
