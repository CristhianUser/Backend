package org.example.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.entity.CategoriaEntity;
import org.example.repository.CategoriaRepository;
import org.example.request.CategoriaRequest;
import org.example.service.CategoriaService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoriaServiceImpl implements CategoriaService{

    private final CategoriaRepository categoriaRepository;

    @Override
    public List<CategoriaEntity> listarCategoria() {
        return categoriaRepository.findAll();
    }

    @Override
    public CategoriaEntity crearCategoria(CategoriaRequest categoriaRequest) {
        String nombreNormalizado = categoriaRequest.getNombre()
                .trim()
                .toUpperCase();

        if (categoriaRepository.findByNombre(nombreNormalizado).isPresent()){
            throw new RuntimeException("Ya existe una categoría con el nombre: " + nombreNormalizado);
        }
        CategoriaEntity categoria = new CategoriaEntity();
        categoria.setNombre(categoriaRequest.getNombre().trim());

        return categoriaRepository.save(categoria);
    }

    @Override
    public CategoriaEntity findById(Long id) {
        Optional<CategoriaEntity> categoria = categoriaRepository.findById(id);
        if (categoria.isEmpty()){
            throw new RuntimeException("La categoria buscada no existe en la BD");
        }
        return categoria.get();
    }
}
