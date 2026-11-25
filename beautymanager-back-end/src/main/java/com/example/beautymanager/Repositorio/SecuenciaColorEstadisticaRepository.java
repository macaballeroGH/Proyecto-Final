package com.example.beautymanager.Repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.beautymanager.Modelo.Entidad.SecuenciaColorEstadisticaEntity;

import jakarta.persistence.LockModeType;

public interface SecuenciaColorEstadisticaRepository extends JpaRepository<SecuenciaColorEstadisticaEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s
        FROM SecuenciaColorEstadisticaEntity s
        WHERE s.id = :id
        """)
    Optional<SecuenciaColorEstadisticaEntity> bloquearSecuencia(
        @Param("id") Long id
    );
}
