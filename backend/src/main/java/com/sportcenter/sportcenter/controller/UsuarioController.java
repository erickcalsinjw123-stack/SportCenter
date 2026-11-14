package com.sportcenter.sportcenter.controller;

import com.sportcenter.sportcenter.dto.UsuarioRequest;
import com.sportcenter.sportcenter.dto.UsuarioResponse;
import com.sportcenter.sportcenter.dto.UsuarioEstadoRequest;
import com.sportcenter.sportcenter.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar() {
        return ResponseEntity.ok(usuarioService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscar(@PathVariable Integer id) {
        return ResponseEntity.ok(usuarioService.buscar(id));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> registrar(
            @Valid @RequestBody UsuarioRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usuarioService.registrar(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody UsuarioRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                usuarioService.actualizar(
                        id,
                        request,
                        authentication.getName()
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Integer id,
            Authentication authentication) {

        usuarioService.eliminar(id, authentication.getName());

        return ResponseEntity.noContent().build();
    }

    // Se conserva el endpoint anterior por compatibilidad
    @PatchMapping("/{id}/estado")
    public ResponseEntity<UsuarioResponse> cambiarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody UsuarioEstadoRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                usuarioService.cambiarEstado(
                        id,
                        request.getEstado(),
                        authentication.getName()
                )
        );
    }
}