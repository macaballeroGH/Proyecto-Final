package com.example.beautymanager.Repositorio;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.beautymanager.Modelo.Entidad.CierreLocalEntity;
import com.example.beautymanager.Modelo.Enums.EstadoCierreLocalEnums;

public interface CierreLocalRepository extends JpaRepository<CierreLocalEntity, Long> {

    //========================================
    //Listar cierres
    //========================================

    List<CierreLocalEntity> findAllByOrderByInicioDesc();

    //========================================
    //Buscar cierres activos que se superponen
    //con un período
    //========================================

    List<CierreLocalEntity>
        findByEstadoAndInicioLessThanAndFinGreaterThanOrderByInicioAsc(
            EstadoCierreLocalEnums estado,
            LocalDateTime fin,
            LocalDateTime inicio
        );

    //========================================
    //Verificar si existe un cierre activo
    //en un período determinado
    //========================================

    boolean existsByEstadoAndInicioLessThanAndFinGreaterThan(
        EstadoCierreLocalEnums estado,
        LocalDateTime fin,
        LocalDateTime inicio
    );
}
