package com.example.carrito.strategy;

import com.example.carrito.model.Orden;
import com.example.carrito.model.Pago;
import com.example.carrito.model.enums.MetodoPago;

public interface EstrategiaPago {

    Pago procesarPago(Orden orden);

    MetodoPago metodoSoportado();
}
