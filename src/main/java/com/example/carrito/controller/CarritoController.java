package com.example.carrito.controller;

import com.example.carrito.dto.AgregarProductoDTO;
import com.example.carrito.dto.CarritoDTO;
import com.example.carrito.service.CarritoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/carrito")
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService carritoService;

    @PostMapping("/crear")
    public ResponseEntity<CarritoDTO> crearCarrito() {
        CarritoDTO response = carritoService.crearCarrito();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/agregar")
    public ResponseEntity<CarritoDTO> agregarProducto(@RequestBody AgregarProductoDTO dto) {
        CarritoDTO response = carritoService.agregarProducto(dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarritoDTO> obtenerCarrito(@PathVariable Long id) {
        CarritoDTO response = carritoService.obtenerCarrito(id);
        return ResponseEntity.ok(response);
    }
}
//
