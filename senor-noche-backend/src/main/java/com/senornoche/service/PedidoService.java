package com.senornoche.service;

import com.senornoche.dto.PedidoDTO;
import com.senornoche.model.*;
import com.senornoche.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepo;
    private final ProductoRepository productoRepo;
    private final ComandaRepository comandaRepo;

    @Transactional
    public PedidoDTO.Response procesarPago(PedidoDTO.Request req) { 
        // 1. Validar stock y calcular total
        int total = 0;
        List<PedidoItem> itemsPedido = new ArrayList<>();

        for (PedidoDTO.ItemRequest itemReq : req.getItems()) {
            Producto prod = productoRepo.findById(itemReq.getProductoId())
                .orElseThrow(() -> new NoSuchElementException("Producto no encontrado"));

            if (prod.getStock() < itemReq.getCantidad()) {
                throw new IllegalStateException("Stock insuficiente para: " + prod.getNombre());
            }

            // Descontar stock
            prod.setStock(prod.getStock() - itemReq.getCantidad());
            productoRepo.save(prod);

            total += prod.getPrecio() * itemReq.getCantidad();

            PedidoItem pi = new PedidoItem();
            pi.setProducto(prod);
            // CORRECCIÓN: Llenamos los datos tal cual los pide tu modelo PedidoItem
            pi.setNombre(prod.getNombre());
            pi.setEmoji(prod.getEmoji());
            pi.setCantidad(itemReq.getCantidad());
            pi.setPrecio(prod.getPrecio()); 
            pi.setSubtotal(prod.getPrecio() * itemReq.getCantidad());
            
            itemsPedido.add(pi);
        }

        // 2. Crear y guardar el Pedido
        String numeroTicket = String.format("%05d", (pedidoRepo.count() + 1));
        
        Pedido pedido = new Pedido();
        pedido.setNumero(numeroTicket);
        // CORRECCIÓN: Usamos los Enums y los nombres correctos del modelo
        pedido.setTipoEntrega(Pedido.TipoEntrega.valueOf(req.getTipo()));
        pedido.setMetodoPago(Pedido.MetodoPago.valueOf(req.getMetodo()));
        pedido.setTotal(total);
        pedido.setEstado(Pedido.EstadoPedido.PAGADO);
        // CORRECCIÓN: Eliminé el setTimestamp, ya que tu modelo lo genera automático con "creadoEn"
        
        if ("TARJETA".equals(req.getMetodo())) {
            pedido.setVoucher("TBK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        
        // Vincular los items con el pedido principal
        for (PedidoItem pi : itemsPedido) {
            pi.setPedido(pedido);
        }
        pedido.setItems(itemsPedido);
        Pedido pedidoGuardado = pedidoRepo.save(pedido);

        // 3. Crear Comanda automática para la Cocina
        Comanda comanda = new Comanda();
        comanda.setPedido(pedidoGuardado);
        // CORRECCIÓN: Borré setNumero y setTipo porque la Comanda no los tiene (están en Pedido)
        comanda.setEstado(Comanda.EstadoComanda.EN_PREPARACION);
        // La hora de creación ya se genera sola por defecto en el modelo
        
        comandaRepo.save(comanda);

        return convertirADto(pedidoGuardado);
    }

    public List<PedidoDTO.Response> listarRecientes() {
        // CORRECCIÓN: Ahora sí llama a "CreadoEn"
        return pedidoRepo.findTop10ByOrderByCreadoEnDesc().stream()
            .map(this::convertirADto)
            .collect(Collectors.toList());
    }

    public PedidoDTO.Response obtener(Integer id) {
        Pedido p = pedidoRepo.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Pedido no encontrado"));
        return convertirADto(p);
    }

    private PedidoDTO.Response convertirADto(Pedido p) {
        DateTimeFormatter horaFmt = DateTimeFormatter.ofPattern("HH:mm");
        DateTimeFormatter fechaFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        PedidoDTO.Response res = new PedidoDTO.Response();
        res.setId(p.getId());
        res.setNumero(p.getNumero());
        
        res.setTipo(p.getTipoEntrega().name());
        res.setMetodo(p.getMetodoPago().name());
        res.setTotal(p.getTotal());
        
        res.setHora(p.getCreadoEn().format(horaFmt));
        res.setFecha(p.getCreadoEn().format(fechaFmt));
        
        res.setVoucher(p.getVoucher());
        res.setEstadoPago(p.getEstado().name());
        return res;
    }
}