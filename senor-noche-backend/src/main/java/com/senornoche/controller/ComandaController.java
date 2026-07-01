package com.senornoche.controller;

import com.senornoche.dto.ComandaDTO;
import com.senornoche.service.ComandaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/comandas")
@RequiredArgsConstructor
public class ComandaController {

    private final ComandaService service;

    @GetMapping
    public List<ComandaDTO.Response> listarActivas() {
        return service.listarActivas();
    }

    @PatchMapping("/{id}/avanzar")
    public ComandaDTO.Response avanzar(@PathVariable Integer id) {
        return service.avanzarEstado(id);
    }
}