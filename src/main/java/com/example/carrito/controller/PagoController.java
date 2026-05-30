package com.example.carrito.controller;

import com.example.carrito.dto.PagoDTO;
import com.example.carrito.dto.ProcesarPagoDTO;
import com.example.carrito.service.PagoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("pago")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;

    @PostMapping("procesar")
    public ResponseEntity<PagoDTO> procesarPago(@Valid @RequestBody ProcesarPagoDTO dto) {
        PagoDTO response = pagoService.procesarPago(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("{id}")
    public ResponseEntity<PagoDTO> obtenerPago(@PathVariable Long id) {
        PagoDTO response = pagoService.obtenerPago(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/orden/{ordenId}")
    public ResponseEntity<List<PagoDTO>> listarPagosPorOrden(@PathVariable Long ordenId) {
        List<PagoDTO> response = pagoService.listarPagosPorOrden(ordenId);
        return ResponseEntity.ok(response);
    }
}
