package ies.puesto.discos.controller;

import ies.puesto.discos.api.DiscoRequest;
import ies.puesto.discos.api.DiscoResponse;
import ies.puesto.discos.mapper.DiscoApiMapper;
import ies.puesto.discos.model.Disco;
import ies.puesto.discos.service.IDiscoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/discos")
@Tag(name = "Orm", description = "Api con un crud basico de orm")
public class DiscoOrmController {
    public final IDiscoService service;

    public DiscoOrmController(@Qualifier("discoService") IDiscoService service) {
        this.service = service;
    }

    @Operation(summary = "Listar todos los discos")
    @ApiResponse(responseCode = "200", description = "Lista de discos, vacía si no hay ninguno")
    @GetMapping
    public List<DiscoResponse> listar() {
        return service.listar().stream().map(DiscoApiMapper::toApi).toList();
    }

    @Operation(summary = "Buscar un disco por su id")
    @ApiResponse(responseCode = "200", description = "disco encontrada")
    @ApiResponse(responseCode = "404", description = "No existe ningun disco con ese id")
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable @Positive long id) {
        return ResponseEntity.of(service.buscarPorId(id).map(DiscoApiMapper::toApi));
    }

    @Operation(summary = "Crear un disco")
    @ApiResponse(responseCode = "201", description = "disco creado, con su URL en la cabecera Location")
    @ApiResponse(responseCode = "400", description = "El título está vacío")
    @PostMapping
    public ResponseEntity<DiscoResponse> crear(@Valid @RequestBody DiscoRequest request) {
        Disco discoCreado = service.crear(DiscoApiMapper.toDomain(request));
        URI uri = URI.create("/api/v1/discos/" + discoCreado.getIdentificador());
        return ResponseEntity.created(uri).body(DiscoApiMapper.toApi(discoCreado));
    }

    @Operation(summary = "Cambiar el título de un disco")
    @ApiResponse(responseCode = "200", description = "disco actualizado")
    @ApiResponse(responseCode = "400", description = "El título está vacío")
    @ApiResponse(responseCode = "404", description = "No existe ningun disco con ese id")
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable @Positive long id, @Valid @RequestBody DiscoRequest request) {
        return ResponseEntity.of(service.actualizar(id, DiscoApiMapper.toDomain(request)).map(DiscoApiMapper::toApi));
    }

    @Operation(summary = "Eliminar un disco")
    @ApiResponse(responseCode = "204", description = "disco eliminado")
    @ApiResponse(responseCode = "404", description = "No existe ningun disco con ese id")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable @Positive long id) {
        if (service.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    public List<DiscoResponse> buscarPorTitulo(String texto) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public List<DiscoResponse> buscarPorGeneroYAnios(String genero, int desde, int hasta) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public ResponseEntity<?> buscarMasBaratoDeArtista(String artista) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public List<DiscoResponse> buscarConMinimoDeCanciones(int minimo) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
