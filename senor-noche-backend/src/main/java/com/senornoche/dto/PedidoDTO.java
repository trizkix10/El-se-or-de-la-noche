package com.senornoche.dto;

import lombok.Data;
import java.util.List;

public class PedidoDTO {

    @Data
    public static class Request {
        private String tipo; // LOCAL o LLEVAR
        private String metodo; // TARJETA o EFECTIVO
        private List<ItemRequest> items;
    }

    @Data
    public static class ItemRequest {
        private Integer productoId;
        private Integer cantidad;
    }

    @Data
    public static class Response {
        private Integer id;
        private String numero;
        private String tipo;
        private String metodo;
        private Integer total;
        private String hora;
        private String fecha;
        private String voucher;
        private String estadoPago;
    }
}