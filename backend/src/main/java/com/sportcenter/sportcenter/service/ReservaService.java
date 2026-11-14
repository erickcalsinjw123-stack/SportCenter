package com.sportcenter.sportcenter.service;

import com.sportcenter.sportcenter.dao.ReservaDAO;
import com.sportcenter.sportcenter.dao.ClienteDAO;
import com.sportcenter.sportcenter.dao.CanchaDAO;
import com.sportcenter.sportcenter.dao.UsuarioDAO;

import com.sportcenter.sportcenter.dto.ReservaRequest;
import com.sportcenter.sportcenter.dto.ReservaResponse;

import com.sportcenter.sportcenter.entity.Reserva;
import com.sportcenter.sportcenter.entity.Cliente;
import com.sportcenter.sportcenter.entity.Cancha;
import com.sportcenter.sportcenter.entity.Usuario;

import com.sportcenter.sportcenter.dao.PagoDAO;
import com.sportcenter.sportcenter.entity.Pago;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.List;

@Service
public class ReservaService {

    private final ReservaDAO reservaRepository;
    private final ClienteDAO clienteRepository;
    private final CanchaDAO canchaRepository;
    private final UsuarioDAO usuarioRepository;
    private final PagoDAO pagoRepository;

    public List<ReservaResponse> listar() {
        return reservaRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    public ReservaResponse buscar(Integer id) {
        return convertirRespuesta(obtenerReserva(id));
    }

    @Transactional
    public ReservaResponse registrar(
            ReservaRequest request,
            String nombreUsuario) {

        Cliente cliente = obtenerCliente(request.getIdCliente());
        Cancha cancha = obtenerCancha(request.getIdCancha());
        Usuario usuario = obtenerUsuario(nombreUsuario);

        validarCancha(cancha);
        validarFechas(request);
        validarDisponibilidad(request, null);

        Reserva reserva = new Reserva();

        reserva.setIdCliente(cliente.getIdCliente());
        reserva.setIdCancha(cancha.getIdCancha());
        reserva.setIdUsuario(usuario.getIdUsuario());
        reserva.setDeporte(request.getDeporte().trim().toUpperCase());
        reserva.setFechaInicio(request.getFechaInicio());
        reserva.setFechaFin(request.getFechaFin());

        reserva.setPrecioTotal(calcularPrecio(
                cancha,
                request.getFechaInicio(),
                request.getFechaFin()
        ));

        reserva.setEstado("PENDIENTE");

        Reserva reservaGuardada = reservaRepository.save(reserva);

        // Crear automáticamente el pago pendiente.
        Pago pago = new Pago();

        pago.setIdReserva(reservaGuardada.getIdReserva());
        pago.setMonto(reservaGuardada.getPrecioTotal());
        pago.setEstado("PENDIENTE");

        pagoRepository.save(pago);

        return convertirRespuesta(reservaGuardada);
    }

    @Transactional
    public ReservaResponse actualizar(
            Integer id,
            ReservaRequest request) {

        Reserva reserva = obtenerReserva(id);

        if ("CANCELADA".equals(reserva.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede modificar una reserva cancelada"
            );
        }

        pagoRepository.findByIdReserva(id).ifPresent(pago -> {
    if ("COMPLETADO".equalsIgnoreCase(pago.getEstado())) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede modificar una reserva cuyo pago ya fue completado"
        );
    }
});
        
        Cliente cliente = obtenerCliente(request.getIdCliente());
        Cancha cancha = obtenerCancha(request.getIdCancha());

        validarCancha(cancha);
        validarFechas(request);
        validarDisponibilidad(request, id);

        reserva.setIdCliente(cliente.getIdCliente());
        reserva.setIdCancha(cancha.getIdCancha());
        reserva.setDeporte(request.getDeporte().trim().toUpperCase());
        reserva.setFechaInicio(request.getFechaInicio());
        reserva.setFechaFin(request.getFechaFin());
        reserva.setPrecioTotal(calcularPrecio(
                cancha, request.getFechaInicio(), request.getFechaFin()
        ));

