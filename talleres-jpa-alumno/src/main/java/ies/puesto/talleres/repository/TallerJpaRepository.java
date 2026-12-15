package ies.puesto.talleres.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import ies.puesto.talleres.entity.TallerEntity;
import ies.puesto.talleres.mapper.TallerEntityMapper;
import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;

@Repository
@Qualifier("tallerJpaRepository")
@Transactional(readOnly = true)
public class TallerJpaRepository implements ITallerRepository {

    private final TallerSpringDataRepository jpa;

    public TallerJpaRepository(TallerSpringDataRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Taller> listar() {
        List<TallerEntity> listeEntities = jpa.findAll();
        List<Taller> listTaller = new ArrayList<>();

        for (TallerEntity tallerEntity : listeEntities) {
            listTaller.add(TallerEntityMapper.toDomain(tallerEntity));
        }

        return listTaller;
    }

    @Override
    public Optional<Taller> buscarPorId(long id) {
        return jpa.findById(id).map(TallerEntityMapper::toDomain);
    }

    @Override
    @Transactional
    public long crear(DatosTaller datos) {
        TallerEntity tallerEntity = jpa.save(TallerEntityMapper.toEntity(datos));
        return tallerEntity.getId();
    }

    @Override
    @Transactional
    public Optional<Taller> actualizar(long id, DatosTaller datos) {
        Optional<TallerEntity> existente = jpa.findById(id);

        if (existente.isEmpty()) {
            return Optional.empty();
        }

        TallerEntity entidad = existente.get();
        TallerEntityMapper.actualizarEntidad(entidad, datos);
        TallerEntity guardada = jpa.save(entidad);

        return Optional.of(TallerEntityMapper.toDomain(guardada));
    }

    @Override
    @Transactional
    public boolean eliminar(long id) {
        return jpa.eliminarPorId(id) > 0;
    }

    @Override
    public List<Taller> buscarPorNombre(String texto) {
        List<TallerEntity> listeEntities = jpa.buscarPorNombreLiteral(texto);
        List<Taller> listTaller = new ArrayList<>();

        for (TallerEntity tallerEntity : listeEntities) {
            listTaller.add(TallerEntityMapper.toDomain(tallerEntity));
        }

        return listTaller;
    }

    @Override
    public List<Taller> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        List<TallerEntity> listeEntities = jpa.buscarPorCategoriaYDuracion(categoria, maxMinutos);
        List<Taller> listTaller = new ArrayList<>();

        for (TallerEntity tallerEntity : listeEntities) {
            listTaller.add(TallerEntityMapper.toDomain(tallerEntity));
        }

        return listTaller;
    }

    @Override
    public Optional<Taller> buscarMasBaratoParaGrupo(int participantes, int maxMinutos) {
        Pageable pagina = PageRequest.of(0, 1);
        List<TallerEntity> candidatos = jpa.buscarCandidatosParaGrupo(participantes, maxMinutos, pagina);

        if (candidatos.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(TallerEntityMapper.toDomain(candidatos.get(0)));
    }
}
