package com.example.beautymanager.Repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.beautymanager.Modelo.Entidad.ReintegroEntity;

public interface ReintegroRepository extends JpaRepository<ReintegroEntity, Long> {

    // Buscar un reintegro por el pago original.
    Optional<ReintegroEntity> findByPago_Id(Long idPago);

    // Comprobar si un pago ya tiene un reintegro.
    boolean existsByPago_Id(Long idPago);
}
