package com.example.carrito.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgregarProductoDTO {

    private Long carritoId;
    private Long productoId;
    private int cantidad;
}
