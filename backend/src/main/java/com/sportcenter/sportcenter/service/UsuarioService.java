package com.sportcenter.sportcenter.service;

import com.sportcenter.sportcenter.dao.UsuarioDAO;
import com.sportcenter.sportcenter.dao.ReservaDAO;
import com.sportcenter.sportcenter.dto.UsuarioRequest;
import com.sportcenter.sportcenter.dto.UsuarioResponse;
import com.sportcenter.sportcenter.entity.Usuario;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioDAO usuarioRepository;
    private final ReservaDAO reservaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioDAO usuarioRepository,
            ReservaDAO reservaRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.reservaRepository = reservaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    public UsuarioResponse buscar(Integer id) {
        Usuario usuario = obtenerUsuario(id);
        return convertirRespuesta(usuario);
    }

    public UsuarioResponse registrar(UsuarioRequest request) {

        String nombre = request.getNombreUsuario().trim();

        if (usuarioRepository.existsByNombreUsuario(nombre)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El nombre de usuario ya está registrado"
            );
        }

        if (request.getContrasena() == null
                || !PasswordValidator.esValida(request.getContrasena())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener mínimo 8 caracteres, una mayúscula, una minúscula, un número y un carácter especial"
            );
        }

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombre);
        usuario.setContrasena(passwordEncoder.encode(request.getContrasena()));
        usuario.setRol(request.getRol());
        usuario.setEstado(request.getEstado());
        usuario.setFechaCreacion(LocalDateTime.now());

        return convertirRespuesta(usuarioRepository.save(usuario));
    }

    public UsuarioResponse actualizar(
            Integer id,
            UsuarioRequest request,
            String usuarioActual) {

        Usuario usuario = obtenerUsuario(id);
        String nombre = request.getNombreUsuario().trim();

        usuarioRepository.findByNombreUsuario(nombre)
                .filter(existente -> !existente.getIdUsuario().equals(id))
                .ifPresent(existente -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "El nombre de usuario ya está registrado"
                    );
                });

        boolean esUsuarioActual =
                usuario.getNombreUsuario().equals(usuarioActual);

        if (esUsuarioActual &&
                (!"ADMIN".equals(request.getRol())
                || !"ACTIVO".equals(request.getEstado()))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No puedes desactivar o cambiar el rol de tu propia cuenta"
            );
        }

        boolean dejaDeSerAdmin =
                "ADMIN".equals(usuario.getRol())
                && "ACTIVO".equals(usuario.getEstado())
                && (!"ADMIN".equals(request.getRol())
                || !"ACTIVO".equals(request.getEstado()));

        if (dejaDeSerAdmin &&
                usuarioRepository.countByRolAndEstado("ADMIN", "ACTIVO") <= 1) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe existir al menos un administrador activo"
            );
        }

        usuario.setNombreUsuario(nombre);
        usuario.setRol(request.getRol());
        usuario.setEstado(request.getEstado());

        if (request.getContrasena() != null
                && !request.getContrasena().isBlank()) {

            if (!PasswordValidator.esValida(request.getContrasena())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La nueva contraseña no cumple los requisitos de seguridad"
                );
            }

            usuario.setContrasena(
                    passwordEncoder.encode(request.getContrasena())
            );
        }

        return convertirRespuesta(usuarioRepository.save(usuario));
    }

    // Eliminar usuario
    @Transactional
    public void eliminar(Integer id, String usuarioActual) {

        Usuario usuario = obtenerUsuario(id);

        // Evitar que el administrador elimine su propia cuenta
        if (usuario.getNombreUsuario().equals(usuarioActual)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No puedes eliminar tu propia cuenta"
            );
        }

        // Evitar eliminar al último administrador activo
        boolean esUltimoAdminActivo =
                "ADMIN".equals(usuario.getRol())
                && "ACTIVO".equals(usuario.getEstado())
                && usuarioRepository.countByRolAndEstado("ADMIN", "ACTIVO") <= 1;

        if (esUltimoAdminActivo) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No puedes eliminar al último administrador activo"
            );
        }

        // Comprobar si el usuario registró reservas
        if (reservaRepository.existsByIdUsuario(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar este usuario porque tiene reservas registradas"
            );
        }

        usuarioRepository.delete(usuario);
    }

    // Cambiar estado del usuario (se conserva por compatibilidad)
    public UsuarioResponse cambiarEstado(
            Integer id,
            String nuevoEstado,
            String usuarioActual) {

        Usuario usuario = obtenerUsuario(id);

        boolean esUsuarioActual =
                usuario.getNombreUsuario().equals(usuarioActual);

        if (esUsuarioActual && "INACTIVO".equals(nuevoEstado)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No puedes desactivar tu propia cuenta"
            );
        }

        boolean dejaDeSerAdmin =
                "ADMIN".equals(usuario.getRol())
                && "ACTIVO".equals(usuario.getEstado())
                && "INACTIVO".equals(nuevoEstado);

        if (dejaDeSerAdmin &&
                usuarioRepository.countByRolAndEstado("ADMIN", "ACTIVO") <= 1) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe existir al menos un administrador activo"
            );
        }

        usuario.setEstado(nuevoEstado);

        return convertirRespuesta(usuarioRepository.save(usuario));
    }

    private Usuario obtenerUsuario(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el usuario"
                ));
    }

    private UsuarioResponse convertirRespuesta(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getIdUsuario(),
                usuario.getNombreUsuario(),
                usuario.getRol(),
                usuario.getEstado(),
                usuario.getFechaCreacion()
        );
    }
    
}