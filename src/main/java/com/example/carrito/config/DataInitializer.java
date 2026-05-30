package com.example.carrito.config;

import com.example.carrito.model.Producto;
import com.example.carrito.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final ProductoRepository productoRepository;

    @Override
    public void run(String... args) {
        if (productoRepository.count() == 0) {
            log.info("No hay productos en la BD. Precargando datos...");

            //seed
            List<Producto> productos = List.of(
                    new Producto(null, "Laptop HP Pavilion 15", 899.99, 10),
                    new Producto(null, "Mouse Inalambrico Logitech", 29.99, 50),
                    new Producto(null, "Teclado Mecanico Redragon", 59.99, 30),
                    new Producto(null, "Monitor Samsung 27\" 4K", 349.99, 15),
                    new Producto(null, "Audifonos Sony WH-1000XM5", 349.99, 20),
                    new Producto(null, "Webcam Logitech C920 HD", 79.99, 25),
                    new Producto(null, "Hub USB-C 7 en 1", 34.99, 40),
                    new Producto(null, "SSD Samsung 1TB NVMe", 119.99, 35),
                    new Producto(null, "Cargador USB-C 65W", 25.99, 60),
                    new Producto(null, "Cable HDMI 2.1 3m", 15.99, 100),
                    new Producto(null, "Cable de Red", 12.99, 80)
            );

            productoRepository.saveAll(productos);
            log.info("{} productos precargados exitosamente.", productos.size());
        } else {
            log.info("La BD ya contiene {} productos. Saltando precarga.", productoRepository.count());
        }
    }
}
//(+___+)
