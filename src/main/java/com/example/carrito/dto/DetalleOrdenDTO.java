package com.example.carrito.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleOrdenDTO {

    private Long id;
    private Long productoId;
    private String productoNombre;
    private double precioUnitario;
    private int cantidad;
    private double subtotal;
}
