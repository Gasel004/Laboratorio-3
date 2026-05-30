package com.example.carrito.repository;

import com.example.carrito.model.Orden;
import com.example.carrito.model.enums.EstadoOrden;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrdenRepository extends JpaRepository<Orden, Long> {
    List<Orden> findByClienteId(Long clienteId);
    Page<Orden> findByClienteId(Long clienteId, Pageable pageable);
    Page<Orden> findByEstado(EstadoOrden estado, Pageable pageable);
    Page<Orden> findByClienteIdAndEstado(Long clienteId, EstadoOrden estado, Pageable pageable);
}
