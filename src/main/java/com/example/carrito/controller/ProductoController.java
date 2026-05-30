package com.example.carrito.controller;

import com.example.carrito.model.Producto;
import com.example.carrito.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@RestController
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> home() {
        Map<String, String> endpoints = new LinkedHashMap<>();
        //
        endpoints.put("POST /carrito/crear", "Crear carrito vacio");
        endpoints.put("POST /carrito/agregar", "Agregar producto al carrito");
        endpoints.put("GET /carrito/{id}", "Obtener carrito por ID");
        endpoints.put("GET /productos", "Listar productos disponibles");
        endpoints.put("POST /orden/crear/{carritoId}", "Crear orden desde carrito");
        endpoints.put("GET /orden/{id}", "Obtener orden por ID");
        endpoints.put("GET /orden", "Listar ordenes (filtros: clienteId, estado)");
        endpoints.put("POST /orden/cancelar/{id}", "Cancelar orden pendiente");
        endpoints.put("POST /pago/procesar", "Procesar pago (body: ordenId, metodoPago)");
        endpoints.put("GET /pago/{id}", "Obtener pago por ID");
        endpoints.put("GET /pago/orden/{ordenId}", "Listar pagos de una orden");

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("mensaje", "API Carrito de Compras - Fase 2");
        response.put("endpoints", endpoints);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/productos")
    public ResponseEntity<List<Producto>> listarProductos() {
        List<Producto> productos = productoService.listarProductos();
        return ResponseEntity.ok(productos);
    }
}
