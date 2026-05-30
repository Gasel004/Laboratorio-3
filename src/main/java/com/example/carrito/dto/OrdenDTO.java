package com.example.carrito.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdenDTO {

    private Long id;
    private LocalDateTime fechaCreacion;
    private double total;
    private String estado;
    private Long clienteId;
    private String clienteNombre;
    private String clienteEmail;
    private List<DetalleOrdenDTO> items;
    private List<PagoDTO> pagos;
}
