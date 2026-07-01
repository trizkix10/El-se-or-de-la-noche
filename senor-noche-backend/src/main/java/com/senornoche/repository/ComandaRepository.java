package com.senornoche.repository;

import com.senornoche.model.Comanda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ComandaRepository extends JpaRepository<Comanda, Integer> {
    // Para la pantalla de la cocina necesitamos solo las que no estén entregadas
    // Asumiendo que usas un String o Enum para el estado (ej: 'EN_PREPARACION')
    List<Comanda> findByEstadoNot(String estado);
}