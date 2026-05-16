package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.entity.CategoriaEntity;
import org.example.request.CategoriaRequest;
import org.example.service.CategoriaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/v1")
@RequiredArgsConstructor
public class CategoriaController {
    private final CategoriaService categoriaService;

    @PostMapping("/createCategoria")
    public CategoriaEntity crearCategoria(@RequestBody CategoriaRequest categoriaRequest){
        return categoriaService.crearCategoria(categoriaRequest);
    }

    @GetMapping("/categoria/{id}")
    public CategoriaEntity findByCategoria(@PathVariable Long id){
        return categoriaService.findById(id);
    }

    @GetMapping("/listCategorias")
    public ResponseEntity<List<CategoriaEntity>> listCategorias(){
        return ResponseEntity.ok(categoriaService.listarCategoria());
    }

}
