package com.sportcenter.sportcenter.service;

import com.sportcenter.sportcenter.dao.PagoDAO;
import com.sportcenter.sportcenter.dao.ReservaDAO;
import com.sportcenter.sportcenter.dao.ClienteDAO;
import com.sportcenter.sportcenter.dao.CanchaDAO;

import com.sportcenter.sportcenter.dto.PagoRequest;
import com.sportcenter.sportcenter.dto.PagoResponse;

import com.sportcenter.sportcenter.entity.Pago;
import com.sportcenter.sportcenter.entity.Reserva;
import com.sportcenter.sportcenter.entity.Cliente;
import com.sportcenter.sportcenter.entity.Cancha;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PagoService {

        private final PagoDAO pagoDAO;
        private final ReservaDAO reservaDAO;
        private final ClienteDAO clienteDAO;
        private final CanchaDAO canchaDAO;

        public PagoService(
                        PagoDAO pagoDAO,
                        ReservaDAO reservaDAO,
                        ClienteDAO clienteDAO,
                        CanchaDAO canchaDAO) {

                this.pagoDAO = pagoDAO;
                this.reservaDAO = reservaDAO;
                this.clienteDAO = clienteDAO;
                this.canchaDAO = canchaDAO;
        }

        // Listar pagos y generar los que falten
        @Transactional(readOnly = true)
        public List<PagoResponse> listar() {

                return pagoDAO.findAll()
                                .stream()
                                .map(this::convertirRespuesta)
                                .toList();
        }

        // Buscar pago por ID
        public PagoResponse buscar(Integer id) {

                Pago pago = pagoDAO.findById(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "No se encontró el pago"));

                return convertirRespuesta(pago);
        }

        // Confirmar pago
        @Transactional
        public PagoResponse confirmar(Integer id, PagoRequest request) {

                Pago pago = pagoDAO.findById(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "No se encontró el pago"));

                if (!"PENDIENTE".equalsIgnoreCase(pago.getEstado())) {
                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Este pago ya fue procesado");
                }

                Reserva reserva = reservaDAO.findById(pago.getIdReserva())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "No se encontró la reserva asociada"));

                if ("CANCELADA".equalsIgnoreCase(reserva.getEstado())) {
                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "No se puede confirmar el pago de una reserva cancelada");
                }

                String metodo = request.getMetodo().trim().toUpperCase();

                if ("OTRO".equals(metodo)) {

                        if (request.getOtroMetodo() == null ||
                                        request.getOtroMetodo().trim().isEmpty()) {

                                throw new ResponseStatusException(
                                                HttpStatus.BAD_REQUEST,
                                                "Debes especificar el medio de pago");
                        }

                        metodo = request.getOtroMetodo().trim().toUpperCase();
                }

                pago.setMetodo(metodo);
                pago.setFechaPago(LocalDateTime.now());
                pago.setEstado("COMPLETADO");

                reserva.setEstado("CONFIRMADA");

                reservaDAO.save(reserva);
                pagoDAO.save(pago);

                return convertirRespuesta(pago);
        }

        // Generar pagos para reservas que todavía no tienen uno
        @Transactional
        public void generarPagosPendientes() {

                List<Reserva> reservas = reservaDAO.findAll();

                for (Reserva reserva : reservas) {

                        if ("CANCELADA".equalsIgnoreCase(reserva.getEstado())) {
                                continue;
                        }

                        if (!pagoDAO.existsByIdReserva(reserva.getIdReserva())) {

                                Pago pago = new Pago();
                                pago.setIdReserva(reserva.getIdReserva());
                                pago.setMonto(reserva.getPrecioTotal());
                                pago.setEstado("PENDIENTE");

                                pagoDAO.save(pago);
                        }
                }
        }

        // Convertir entidad a respuesta
        private PagoResponse convertirRespuesta(Pago pago) {

                Reserva reserva = reservaDAO.findById(pago.getIdReserva())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "No se encontró la reserva asociada al pago"));

                Cliente cliente = clienteDAO.findById(reserva.getIdCliente())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "No se encontró el cliente asociado"));

                Cancha cancha = canchaDAO.findById(reserva.getIdCancha())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "No se encontró la cancha asociada"));

                return new PagoResponse(
                                pago.getIdPago(),
                                pago.getIdReserva(),
                                cliente.getNombre() + " " + cliente.getApellido(),
                                cancha.getNombre(),
                                reserva.getFechaInicio(),
                                reserva.getFechaFin(),
                                pago.getMonto(),
                                pago.getFechaPago(),
                                pago.getMetodo(),
                                pago.getEstado());
        }
}