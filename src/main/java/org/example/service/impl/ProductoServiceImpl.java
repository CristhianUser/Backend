package org.example.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.entity.ProductoEntity;
import org.example.repository.CategoriaRepository;
import org.example.repository.ProductoRepository;
import org.example.request.ProductoRequest;
import org.example.response.ProductoResponse;
import org.example.service.ProductoService;
import org.example.service.UploadFileService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final UploadFileService uploadFileService;

    @Override
    public ProductoEntity crearProducto(ProductoRequest productoRequest, MultipartFile file) throws IOException {
        if (productoRepository.findByNombre(productoRequest.getNombre()).isPresent()){
            throw new RuntimeException("Ya existe un producto con ese nombre");
        }
        String foto = uploadFileService.urlString(file, productoRequest.getNombre());
        ProductoEntity producto = getEntity(productoRequest);
        producto.setFoto(foto);
        return productoRepository.save(producto);
    }

    @Override
    public ProductoResponse findById(Long id) {
        ProductoEntity producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        return getResponse(producto);
    }

    @Override
    public List<ProductoResponse> lisProductoResponses() {
        return productoRepository.findAll().stream().map(this::getResponse)
                .collect(Collectors.toList());
    }

    public ProductoEntity getEntity(ProductoRequest productoRequest) {
        ProductoEntity producto = new ProductoEntity();
        producto.setNombre(productoRequest.getNombre());
        producto.setCategoria(categoriaRepository.findById(productoRequest.getIdCategoria()).orElseThrow(()-> new RuntimeException("La categoria que indicaste no existe")));
        producto.setStock(productoRequest.getStock());
        producto.setDescripcion(productoRequest.getDescripcion());
        return producto;
    }

    public ProductoResponse getResponse(ProductoEntity producto){
        ProductoResponse productoResponse = new ProductoResponse();
        productoResponse.setId(producto.getId());
        productoResponse.setNombre(producto.getNombre());
        String categoria = producto.getCategoria().getNombre();
        productoResponse.setCategoria(categoria);
        productoResponse.setStock(producto.getStock());
        productoResponse.setDescripcion(producto.getDescripcion());
        productoResponse.setFoto(producto.getFoto());
        return productoResponse;
    }
}
