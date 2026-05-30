package com.example.carrito.controller;

import com.example.carrito.dto.OrdenDTO;
import com.example.carrito.service.OrdenService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orden")
@RequiredArgsConstructor
public class OrdenController {

    private final OrdenService ordenService;

    @PostMapping("/crear/{carritoId}")
    public ResponseEntity<OrdenDTO> crearOrden(@PathVariable Long carritoId) {
        OrdenDTO response = ordenService.crearOrdenDesdeCarrito(carritoId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrdenDTO> obtenerOrden(@PathVariable Long id) {
        OrdenDTO response = ordenService.obtenerOrden(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<OrdenDTO>> listarOrdenes(
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) String estado,
            Pageable pageable) {
        Page<OrdenDTO> response = ordenService.listarOrdenes(clienteId, estado, pageable);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/cancelar/{id}")
    public ResponseEntity<OrdenDTO> cancelarOrden(@PathVariable Long id) {
        OrdenDTO response = ordenService.cancelarOrden(id);
        return ResponseEntity.ok(response);
    }
}
