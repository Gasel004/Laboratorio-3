package com.example.carrito.repository;

import com.example.carrito.model.Carrito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarritoRepository extends JpaRepository<Carrito, Long> {

    List<Carrito> findByClienteId(Long clienteId);

    List<Carrito> findByClienteIdAndEstado(Long clienteId, String estado);
}
