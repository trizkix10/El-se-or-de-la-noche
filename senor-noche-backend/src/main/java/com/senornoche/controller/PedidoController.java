package com.senornoche.controller;

import com.senornoche.dto.PedidoDTO;
import com.senornoche.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService service;

    @PostMapping("/procesar") // <-- ¡Solo faltaba agregar esto!
    public ResponseEntity<PedidoDTO.Response> procesarPago(@Valid @RequestBody PedidoDTO.Request req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.procesarPago(req));
    }

    @GetMapping
    public List<PedidoDTO.Response> listarRecientes() {
        return service.listarRecientes();
    }

    @GetMapping("/{id}")
    public PedidoDTO.Response obtener(@PathVariable Integer id) {
        return service.obtener(id);
    }
}