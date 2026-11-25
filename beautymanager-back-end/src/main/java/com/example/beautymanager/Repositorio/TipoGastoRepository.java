package com.example.beautymanager.Repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.beautymanager.Modelo.Entidad.TipoGastoEntity;
import com.example.beautymanager.Modelo.Enums.EstadoTipoGastoEnums;

public interface TipoGastoRepository extends JpaRepository<TipoGastoEntity, Long> {
    
    Optional<TipoGastoEntity> findByNombreGastoIgnoreCase(
        String nombreGasto
    );

    boolean existsByNombreGastoIgnoreCase(
        String nombreGasto
    );

    boolean existsByNombreGastoIgnoreCaseAndIdNot(
        String nombreGasto,
        Long id
    );

    List<TipoGastoEntity> findByNombreGastoContainingIgnoreCase(
        String nombreGasto
    );

    List<TipoGastoEntity> findByDescripcionContainingIgnoreCase(
        String descripcion
    );

    List<TipoGastoEntity> findAllByOrderByNombreGastoAsc();

    List<TipoGastoEntity> findByEstado(
        EstadoTipoGastoEnums estado
    );
}
