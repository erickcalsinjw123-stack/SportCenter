package com.sportcenter.sportcenter.dao;

import com.sportcenter.sportcenter.entity.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservaDAO extends JpaRepository<Reserva, Integer> {

    List<Reserva> findByIdCliente(Integer idCliente);

    List<Reserva> findByIdCancha(Integer idCancha);

    List<Reserva> findByEstado(String estado);

    boolean existsByIdUsuario(Integer idUsuario);
    
    long countByIdCancha(Integer idCancha);
}