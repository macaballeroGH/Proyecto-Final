package com.example.beautymanager.Repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.beautymanager.Modelo.Entidad.EstadisticaPersonalizadaEntity;

public interface EstadisticaPersonalizadaRepository extends JpaRepository<EstadisticaPersonalizadaEntity, Long> {

    List<EstadisticaPersonalizadaEntity> findAllByOrderByIdDesc();

    boolean existsByNombreIgnoreCase(String nombre);
}
