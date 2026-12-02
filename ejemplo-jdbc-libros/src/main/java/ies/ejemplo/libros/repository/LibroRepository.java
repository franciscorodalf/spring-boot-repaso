package ies.ejemplo.libros.repository;

import ies.ejemplo.libros.model.Libro;
import ies.ejemplo.libros.model.NuevoLibro;
import ies.ejemplo.libros.model.ResumenAutor;

import java.util.List;
import java.util.Optional;

public interface LibroRepository {
    List<Libro> listar();
    Optional<Libro> buscarPorId(long id);
    Libro crear(NuevoLibro libro);
    boolean actualizar(Libro libro);
    boolean eliminar(long id);
    List<Libro> buscarPorTitulo(String texto);
    List<Libro> buscarPorPaginas(int desde, int hasta);
    Optional<Libro> buscarMasLargoDeAutor(String autor);
    List<ResumenAutor> buscarAutoresConMinimoDeLibros(int minimo);
}
