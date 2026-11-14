
package com.sportcenter.sportcenter.service;

import com.sportcenter.sportcenter.dao.CanchaDAO;
import com.sportcenter.sportcenter.dao.ReservaDAO;
import com.sportcenter.sportcenter.dto.CanchaRequest;
import com.sportcenter.sportcenter.dto.CanchaResponse;
import com.sportcenter.sportcenter.entity.Cancha;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CanchaService {

    private final CanchaDAO canchaRepository;
    private final ReservaDAO reservaRepository;

    public CanchaService(
            CanchaDAO canchaRepository,
            ReservaDAO reservaRepository) {

        this.canchaRepository = canchaRepository;
        this.reservaRepository = reservaRepository;
    }

    public List<CanchaResponse> listarCanchas() {
        return canchaRepository.findAll()
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    public CanchaResponse buscarPorId(Integer id) {
        Cancha cancha = canchaRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "No se encontró la cancha"
                        ));

        return convertirAResponse(cancha);
    }

    public CanchaResponse registrarCancha(CanchaRequest request) {

        if (canchaRepository.existsByNombre(request.getNombre())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cancha con ese nombre"
            );
        }

        Cancha cancha = new Cancha();

        cancha.setNombre(request.getNombre());
        cancha.setPrecioHora(request.getPrecioHora());

        if (request.getEstado() == null ||
                request.getEstado().isBlank()) {
            cancha.setEstado("DISPONIBLE");
        } else {
            cancha.setEstado(request.getEstado());
        }

        return convertirAResponse(canchaRepository.save(cancha));
    }

    public CanchaResponse actualizarCancha(
            Integer id, CanchaRequest request) {

        Cancha cancha = canchaRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "No se encontró la cancha"
                        ));

        boolean nombreExiste = canchaRepository
                .findByNombre(request.getNombre())
                .filter(c -> !c.getIdCancha().equals(id))
                .isPresent();

        if (nombreExiste) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe otra cancha con ese nombre"
            );
        }

        cancha.setNombre(request.getNombre());
        cancha.setPrecioHora(request.getPrecioHora());

        if (request.getEstado() != null &&
                !request.getEstado().isBlank()) {
            cancha.setEstado(request.getEstado());
        }

        return convertirAResponse(canchaRepository.save(cancha));
    }

    @Transactional
    public void eliminarCancha(Integer id) {

        Cancha cancha = canchaRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "No se encontró la cancha"
                        ));

        try {
            canchaRepository.delete(cancha);
            canchaRepository.flush();

        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar esta cancha porque tiene reservas asociadas."
            );
        }
    }

    private CanchaResponse convertirAResponse(Cancha cancha) {

        long totalReservas =
                reservaRepository.countByIdCancha(cancha.getIdCancha());

        return new CanchaResponse(
                cancha.getIdCancha(),
                cancha.getNombre(),
                cancha.getPrecioHora(),
                cancha.getEstado(),
                totalReservas
        );
    }
}
