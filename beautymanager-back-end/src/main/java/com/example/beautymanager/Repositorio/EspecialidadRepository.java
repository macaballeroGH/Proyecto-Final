package com.example.beautymanager.Repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.beautymanager.Modelo.Entidad.EspecialidadEntity;
import com.example.beautymanager.Modelo.Enums.EstadoEspecialidadEnums;

public interface EspecialidadRepository extends JpaRepository<EspecialidadEntity, Long> {

    Optional<EspecialidadEntity> findByCodigoLegado(String codigoLegado);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    List<EspecialidadEntity> findAllByOrderByNombreAsc();

    List<EspecialidadEntity> findByEstadoOrderByNombreAsc(EstadoEspecialidadEnums estado);
}
