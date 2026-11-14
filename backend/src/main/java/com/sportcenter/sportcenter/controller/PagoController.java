package com.sportcenter.sportcenter.controller;

import com.sportcenter.sportcenter.dto.PagoRequest;
import com.sportcenter.sportcenter.dto.PagoResponse;
import com.sportcenter.sportcenter.service.PagoService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @GetMapping
    public ResponseEntity<List<PagoResponse>> listar() {
        return ResponseEntity.ok(pagoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PagoResponse> buscar(
            @PathVariable Integer id) {

        return ResponseEntity.ok(pagoService.buscar(id));
    }

    @PatchMapping("/{id}/confirmar")
    public ResponseEntity<PagoResponse> confirmar(
            @PathVariable Integer id,
            @Valid @RequestBody PagoRequest request) {

        return ResponseEntity.ok(
                pagoService.confirmar(id, request)
        );
    }
}