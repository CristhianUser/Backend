package org.example.controller;

import feign.Response;
import lombok.RequiredArgsConstructor;
import org.example.constants.Constans;
import org.example.entity.ProductoEntity;
import org.example.request.ProductoRequest;
import org.example.response.ProductoResponse;
import org.example.service.ProductoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RequestMapping("/api/admin/v1")
@RequiredArgsConstructor
@RestController
public class ProductController {

    private final ProductoService productoService;

    @GetMapping("/listProductos")
    public ResponseEntity<List<ProductoResponse>> listProductos(){
        return ResponseEntity.ok(productoService.lisProductoResponses());
    }

    @PostMapping("/createProducto")
    public ResponseEntity<ProductoEntity> crearProducto(@RequestPart("fotoFile")MultipartFile file,
                                                        @RequestPart("producto") ProductoRequest productoRequest) throws IOException {
        return ResponseEntity.ok(productoService.crearProducto(productoRequest,file));
    }

    @GetMapping("/producto/{id}")
    public ResponseEntity<ProductoResponse> findByProducto(@PathVariable Long id){
        return ResponseEntity.ok(productoService.findById(id));
    }

}
