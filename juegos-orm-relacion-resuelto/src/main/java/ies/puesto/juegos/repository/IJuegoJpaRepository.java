package ies.puesto.juegos.repository;

import ies.puesto.juegos.entity.JuegoEntity;
import ies.puesto.juegos.model.ResumenCategoria;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IJuegoJpaRepository extends JpaRepository<JuegoEntity, Long> {

    List<JuegoEntity> findAllByOrderByIdFilaAsc();

    List<JuegoEntity> findByNombreFilaContainingOrderByIdFilaAsc(String texto);

    List<JuegoEntity> findByCategoriaFilaNombreCategoriaOrderByIdFilaAsc(String nombreCategoria);

    List<JuegoEntity> findByPrecioFilaBetweenAndDuracionFilaLessThanEqualOrderByPrecioFilaAscIdFilaAsc(
            int precioMinimo, int precioMaximo, int duracionMaxima);

    Optional<JuegoEntity> findFirstByCategoriaFilaIdCategoriaOrderByDuracionFilaAscIdFilaAsc(Long idCategoria);

    long countByCategoriaFilaIdCategoria(Long idCategoria);

    @Query("SELECT j FROM JuegoEntity j "
            + "WHERE j.minJugadoresFila <= :jugadores AND j.maxJugadoresFila >= :jugadores "
            + "ORDER BY j.idFila ASC")
    List<JuegoEntity> buscarParaGrupo(@Param("jugadores") int jugadores);

    @Query("SELECT new ies.puesto.juegos.model.ResumenCategoria(c.nombreCategoria, COUNT(j)) "
            + "FROM JuegoEntity j JOIN j.categoriaFila c "
            + "GROUP BY c.idCategoria, c.nombreCategoria "
            + "HAVING COUNT(j) >= :minimo "
            + "ORDER BY COUNT(j) DESC, c.nombreCategoria ASC")
    List<ResumenCategoria> resumirCategorias(@Param("minimo") long minimo);
}
