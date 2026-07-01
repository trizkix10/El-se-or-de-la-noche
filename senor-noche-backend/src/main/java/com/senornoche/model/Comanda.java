package com.senornoche.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "comandas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Comanda {

    public enum EstadoComanda {
        EN_PREPARACION,
        LISTO_LOCAL,
        LISTO_LLEVAR,
        ENTREGADO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false, unique = true)
    private Pedido pedido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoComanda estado = EstadoComanda.EN_PREPARACION;

    @Column(name = "hora_creacion", nullable = false, updatable = false)
    private LocalDateTime horaCreacion = LocalDateTime.now();

    @Column(name = "hora_entrega")
    private LocalDateTime horaEntrega;
}
