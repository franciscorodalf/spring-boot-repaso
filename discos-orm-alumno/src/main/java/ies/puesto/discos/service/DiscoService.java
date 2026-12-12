package ies.puesto.discos.service;

import ies.puesto.discos.model.DatosDisco;
import ies.puesto.discos.model.Disco;
import ies.puesto.discos.repository.IDiscoRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
@Qualifier("discoService")
public class DiscoService implements IDiscoService {

    private final IDiscoRepository repository;

    public DiscoService(@Qualifier("discoRepository")IDiscoRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Disco> listar() {
      return repository.listar();
    }

    @Override
    public Optional<Disco> buscarPorId(long id) {
        return repository.buscarPorId(id);
    }

    @Override
    public Disco crear(DatosDisco datos) {
        return repository.crear(datos);
    }

    @Override
    public Optional<Disco> actualizar(long id, DatosDisco datos) {
        return repository.actualizar(id, datos);
    }

    @Override
    public boolean eliminar(long id) {
        return repository.eliminar(id);
    }

    @Override
    public List<Disco> buscarPorTitulo(String texto) {
        throw new UnsupportedOperationException("Pendiente de implementar");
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
