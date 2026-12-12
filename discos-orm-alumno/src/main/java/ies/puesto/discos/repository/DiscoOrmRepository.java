package ies.puesto.discos.repository;

import ies.puesto.discos.entity.DiscoEntity;
import ies.puesto.discos.mapper.DiscoDominioMapper;
import ies.puesto.discos.mapper.DiscoEntityMapper;
import ies.puesto.discos.model.DatosDisco;
import ies.puesto.discos.model.Disco;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Qualifier("discoRepository")
@Transactional(readOnly = true)
public class DiscoOrmRepository implements IDiscoRepository {
    private final IDiscoJpaRepository jpa;

    public DiscoOrmRepository(IDiscoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Disco> listar() {
        List<DiscoEntity> listEntity = jpa.findAllByOrderByIdDiscoAsc();
        List<Disco> listDisco = new ArrayList<>();

        for (DiscoEntity discoEntity : listEntity) {
            listDisco.add(DiscoEntityMapper.toDomain(discoEntity));
        }
        return listDisco;
    }

    @Override
    public Optional<Disco> buscarPorId(long id) {
        return jpa.findById(id).map(DiscoEntityMapper::toDomain);
    }

    @Override
    @Transactional
    public Disco crear(DatosDisco datos) {
        DiscoEntity discoEntity = jpa.save(DiscoEntityMapper.toEntity(datos));
        return DiscoEntityMapper.toDomain(discoEntity);
    }

    @Override
    @Transactional
    public Optional<Disco> actualizar(long id, DatosDisco datos) {
        if (jpa.findById(id).isEmpty()) {
            return Optional.empty();
        }

        Disco disco = DiscoDominioMapper.aDisco(id, datos);
        DiscoEntity discoEntity = jpa.save(DiscoEntityMapper.toEntity(disco));
        return Optional.of(DiscoEntityMapper.toDomain(discoEntity));

    }

    @Override
    @Transactional
    public boolean eliminar(long id) {
        if (!jpa.findById(id).isEmpty()) {
            return false;
        }
        jpa.deleteById(id);
        return true;
    }

    @Override
    public List<Disco> buscarPorTitulo(String texto) {
        List<DiscoEntity> listEntity = jpa.findByTituloDiscoContainingOrderByIdDiscoAsc(texto);
        List<Disco> listDisco = new ArrayList<>();

        for (DiscoEntity discoEntity : listEntity) {
            listDisco.add(DiscoEntityMapper.toDomain(discoEntity));
        }
        return listDisco;
    }

    @Override
    public List<Disco> buscarPorGeneroYAnios(String genero, int desde, int hasta) {
        throw new UnsupportedOperationException("Pendiente de implementar");

    }

    @Override
    public Optional<Disco> buscarMasBaratoDeArtista(String artista) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<Disco> buscarConMinimoDeCanciones(int minimo) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
