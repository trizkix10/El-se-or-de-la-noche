package com.senornoche.service;

import com.senornoche.dto.KpiDTO;
import com.senornoche.model.Comanda;
import com.senornoche.model.Pedido;
import com.senornoche.repository.PedidoRepository;
import com.senornoche.repository.ComandaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KpiService {

    private final PedidoRepository pedidoRepo;
    private final ComandaRepository comandaRepo;

    public KpiDTO.Resumen obtenerResumen() {
        List<Pedido> pedidos = pedidoRepo.findAll();
        List<Comanda> comandasEntregadas = comandaRepo.findAll().stream()
            .filter(c -> c.getHoraEntrega() != null)
            .toList();

        // 1. Contar pedidos registrados
        int totalPedidos = pedidos.size();

        // 2. Calcular ventas totales
        int sumaVentas = pedidos.stream().mapToInt(Pedido::getTotal).sum();
        String ventasFormateadas = "$" + String.format("%,d", sumaVentas).replace(',', '.');

        // 3. Calcular tiempo promedio de entrega en minutos
        String tiempoPromedio = "—";
        if (!comandasEntregadas.isEmpty()) {
            long minutosTotales = 0;
            for (Comanda c : comandasEntregadas) {
                minutosTotales += Duration.between(c.getHoraCreacion(), c.getHoraEntrega()).toMinutes();
            }
            double prom = (double) minutosTotales / comandasEntregadas.size();
            tiempoPromedio = String.format("%.1f min", prom);
        }

        // 4. Armar el DTO de Respuesta
        KpiDTO.Resumen resumen = new KpiDTO.Resumen();
        resumen.setPedidosRegistrados(totalPedidos);
        resumen.setVentasTotales(ventasFormateadas);
        resumen.setTiempoPromedioEntrega(tiempoPromedio);
        resumen.setPorcentajeVentasSistema(totalPedidos > 0 ? "100%" : "—");

        return resumen;
    }
}