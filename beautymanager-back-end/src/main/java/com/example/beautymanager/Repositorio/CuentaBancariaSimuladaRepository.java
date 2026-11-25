package com.example.beautymanager.Repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.beautymanager.Modelo.Entidad.CuentaBancariaSimuladaEntity;
import com.example.beautymanager.Modelo.Entidad.UsuarioEntity;

import jakarta.persistence.LockModeType;

public interface CuentaBancariaSimuladaRepository extends JpaRepository<CuentaBancariaSimuladaEntity, Long> {

    //========================================
    //Buscar cuenta por usuario
    //========================================

    Optional<CuentaBancariaSimuladaEntity> findByUsuario(
        UsuarioEntity usuario
    );

    //========================================
    //Buscar cuenta con bloqueo
    //========================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c
        FROM CuentaBancariaSimuladaEntity c
        WHERE c.usuario.id = :idUsuario
    """)
    Optional<CuentaBancariaSimuladaEntity> buscarPorUsuarioConBloqueo(
        @Param("idUsuario") Long idUsuario
    );
}
