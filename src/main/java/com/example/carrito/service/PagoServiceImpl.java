package com.example.carrito.service;

import com.example.carrito.dto.PagoDTO;
import com.example.carrito.dto.ProcesarPagoDTO;
import com.example.carrito.exception.ResourceNotFoundException;
import com.example.carrito.model.*;
import com.example.carrito.model.enums.EstadoOrden;
import com.example.carrito.model.enums.EstadoPago;
import com.example.carrito.model.enums.MetodoPago;
import com.example.carrito.repository.OrdenRepository;
import com.example.carrito.repository.PagoRepository;
import com.example.carrito.repository.ProductoRepository;
import com.example.carrito.strategy.EstrategiaPago;
import com.example.carrito.strategy.EstrategiaPagoRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PagoServiceImpl implements PagoService {

    private final OrdenRepository ordenRepository;
    private final PagoRepository pagoRepository;
    private final ProductoRepository productoRepository;
    private final EstrategiaPagoRegistry registry;

    @Override
    @Transactional
    public PagoDTO procesarPago(ProcesarPagoDTO dto) {
        Orden orden = ordenRepository.findById(dto.getOrdenId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Orden con ID " + dto.getOrdenId() + " no encontrada"));

        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw new RuntimeException(
                    "La orden no esta pendiente. Estado actual: " + orden.getEstado());
        }

        MetodoPago metodo;
        try {
            metodo = MetodoPago.valueOf(dto.getMetodoPago().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Metodo de pago no soportado: " + dto.getMetodoPago()
                    + ". Valores permitidos: TARJETA, PAYPAL, EFECTIVO");
        }

        EstrategiaPago estrategia = registry.obtener(metodo);
        Pago pago = estrategia.procesarPago(orden);

        if (pago.getEstado() == EstadoPago.COMPLETADO) {
            for (DetalleOrden item : orden.getItems()) {
                Producto producto = item.getProducto();
                if (producto.getStock() < item.getCantidad()) {
                    throw new RuntimeException(
                            "Stock insuficiente para " + producto.getNombre()
                            + ". Disponible: " + producto.getStock()
                            + ", necesario: " + item.getCantidad());
                }
                producto.setStock(producto.getStock() - item.getCantidad());
                productoRepository.save(producto);
            }
            orden.setEstado(EstadoOrden.PAGADA);
        }

        ordenRepository.save(orden);
        Pago pagoGuardado = pagoRepository.save(pago);

        return convertirADTO(pagoGuardado);
    }

    @Override
    @Transactional(readOnly = true)
    public PagoDTO obtenerPago(Long id) {
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pago con ID " + id + " no encontrado"));
        return convertirADTO(pago);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoDTO> listarPagosPorOrden(Long ordenId) {
        List<Pago> pagos = pagoRepository.findByOrdenId(ordenId);
        return pagos.stream().map(this::convertirADTO).collect(Collectors.toList());
    }

    private PagoDTO convertirADTO(Pago pago) {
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
