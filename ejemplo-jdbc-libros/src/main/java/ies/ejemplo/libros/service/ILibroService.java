package ies.ejemplo.libros.service;

import ies.ejemplo.libros.model.DatosLibro;
import ies.ejemplo.libros.model.Libro;
import ies.ejemplo.libros.model.ResumenAutor;

import java.util.List;
import java.util.Optional;

public interface ILibroService {
    List<Libro> listar();
    Optional<Libro> buscarPorId(long id);
    Libro crear(DatosLibro datos);
    Optional<Libro> actualizar(long id, DatosLibro datos);
    boolean eliminar(long id);
    List<Libro> buscarPorTitulo(String texto);
    List<Libro> buscarPorPaginas(int desde, int hasta);
    Optional<Libro> buscarMasLargoDeAutor(String autor);
    List<ResumenAutor> buscarAutoresConMinimoDeLibros(int minimo);
}
