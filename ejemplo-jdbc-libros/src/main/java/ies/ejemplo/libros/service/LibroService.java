package ies.ejemplo.libros.service;

import ies.ejemplo.libros.mapper.LibroDominioMapper;
import ies.ejemplo.libros.model.DatosLibro;
import ies.ejemplo.libros.model.Libro;
import ies.ejemplo.libros.model.ResumenAutor;
import ies.ejemplo.libros.repository.LibroRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LibroService implements ILibroService {
    private final LibroRepository repositorio;

    public LibroService(LibroRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public List<Libro> listar() {
        return repositorio.listar();
    }

    @Override
    public Optional<Libro> buscarPorId(long id) {
        return repositorio.buscarPorId(id);
    }

    @Override
    public Libro crear(DatosLibro datos) {
        return repositorio.crear(LibroDominioMapper.aNuevoLibro(datos));
    }

    @Override
    public Optional<Libro> actualizar(long id, DatosLibro datos) {
        Libro libro = LibroDominioMapper.aLibro(id, datos);
        if (repositorio.actualizar(libro)) {
            return Optional.of(libro);
        }
        return Optional.empty();
    }

    @Override
    public boolean eliminar(long id) {
        return repositorio.eliminar(id);
    }

    @Override
    public List<Libro> buscarPorTitulo(String texto) {
        return repositorio.buscarPorTitulo(texto);
    }

    @Override
    public List<Libro> buscarPorPaginas(int desde, int hasta) {
        return repositorio.buscarPorPaginas(desde, hasta);
    }

    @Override
    public Optional<Libro> buscarMasLargoDeAutor(String autor) {
        return repositorio.buscarMasLargoDeAutor(autor);
    }

    @Override
    public List<ResumenAutor> buscarAutoresConMinimoDeLibros(int minimo) {
        return repositorio.buscarAutoresConMinimoDeLibros(minimo);
    }
}