    pagoRepository.findByIdReserva(id).ifPresent(pago -> {
        if ("PENDIENTE".equalsIgnoreCase(pago.getEstado())) {
            pago.setMonto(reserva.getPrecioTotal());
            pagoRepository.save(pago);
        }
    });

        return convertirRespuesta(reservaRepository.save(reserva));
    }

    @Transactional
    public void cancelar(Integer id) {

        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "No se encontró la reserva"
                        ));

        if ("CANCELADA".equalsIgnoreCase(reserva.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La reserva ya está cancelada"
            );
        }

        pagoRepository.findByIdReserva(id).ifPresent(pago -> {
            if ("COMPLETADO".equalsIgnoreCase(pago.getEstado())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No se puede cancelar una reserva cuyo pago ya fue completado"
                );
            }

            if ("PENDIENTE".equalsIgnoreCase(pago.getEstado())) {
                pago.setEstado("CANCELADO");
                pagoRepository.save(pago);
            }
        });

        reserva.setEstado("CANCELADA");
        reservaRepository.save(reserva);
    }

    private void validarFechas(ReservaRequest request) {
        if (!request.getFechaFin().isAfter(request.getFechaInicio())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha y hora de fin debe ser posterior al inicio"
            );
        }
    }

    private void validarCancha(Cancha cancha) {
        if (!"DISPONIBLE".equalsIgnoreCase(cancha.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La cancha seleccionada no está disponible"
            );
        }
    }

    private void validarDisponibilidad(
            ReservaRequest request,
            Integer idReservaExcluir) {

        List<Reserva> reservas = reservaRepository
                .findByIdCancha(request.getIdCancha());

        boolean horarioOcupado = reservas.stream().anyMatch(reserva -> {

            if ("CANCELADA".equals(reserva.getEstado())) {
                return false;
            }

            if (idReservaExcluir != null &&
                    idReservaExcluir.equals(reserva.getIdReserva())) {
                return false;
            }

            return request.getFechaInicio().isBefore(reserva.getFechaFin())
                    && request.getFechaFin().isAfter(reserva.getFechaInicio());
        });

        if (horarioOcupado) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La cancha ya tiene una reserva en ese horario"
            );
        }
    }

    private BigDecimal calcularPrecio(
            Cancha cancha,
            java.time.LocalDateTime inicio,
            java.time.LocalDateTime fin) {

        long segundos = Duration.between(inicio, fin).getSeconds();

        BigDecimal horas = BigDecimal.valueOf(segundos)
                .divide(BigDecimal.valueOf(3600), 4, RoundingMode.HALF_UP);

        return cancha.getPrecioHora()
                .multiply(horas)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private Reserva obtenerReserva(Integer id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró la reserva"
                ));
    }

    private Cliente obtenerCliente(Integer id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el cliente seleccionado"
                ));
    }

    private Cancha obtenerCancha(Integer id) {
        return canchaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró la cancha seleccionada"
                ));
    }

    private Usuario obtenerUsuario(String nombreUsuario) {
        return usuarioRepository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "No se pudo identificar al usuario de la sesión"
                ));
    }

    private ReservaResponse convertirRespuesta(Reserva reserva) {

        Cliente cliente = obtenerCliente(reserva.getIdCliente());
        Cancha cancha = obtenerCancha(reserva.getIdCancha());

        return new ReservaResponse(
                reserva.getIdReserva(),
                reserva.getIdCliente(),
                cliente.getNombre() + " " + cliente.getApellido(),
                reserva.getIdCancha(),
                cancha.getNombre(),
                reserva.getIdUsuario(),
                reserva.getDeporte(),
                reserva.getFechaInicio(),
                reserva.getFechaFin(),
                reserva.getPrecioTotal(),
                reserva.getEstado(),
                reserva.getFechaRegistro()
        );
    }

    public ReservaService(
        ReservaDAO reservaRepository,
        ClienteDAO clienteRepository,
        CanchaDAO canchaRepository,
        UsuarioDAO usuarioRepository,
        PagoDAO pagoRepository) {

    this.reservaRepository = reservaRepository;
    this.clienteRepository = clienteRepository;
    this.canchaRepository = canchaRepository;
    this.usuarioRepository = usuarioRepository;
    this.pagoRepository = pagoRepository;
    }
}
