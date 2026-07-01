package com.senornoche.controller;

import com.senornoche.dto.KpiDTO;
import com.senornoche.service.KpiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/kpis")
@RequiredArgsConstructor
public class KpiController {

    private final KpiService service;

    @GetMapping("/resumen")
    public KpiDTO.Resumen resumen() {
        return service.obtenerResumen();
    }
}