package com.senornoche.service;

import com.senornoche.dto.ComandaDTO;
import com.senornoche.model.Comanda;
import com.senornoche.model.Pedido;
import com.senornoche.model.PedidoItem;
import com.senornoche.repository.ComandaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ComandaService {

    private final ComandaRepository comandaRepo;

    // Listar solo las comandas que no han sido entregadas al cliente
    public List<ComandaDTO.Response> listarActivas() {
        return comandaRepo.findAll().stream()
            // Se compara directamente con la constante del Enum de Comanda
            .filter(c -> c.getEstado() != Comanda.EstadoComanda.ENTREGADO)
            .map(this::convertirADto)
            .collect(Collectors.toList());
    }

    @Transactional
    public ComandaDTO.Response avanzarEstado(Integer id) {
        Comanda c = comandaRepo.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Comanda no encontrada"));

        // Máquina de estados utilizando las constantes del Enum interno
        if (c.getEstado() == Comanda.EstadoComanda.EN_PREPARACION) {
            
            // CORRECCIÓN: Comparamos el Enum tipoEntrega del Pedido
            if (c.getPedido().getTipoEntrega() == Pedido.TipoEntrega.LOCAL) {
                c.setEstado(Comanda.EstadoComanda.LISTO_LOCAL);
            } else {
                c.setEstado(Comanda.EstadoComanda.LISTO_LLEVAR);
            }
            
        } else {
            c.setEstado(Comanda.EstadoComanda.ENTREGADO);
            c.setHoraEntrega(java.time.LocalDateTime.now());
        }

        return convertirADto(comandaRepo.save(c));
    }

    private ComandaDTO.Response convertirADto(Comanda c) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");

        ComandaDTO.Response res = new ComandaDTO.Response();
        res.setId(c.getId());
        
        // El número sí se llama 'numero' en Pedido, esto estaba bien
        res.setNumero(c.getPedido().getNumero());
        
        // CORRECCIÓN: Usamos getTipoEntrega() y lo pasamos a String con .name()
        res.setTipo(c.getPedido().getTipoEntrega().name());
        
        // Convierte el valor del Enum a String para el DTO de respuesta
        res.setEstado(c.getEstado().name());
        
        res.setHoraCreacion(c.getHoraCreacion().format(fmt));
        
        // CORRECCIÓN: Usamos getMetodoPago() y lo pasamos a String con .name()
        res.setMetodo(c.getPedido().getMetodoPago().name());

        // Mapear los productos asociados a este pedido para la vista de cocina
        List<ComandaDTO.ItemResponse> items = c.getPedido().getItems().stream().map(pi -> {
            ComandaDTO.ItemResponse item = new ComandaDTO.ItemResponse();
            // Asegúrate de que pi.getProducto().getNombre() y getEmoji() existan en tu clase Producto
            item.setNombre(pi.getProducto().getNombre());
            item.setCantidad(pi.getCantidad());
            item.setEmoji(pi.getProducto().getEmoji());
            return item;
        }).collect(Collectors.toList());

        res.setItems(items);
        return res;
    }
}