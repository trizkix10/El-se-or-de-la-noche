package com.senornoche.service;

import com.senornoche.dto.ProductoDTO;
import com.senornoche.model.Producto;
import com.senornoche.model.Categoria;
import com.senornoche.repository.ProductoRepository;
import com.senornoche.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepo;
    private final CategoriaRepository categoriaRepo;

    // Para el cajero: solo productos activos
    public List<ProductoDTO.Response> listarActivos() {
        return productoRepo.findAll().stream()
            .filter(Producto::getActivo)
            .map(this::convertirADto)
            .collect(Collectors.toList());
    }

    // Para el administrador: todos los productos (activos e inactivos)
    public List<ProductoDTO.Response> listarTodos() {
        return productoRepo.findAll().stream()
            .map(this::convertirADto)
            .collect(Collectors.toList());
    }

    @Transactional
    public ProductoDTO.Response crear(ProductoDTO.Request req) {
        Categoria cat = categoriaRepo.findById(req.getCategoriaId())
            .orElseThrow(() -> new NoSuchElementException("Categoría no encontrada"));

        Producto p = Producto.builder()
            .nombre(req.getNombre())
            .categoria(cat)
            .emoji(req.getEmoji())
            .precio(req.getPrecio())
            .stock(req.getStock())
            .activo(true)
            .build();

        return convertirADto(productoRepo.save(p));
    }

    @Transactional
    public ProductoDTO.Response actualizar(Integer id, ProductoDTO.Request req) {
        Producto p = productoRepo.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Producto no encontrado"));
        
        Categoria cat = categoriaRepo.findById(req.getCategoriaId())
            .orElseThrow(() -> new NoSuchElementException("Categoría no encontrada"));

        p.setNombre(req.getNombre());
        p.setCategoria(cat);
        p.setEmoji(req.getEmoji());
        p.setPrecio(req.getPrecio());
        p.setStock(req.getStock());

        return convertirADto(productoRepo.save(p));
    }

    @Transactional
    public ProductoDTO.Response toggleActivo(Integer id) {
        Producto p = productoRepo.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Producto no encontrado"));
        p.setActivo(!p.getActivo());
        return convertirADto(productoRepo.save(p));
    }

    // Método auxiliar para aplanar el objeto y enviarlo como pide tu HTML
    private ProductoDTO.Response convertirADto(Producto p) {
        ProductoDTO.Response res = new ProductoDTO.Response();
        res.setId(p.getId());
        res.setNombre(p.getNombre());
        res.setCat(p.getCategoria().getNombre()); 
        res.setEmoji(p.getEmoji());
        res.setPrecio(p.getPrecio());
        res.setStock(p.getStock());
        res.setActivo(p.getActivo());
        return res;
    }
}