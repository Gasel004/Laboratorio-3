package com.example.carrito.service;

import com.example.carrito.dto.AgregarProductoDTO;
import com.example.carrito.dto.CarritoDTO;
import com.example.carrito.dto.ItemCarritoDTO;
import com.example.carrito.model.Carrito;
import com.example.carrito.model.Cliente;
import com.example.carrito.model.ItemCarrito;
import com.example.carrito.model.Producto;
import com.example.carrito.repository.CarritoRepository;
import com.example.carrito.repository.ClienteRepository;
import com.example.carrito.repository.ItemCarritoRepository;
import com.example.carrito.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final ItemCarritoRepository itemCarritoRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;

    @Transactional
    public CarritoDTO crearCarrito() {
        Cliente cliente = clienteRepository.findByEmail("default@email.com")
                .orElseGet(() -> {
                    Cliente nuevo = new Cliente();
                    nuevo.setNombre("Cliente Generico");
                    nuevo.setEmail("default@email.com");
                    nuevo.setTelefono("0000-0000");
                    return clienteRepository.save(nuevo);
                });

        Carrito carrito = new Carrito();
        carrito.setCliente(cliente);
        carrito.setFechaCreacion(LocalDateTime.now());
        carrito.setEstado("ACTIVO");
        carrito.setTotal(0.0);
        carrito.setItems(Collections.emptyList());

        Carrito guardado = carritoRepository.save(carrito);
        return convertirADTO(guardado);
    }

    @Transactional
    public CarritoDTO agregarProducto(AgregarProductoDTO dto) {
        Carrito carrito = carritoRepository.findById(dto.getCarritoId())
                .orElseThrow(() -> new RuntimeException(
                        "Carrito con ID " + dto.getCarritoId() + " no encontrado"));

        if (!"ACTIVO".equals(carrito.getEstado())) {
            throw new RuntimeException("El carrito no esta activo. Estado actual: " + carrito.getEstado());
        }

        Producto producto = productoRepository.findById(dto.getProductoId())
                .orElseThrow(() -> new RuntimeException(
                        "Producto con ID " + dto.getProductoId() + " no encontrado"));

        if (producto.getStock() < dto.getCantidad()) {
            throw new RuntimeException(
                    "Stock insuficiente. Disponible: " + producto.getStock()
                    + ", solicitado: " + dto.getCantidad());
        }

        ItemCarrito itemExistente = carrito.getItems().stream()
                .filter(i -> i.getProducto().getId().equals(dto.getProductoId()))
                .findFirst()
                .orElse(null);

        if (itemExistente != null) {
            int nuevaCantidad = itemExistente.getCantidad() + dto.getCantidad();
            if (nuevaCantidad > producto.getStock()) {
                throw new RuntimeException(
                        "Stock insuficiente al sumar cantidades. Disponible: " + producto.getStock());
            }
            itemExistente.setCantidad(nuevaCantidad);
            itemExistente.setPrecioUnitario(producto.getPrecio());
        } else {
            ItemCarrito nuevoItem = new ItemCarrito();
            nuevoItem.setCarrito(carrito);
            nuevoItem.setProducto(producto);
            nuevoItem.setCantidad(dto.getCantidad());
            nuevoItem.setPrecioUnitario(producto.getPrecio());
            carrito.getItems().add(nuevoItem);
        }

        carrito.setTotal(carrito.calcularTotal());

        Carrito actualizado = carritoRepository.save(carrito);
        return convertirADTO(actualizado);
    }

    @Transactional(readOnly = true)
    public CarritoDTO obtenerCarrito(Long id) {
        Carrito carrito = carritoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Carrito con ID " + id + " no encontrado"));
        return convertirADTO(carrito);
    }

    private CarritoDTO convertirADTO(Carrito c) {
        List<ItemCarritoDTO> itemsDTO = (c.getItems() != null)
                ? c.getItems().stream().map(this::convertirItemADTO).collect(Collectors.toList())
                : Collections.emptyList();

        return CarritoDTO.builder()
                .id(c.getId())
                .fechaCreacion(c.getFechaCreacion())
                .estado(c.getEstado())
                .total(c.getTotal())
                .clienteId(c.getCliente() != null ? c.getCliente().getId() : null)
                .clienteNombre(c.getCliente() != null ? c.getCliente().getNombre() : null)
                .clienteEmail(c.getCliente() != null ? c.getCliente().getEmail() : null)
                .items(itemsDTO)
                .build();
    }

    private ItemCarritoDTO convertirItemADTO(ItemCarrito item) {
        return ItemCarritoDTO.builder()
                .id(item.getId())
                .productoId(item.getProducto().getId())
                .productoNombre(item.getProducto().getNombre())
                .precioUnitario(item.getPrecioUnitario())
                .cantidad(item.getCantidad())
                .subtotal(item.calcularSubtotal())
                .build();
    }
}
