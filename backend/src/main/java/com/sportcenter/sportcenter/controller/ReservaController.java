package com.sportcenter.sportcenter.controller;

import com.sportcenter.sportcenter.dto.ReservaRequest;
import com.sportcenter.sportcenter.dto.ReservaResponse;
import com.sportcenter.sportcenter.service.ReservaService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    public ResponseEntity<List<ReservaResponse>> listar() {
        return ResponseEntity.ok(reservaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaResponse> buscar(
            @PathVariable Integer id) {

        return ResponseEntity.ok(reservaService.buscar(id));
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> registrar(
            @Valid @RequestBody ReservaRequest request,
            Authentication authentication) {

        ReservaResponse reserva = reservaService.registrar(
                request,
                authentication.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(reserva);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservaResponse> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ReservaRequest request) {

        return ResponseEntity.ok(
                reservaService.actualizar(id, request)
        );
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Void> cancelar(
            @PathVariable Integer id) {

        reservaService.cancelar(id);

        return ResponseEntity.noContent().build();
    }
}
