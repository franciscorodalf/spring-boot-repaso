package ies.puesto.juegos.service;

import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.ResumenCategoria;
import ies.puesto.juegos.repository.IJuegoRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service("juegoService")
public class JuegoService implements IJuegoService {
    private final IJuegoRepository repositorio;

    public JuegoService(@Qualifier("juegoOrmRepository") IJuegoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public List<Juego> listar() {
        return repositorio.listar();
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        return repositorio.buscarPorId(id);
    }

    @Override
    public Optional<Juego> crear(DatosJuego datos) {
        return repositorio.crear(datos);
    }

    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        return repositorio.actualizar(id, datos);
    }

    @Override
    public boolean eliminar(long id) {
        return repositorio.eliminar(id);
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        return repositorio.buscarPorNombre(texto);
    }

    @Override
    public List<Juego> buscarPorCategoria(String nombreCategoria) {
        return repositorio.buscarPorCategoria(nombreCategoria);
    }

    @Override
    public List<Juego> buscarPorPrecioYDuracion(int precioMinimo, int precioMaximo, int duracionMaxima) {
        return repositorio.buscarPorPrecioYDuracion(precioMinimo, precioMaximo, duracionMaxima);
    }

    @Override
    public List<Juego> buscarParaGrupo(int jugadores) {
        return repositorio.buscarParaGrupo(jugadores);
    }

    @Override
    public Optional<Juego> buscarMasCortoDeCategoria(long categoriaId) {
        return repositorio.buscarMasCortoDeCategoria(categoriaId);
    }

    @Override
    public long contarDeCategoria(long categoriaId) {
        return repositorio.contarDeCategoria(categoriaId);
    }

    @Override
    public List<ResumenCategoria> resumirCategorias(int minimo) {
        return repositorio.resumirCategorias(minimo);
    }
}
