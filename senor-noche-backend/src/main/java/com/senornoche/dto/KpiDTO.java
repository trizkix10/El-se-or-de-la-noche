package com.senornoche.dto;

import lombok.Data;

public class KpiDTO {

    @Data
    public static class Resumen {
        private Integer pedidosRegistrados;
        private String ventasTotales; 
        private String tiempoPromedioEntrega; 
        private String porcentajeVentasSistema; 
    }
}