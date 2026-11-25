package com.example.beautymanager.Repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.beautymanager.Modelo.Entidad.MotivoReintegroEntity;
import com.example.beautymanager.Modelo.Enums.EstadoMotivoReintegroEnums;

public interface MotivoReintegroRepository extends JpaRepository<MotivoReintegroEntity, Long> {

    // Comprobar nombres duplicados.
    boolean existsByNombreIgnoreCase(String nombre);

    // Buscar por nombre.
    Optional<MotivoReintegroEntity> findByNombreIgnoreCase(
        String nombre
    );

    // Listar todos, ordenados alfabéticamente.
    List<MotivoReintegroEntity> findAllByOrderByNombreAsc();

    // Listar por estado.
    List<MotivoReintegroEntity> findByEstadoOrderByNombreAsc(
        EstadoMotivoReintegroEnums estado
    );
}
