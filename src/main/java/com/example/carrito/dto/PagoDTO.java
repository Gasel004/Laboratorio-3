package com.example.carrito.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagoDTO {

    private Long id;
    private double monto;
    private String metodoPago;
    private String estado;
    private LocalDateTime fechaPago;
    private Long ordenId;
}
