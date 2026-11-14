package com.sportcenter.sportcenter.dao;

import com.sportcenter.sportcenter.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// DAO de Cliente: hereda de JpaRepository los métodos CRUD básicos
public interface ClienteDAO extends JpaRepository<Cliente, Integer> {

    // Busca un cliente por su teléfono (Optional por si no existe)
    Optional<Cliente> findByTelefono(String telefono);

    // Verifica si ya existe un cliente con ese teléfono (para validar duplicados)
    boolean existsByTelefono(String telefono);
}