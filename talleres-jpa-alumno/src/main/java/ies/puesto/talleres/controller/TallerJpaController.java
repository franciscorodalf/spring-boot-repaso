package ies.puesto.talleres.controller;

import ies.puesto.talleres.api.TallerRequest;
import ies.puesto.talleres.api.TallerResponse;
import ies.puesto.talleres.mapper.TallerApiMapper;
import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;
import ies.puesto.talleres.service.ITallerService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/talleres")
public class TallerJpaController {

    private final ITallerService service;

    public TallerJpaController(ITallerService service) {
        this.service = service;
    }

    @GetMapping
    public List<TallerResponse> listar() {
        List<Taller> talleres = service.listar();

        List<TallerResponse> respuestas = new ArrayList<>();
        for (Taller taller : talleres) {
            respuestas.add(TallerApiMapper.toApi(taller));
        }
        return respuestas;
    }

    @GetMapping("/{id}")
    public ResponseEntity<TallerResponse> buscarPorId(@PathVariable @Min(1) long id) {
        Optional<Taller> resultado = service.buscarPorId(id);

        if (resultado.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        TallerResponse respuesta = TallerApiMapper.toApi(resultado.get());
        return ResponseEntity.ok(respuesta);
    }

    @PostMapping
    public ResponseEntity<TallerResponse> crear(@RequestBody @Valid TallerRequest request) {
        if (request.minParticipantes() > request.maxParticipantes()) {
            return ResponseEntity.badRequest().build();
        }

        DatosTaller datos = TallerApiMapper.toDomain(request);
        Taller creado = service.crear(datos);
        TallerResponse respuesta = TallerApiMapper.toApi(creado);

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TallerResponse> actualizar(
            @PathVariable @Min(1) long id,
            @RequestBody @Valid TallerRequest request) {

        if (request.minParticipantes() > request.maxParticipantes()) {
            return ResponseEntity.badRequest().build();
        }

        DatosTaller datos = TallerApiMapper.toDomain(request);
        Optional<Taller> actualizado = service.actualizar(id, datos);

        if (actualizado.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        TallerResponse respuesta = TallerApiMapper.toApi(actualizado.get());
        return ResponseEntity.ok(respuesta);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<TallerResponse> eliminar(@PathVariable @Min(1) long id) {
        boolean eliminado = service.eliminar(id);

        if (!eliminado) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/busquedas/nombre")
    public List<TallerResponse> buscarPorNombre(
            @RequestParam @NotBlank @Size(max = 120) String texto) {

        List<Taller> talleres = service.buscarPorNombre(texto);

        List<TallerResponse> respuestas = new ArrayList<>();
        for (Taller taller : talleres) {
            respuestas.add(TallerApiMapper.toApi(taller));
        }
        return respuestas;
    }

    @GetMapping("/busquedas/categoria-y-duracion")
    public List<TallerResponse> buscarPorCategoriaYDuracion(
            @RequestParam @NotBlank @Size(max = 60) String categoria,
            @RequestParam @Min(1) @Max(600) int maxMinutos) {

        List<Taller> talleres = service.buscarPorCategoriaYDuracion(categoria, maxMinutos);

        List<TallerResponse> respuestas = new ArrayList<>();
        for (Taller taller : talleres) {
            respuestas.add(TallerApiMapper.toApi(taller));
        }
        return respuestas;
    }

    @GetMapping("/busquedas/mas-barato-para-grupo")
    public ResponseEntity<TallerResponse> buscarMasBaratoParaGrupo(
            @RequestParam() @Min(1) @Max(20) int participantes,
            @RequestParam() @Min(1) @Max(600) int maxMinutos) {

        Optional<Taller> resultado = service.buscarMasBaratoParaGrupo(participantes, maxMinutos);

        if (resultado.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        TallerResponse respuesta = TallerApiMapper.toApi(resultado.get());
        return ResponseEntity.ok(respuesta);
    }
}
