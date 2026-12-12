package ies.puesto.talleres.repository;

import ies.puesto.talleres.entity.TallerEntity;
import jakarta.transaction.Transactional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Nota: Construye las query para cada una de las operaciones de busqueda
 * especificas
 * TallerSpringDataRepository
 */

public interface TallerSpringDataRepository extends JpaRepository<TallerEntity, Long> {

    @Query("select t from TallerEntity t where locate(:texto, t.nombre) > 0")
    List<TallerEntity> buscarPorNombreLiteral(@Param("texto") String texto);

    @Query("select t from TallerEntity t where t.categoria = :categoria and t.duracionMinutos <= :maxMinutos order by t.duracionMinutos asc, t.id asc")
    List<TallerEntity> buscarPorCategoriaYDuracion(@Param("categoria") String categoria,
            @Param("maxMinutos") int maxMinutos);

    default List<TallerEntity> buscarCandidatosParaGrupo(int participantes, int maxMinutos, Pageable pagina) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Modifying
    @Query("delete from TallerEntity t where t.id = :id")
    int eliminarPorId(@Param("id") long id);
}
