package com.example.carrito.service;

import com.example.carrito.dto.PagoDTO;
import com.example.carrito.dto.ProcesarPagoDTO;

public interface PagoService {

    PagoDTO procesarPago(ProcesarPagoDTO dto);

    PagoDTO obtenerPago(Long id);

    java.util.List<PagoDTO> listarPagosPorOrden(Long ordenId);
}
