package com.senornoche.dto;

import lombok.Data;

public class ProductoDTO {
    
    @Data
    public static class Request {
        private String nombre;
        private Integer categoriaId;
        private String emoji;
        private Integer precio;
        private Integer stock;
    }

    @Data
    public static class Response {
        private Integer id;
        private String nombre;
        private String cat; 
        private String emoji;
        private Integer precio;
        private Integer stock;
        private Boolean activo;
    }
}