package ies.puesto.discos.controller;

import ies.puesto.discos.api.DiscoRequest;
import ies.puesto.discos.api.DiscoResponse;
import ies.puesto.discos.api.ResumenArtistaResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

public class DiscoOrmController {

    public List<DiscoResponse> listar() {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public ResponseEntity<?> buscarPorId(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public ResponseEntity<?> crear(DiscoRequest request) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public ResponseEntity<?> actualizar(long id, DiscoRequest request) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public ResponseEntity<?> eliminar(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public List<DiscoResponse> buscarPorNombreDeArtista(String texto) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public List<DiscoResponse> buscarPorPaisYGenero(String pais, String genero) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public ResponseEntity<?> buscarMasBaratoDeArtista(long artistaId) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public List<ResumenArtistaResponse> resumirArtistasConMinimoDeDiscos(int minimo) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
