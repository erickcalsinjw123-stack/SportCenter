package com.sportcenter.sportcenter.service;

import com.sportcenter.sportcenter.dao.ClienteDAO;
import com.sportcenter.sportcenter.dto.ClienteRequest;
import com.sportcenter.sportcenter.dto.ClienteResponse;
import com.sportcenter.sportcenter.entity.Cliente;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteDAO clienteRepository;

    public ClienteService(ClienteDAO clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<ClienteResponse> listar() {
        return clienteRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    public ClienteResponse buscar(Integer id) {
        Cliente cliente = obtenerCliente(id);
        return convertirRespuesta(cliente);
    }

    public ClienteResponse registrar(ClienteRequest request) {

        String telefono = request.getTelefono().trim();

        if (clienteRepository.existsByTelefono(telefono)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un cliente con ese número de teléfono"
            );
        }

        Cliente cliente = new Cliente();

        cliente.setNombre(request.getNombre().trim());
        cliente.setApellido(request.getApellido().trim());
        cliente.setTelefono(telefono);
        cliente.setEmail(request.getEmail().trim());

        return convertirRespuesta(clienteRepository.save(cliente));
    }

    public ClienteResponse actualizar(Integer id, ClienteRequest request) {

        Cliente cliente = obtenerCliente(id);
        String telefono = request.getTelefono().trim();

        boolean telefonoExiste = clienteRepository.findByTelefono(telefono)
                .filter(existente -> !existente.getIdCliente().equals(id))
                .isPresent();

        if (telefonoExiste) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ese número de teléfono ya pertenece a otro cliente"
            );
        }

        cliente.setNombre(request.getNombre().trim());
        cliente.setApellido(request.getApellido().trim());
        cliente.setTelefono(telefono);
        cliente.setEmail(request.getEmail().trim());

        return convertirRespuesta(clienteRepository.save(cliente));
    }

    @Transactional
    public void eliminar(Integer id) {

        Cliente cliente = obtenerCliente(id);

        try {
            clienteRepository.delete(cliente);
            clienteRepository.flush();

        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar el cliente porque tiene reservas asociadas"
            );
        }
    }

    private Cliente obtenerCliente(Integer id) {
        return clienteRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "No se encontró el cliente"
                        ));
    }

    private ClienteResponse convertirRespuesta(Cliente cliente) {
        return new ClienteResponse(
                cliente.getIdCliente(),
                cliente.getNombre(),
                cliente.getApellido(),
                cliente.getTelefono(),
                cliente.getEmail()
        );
    }
}