package com.example.carrito.strategy;

import com.example.carrito.model.enums.MetodoPago;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class EstrategiaPagoRegistry {

    private final Map<MetodoPago, EstrategiaPago> estrategias = new EnumMap<>(MetodoPago.class);

    public EstrategiaPagoRegistry(List<EstrategiaPago> lista) {
        for (EstrategiaPago e : lista) {
            estrategias.put(e.metodoSoportado(), e);
        }
    }

    public EstrategiaPago obtener(MetodoPago metodo) {
        EstrategiaPago e = estrategias.get(metodo);
        if (e == null) {
            throw new IllegalArgumentException("Metodo de pago no soportado: " + metodo);
        }
        return e;
    }
}
