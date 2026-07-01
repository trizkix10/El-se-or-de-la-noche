package com.senornoche.repository;

import com.senornoche.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List; // Asegúrate de tener este import

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    
    List<Pedido> findTop10ByOrderByCreadoEnDesc();
}