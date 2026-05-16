package org.example.repository;

import org.example.entity.CategoriaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<CategoriaEntity,Long> {
    Optional<CategoriaEntity> findByNombre(String nombre);
}
