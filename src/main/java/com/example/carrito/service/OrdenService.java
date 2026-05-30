package com.example.carrito.service;

import com.example.carrito.dto.DetalleOrdenDTO;
import com.example.carrito.dto.OrdenDTO;
import com.example.carrito.dto.PagoDTO;
import com.example.carrito.exception.ResourceNotFoundException;
import com.example.carrito.model.*;
import com.example.carrito.model.enums.EstadoOrden;
import com.example.carrito.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final CarritoRepository carritoRepository;
    private final DetalleOrdenRepository detalleOrdenRepository;
    private final ProductoRepository productoRepository;

    @Transactional
    public OrdenDTO crearOrdenDesdeCarrito(Long carritoId) {
        Carrito carrito = carritoRepository.findById(carritoId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Carrito con ID " + carritoId + " no encontrado"));

        if (!"ACTIVO".equals(carrito.getEstado())) {
            throw new RuntimeException(
                    "El carrito no esta activo. Estado actual: " + carrito.getEstado());
        }

        if (carrito.getItems() == null || carrito.getItems().isEmpty()) {
            throw new RuntimeException("El carrito esta vacio. Agregue productos antes de crear la orden.");
        }

        Orden orden = new Orden();
        orden.setCliente(carrito.getCliente());
        orden.setTotal(carrito.getTotal());
        orden.setEstado(EstadoOrden.PENDIENTE);

        Orden ordenGuardada = ordenRepository.save(orden);

        for (ItemCarrito item : carrito.getItems()) {
            DetalleOrden detalle = new DetalleOrden();
            detalle.setOrden(ordenGuardada);
            detalle.setProducto(item.getProducto());
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(item.getPrecioUnitario());
            detalleOrdenRepository.save(detalle);
            ordenGuardada.getItems().add(detalle);
        }

        carrito.setEstado("FINALIZADO");
        carritoRepository.save(carrito);

        return convertirADTO(ordenGuardada);
    }

    @Transactional(readOnly = true)
    public OrdenDTO obtenerOrden(Long id) {
        Orden orden = ordenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Orden con ID " + id + " no encontrada"));
        return convertirADTO(orden);
    }

    @Transactional(readOnly = true)
    public Page<OrdenDTO> listarOrdenes(Long clienteId, String estado, Pageable pageable) {
        Page<Orden> ordenes;

        EstadoOrden estadoEnum = null;
        if (estado != null && !estado.isBlank()) {
            try {
                estadoEnum = EstadoOrden.valueOf(estado.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Estado de orden no valido: " + estado);
            }
        }

        if (clienteId != null && estadoEnum != null) {
            ordenes = ordenRepository.findByClienteIdAndEstado(clienteId, estadoEnum, pageable);
        } else if (clienteId != null) {
            ordenes = ordenRepository.findByClienteId(clienteId, pageable);
        } else if (estadoEnum != null) {
            ordenes = ordenRepository.findByEstado(estadoEnum, pageable);
        } else {
            ordenes = ordenRepository.findAll(pageable);
        }

        return ordenes.map(this::convertirADTO);
    }

    @Transactional
    public OrdenDTO cancelarOrden(Long id) {
        Orden orden = ordenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Orden con ID " + id + " no encontrada"));

        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw new RuntimeException(
                    "Solo se pueden cancelar ordenes pendientes. Estado actual: " + orden.getEstado());
        }

        orden.setEstado(EstadoOrden.CANCELADA);
        Orden actualizada = ordenRepository.save(orden);
        return convertirADTO(actualizada);
    }

    private OrdenDTO convertirADTO(Orden o) {
        List<DetalleOrdenDTO> itemsDTO = (o.getItems() != null)
                ? o.getItems().stream().map(this::convertirItemADTO).collect(Collectors.toList())
                : Collections.emptyList();

        List<PagoDTO> pagosDTO = (o.getPagos() != null)
                ? o.getPagos().stream().map(this::convertirPagoADTO).collect(Collectors.toList())
                : Collections.emptyList();

        return OrdenDTO.builder()
                .id(o.getId())
                .fechaCreacion(o.getFechaCreacion())
                .total(o.getTotal())
                .estado(o.getEstado().name())
                .clienteId(o.getCliente() != null ? o.getCliente().getId() : null)
                .clienteNombre(o.getCliente() != null ? o.getCliente().getNombre() : null)
                .clienteEmail(o.getCliente() != null ? o.getCliente().getEmail() : null)
                .items(itemsDTO)
                .pagos(pagosDTO)
                .build();
    }

    private DetalleOrdenDTO convertirItemADTO(DetalleOrden item) {
        return DetalleOrdenDTO.builder()
                .id(item.getId())
                .productoId(item.getProducto().getId())
                .productoNombre(item.getProducto().getNombre())
                .precioUnitario(item.getPrecioUnitario())
                .cantidad(item.getCantidad())
                .subtotal(item.calcularSubtotal())
                .build();
    }

    private PagoDTO convertirPagoADTO(Pago pago) {
        return PagoDTO.builder()
                .id(pago.getId())
                .monto(pago.getMonto())
                .metodoPago(pago.getMetodoPago().name())
                .estado(pago.getEstado().name())
                .fechaPago(pago.getFechaPago())
                .ordenId(pago.getOrden().getId())
                .build();
    }
}
