package com.example.carrito.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarritoDTO {

    private Long id;
    private LocalDateTime fechaCreacion;
    private String estado;
    private double total;
    private Long clienteId;
    private String clienteNombre;
    private String clienteEmail;
    private List<ItemCarritoDTO> items;
}
