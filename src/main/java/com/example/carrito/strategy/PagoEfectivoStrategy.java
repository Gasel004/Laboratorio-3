package com.example.carrito.strategy;

import com.example.carrito.model.Orden;
import com.example.carrito.model.Pago;
import com.example.carrito.model.enums.EstadoPago;
import com.example.carrito.model.enums.MetodoPago;
import org.springframework.stereotype.Component;

@Component
public class PagoEfectivoStrategy implements EstrategiaPago {

    private static final double PROBABILIDAD_EXITO = 1.0;

    @Override
    public Pago procesarPago(Orden orden) {
        Pago pago = Pago.builder()
                .orden(orden)
                .monto(orden.getTotal())
                .metodoPago(MetodoPago.EFECTIVO)
                .estado(Math.random() < PROBABILIDAD_EXITO ? EstadoPago.COMPLETADO : EstadoPago.FALLIDO)
                .build();
        return pago;
    }

    @Override
    public MetodoPago metodoSoportado() {
        return MetodoPago.EFECTIVO;
    }
}
