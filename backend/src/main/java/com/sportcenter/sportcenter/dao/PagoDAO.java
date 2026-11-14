package com.sportcenter.sportcenter.dao;

import com.sportcenter.sportcenter.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PagoDAO extends JpaRepository<Pago, Integer> {

    Optional<Pago> findByIdReserva(Integer idReserva);

    boolean existsByIdReserva(Integer idReserva);
}