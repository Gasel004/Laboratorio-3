package com.example.carrito.strategy;

import com.example.carrito.model.Orden;
import com.example.carrito.model.Pago;
import com.example.carrito.model.enums.EstadoPago;
import com.example.carrito.model.enums.MetodoPago;
import org.springframework.stereotype.Component;

@Component
public class PagoTarjetaStrategy implements EstrategiaPago {

    private static final double PROBABILIDAD_EXITO = 0.9;

    @Override
    public Pago procesarPago(Orden orden) {
        Pago pago = Pago.builder()
                .orden(orden)
                .monto(orden.getTotal())
                .metodoPago(MetodoPago.TARJETA)
                .estado(Math.random() < PROBABILIDAD_EXITO ? EstadoPago.COMPLETADO : EstadoPago.FALLIDO)
                .build();
        return pago;
    }

    @Override
    public MetodoPago metodoSoportado() {
        return MetodoPago.TARJETA;
    }
}
