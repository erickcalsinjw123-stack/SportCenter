
package com.sportcenter.sportcenter.controller;

import com.sportcenter.sportcenter.dto.CanchaRequest;
import com.sportcenter.sportcenter.dto.CanchaResponse;
import com.sportcenter.sportcenter.service.CanchaService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/canchas")
public class CanchaController {

    private final CanchaService canchaService;

    public CanchaController(CanchaService canchaService) {
        this.canchaService = canchaService;
    }

    @GetMapping
    public ResponseEntity<List<CanchaResponse>> listarCanchas() {
        return ResponseEntity.ok(canchaService.listarCanchas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CanchaResponse> buscarPorId(
            @PathVariable Integer id) {

        return ResponseEntity.ok(canchaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<CanchaResponse> registrarCancha(
            @Valid @RequestBody CanchaRequest request) {

        CanchaResponse cancha = canchaService.registrarCancha(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(cancha);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CanchaResponse> actualizarCancha(
            @PathVariable Integer id,
            @Valid @RequestBody CanchaRequest request) {

        return ResponseEntity.ok(
                canchaService.actualizarCancha(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCancha(
            @PathVariable Integer id) {

        canchaService.eliminarCancha(id);

        return ResponseEntity.noContent().build();
    }
}
