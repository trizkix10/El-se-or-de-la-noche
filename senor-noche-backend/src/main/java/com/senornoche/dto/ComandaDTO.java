package com.senornoche.dto;

import lombok.Data;
import java.util.List;

public class ComandaDTO {

    @Data
    public static class Response {
        private Integer id;
        private String numero;
        private String tipo; 
        private String estado; 
        private String horaCreacion;
        private String metodo;
        private List<ItemResponse> items;
    }

    @Data
    public static class ItemResponse {
        private String nombre;
        private Integer cantidad;
        private String emoji;
    }
}