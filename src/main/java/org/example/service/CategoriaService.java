package org.example.service;

import org.example.entity.CategoriaEntity;
import org.example.request.CategoriaRequest;

import java.util.List;

public interface CategoriaService {
    List<CategoriaEntity> listarCategoria();
    CategoriaEntity crearCategoria(CategoriaRequest categoriaRequest);
    CategoriaEntity findById(Long id);
}
