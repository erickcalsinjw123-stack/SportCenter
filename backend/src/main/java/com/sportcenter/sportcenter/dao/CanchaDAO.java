package com.sportcenter.sportcenter.dao;

import com.sportcenter.sportcenter.entity.Cancha;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// DAO de Cancha: hereda de JpaRepository los métodos CRUD básicos
public interface CanchaDAO
        extends JpaRepository<Cancha, Integer> {

    // Busca una cancha por su nombre (devuelve Optional por si no existe)
    Optional<Cancha> findByNombre(String nombre);

    // Verifica si ya existe una cancha con ese nombre (útil para validaciones)
    boolean existsByNombre(String nombre);
}