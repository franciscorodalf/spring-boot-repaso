package ies.puesto.discos.service;

import ies.puesto.discos.model.DatosDisco;
import ies.puesto.discos.model.Disco;
import ies.puesto.discos.model.ResumenArtista;

import java.util.List;
import java.util.Optional;

public class DiscoService implements IDiscoService {

    @Override
    public List<Disco> listar() {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Disco> buscarPorId(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Disco> crear(DatosDisco datos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Disco> actualizar(long id, DatosDisco datos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public boolean eliminar(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<Disco> buscarPorNombreDeArtista(String texto) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<Disco> buscarPorPaisYGenero(String pais, String genero) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Disco> buscarMasBaratoDeArtista(long artistaId) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<ResumenArtista> resumirArtistasConMinimoDeDiscos(int minimo) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
