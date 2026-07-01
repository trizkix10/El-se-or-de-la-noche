package com.senornoche.controller;

import com.senornoche.dto.ProductoDTO;
import com.senornoche.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService service;

    @GetMapping
    public List<ProductoDTO.Response> listarActivos() {
        return service.listarActivos();
    }

    @GetMapping("/admin")
    public List<ProductoDTO.Response> listarTodos() {
        return service.listarTodos();
    }

    @PostMapping
    public ResponseEntity<ProductoDTO.Response> crear(@Valid @RequestBody ProductoDTO.Request req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
    }

    @PutMapping("/{id}")
    public ProductoDTO.Response actualizar(@PathVariable Integer id,
                                           @Valid @RequestBody ProductoDTO.Request req) {
        return service.actualizar(id, req);
    }

    @PatchMapping("/{id}/toggle")
    public ProductoDTO.Response toggle(@PathVariable Integer id) {
        return service.toggleActivo(id);
    }
}