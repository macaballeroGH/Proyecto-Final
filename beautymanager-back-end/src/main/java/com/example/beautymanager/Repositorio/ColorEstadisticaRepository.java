package com.example.beautymanager.Repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.beautymanager.Modelo.Entidad.ColorEstadisticaEntity;

public interface ColorEstadisticaRepository extends JpaRepository<ColorEstadisticaEntity, Long> {

    Optional<ColorEstadisticaEntity> findByClaveElemento(
        String claveElemento
    );

    boolean existsByColorHex(String colorHex);
}