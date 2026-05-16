package org.example.service;

import org.example.entity.ProductoEntity;
import org.example.request.ProductoRequest;
import org.example.response.ProductoResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ProductoService {
    ProductoEntity crearProducto(ProductoRequest productoRequest, MultipartFile file) throws IOException;
    ProductoResponse findById(Long id);
    List<ProductoResponse> lisProductoResponses();
}
