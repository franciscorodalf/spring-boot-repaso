package ies.puesto.juegos.repository;

import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.ResumenCategoria;

import java.util.List;
import java.util.Optional;

public interface IJuegoRepository {
    List<Juego> listar();

    Optional<Juego> buscarPorId(long id);

    Optional<Juego> crear(DatosJuego datos);

    Optional<Juego> actualizar(long id, DatosJuego datos);

    boolean eliminar(long id);

    List<Juego> buscarPorNombre(String texto);

    List<Juego> buscarPorCategoria(String nombreCategoria);

    List<Juego> buscarPorPrecioYDuracion(int precioMinimo, int precioMaximo, int duracionMaxima);

    List<Juego> buscarParaGrupo(int jugadores);

    Optional<Juego> buscarMasCortoDeCategoria(long categoriaId);

    long contarDeCategoria(long categoriaId);

    List<ResumenCategoria> resumirCategorias(int minimo);
}
