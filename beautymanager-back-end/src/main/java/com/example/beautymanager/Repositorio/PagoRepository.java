package com.example.beautymanager.Repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.beautymanager.Modelo.Entidad.PagoEntity;
import com.example.beautymanager.Modelo.Enums.EstadoPagoEnums;
import com.example.beautymanager.Modelo.Enums.MetodoPagoEnums;

import jakarta.persistence.LockModeType;

public interface PagoRepository extends JpaRepository<PagoEntity, Long> {

    Optional<PagoEntity> findByTurnoId(Long idTurno);

    List<PagoEntity> findByEstado(EstadoPagoEnums estado);

    List<PagoEntity> findByMetodoPago(MetodoPagoEnums metodo);

    Optional<PagoEntity> findByCompraId(Long idCompra);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PagoEntity p WHERE p.id = :idPago")
    Optional<PagoEntity> buscarPorIdConBloqueo(@Param("idPago") Long idPago);


//========================================
//Bloquear pago por turno
//========================================

@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("""
    SELECT p
    FROM PagoEntity p
    WHERE p.turno.id = :idTurno
    """)
Optional<PagoEntity> buscarPorTurnoConBloqueo(
    @Param("idTurno") Long idTurno
);


    //========================================
    //Obtener ID del turno asociado a un pago
    //========================================

    @Query("""
        SELECT t.id
        FROM PagoEntity p
        JOIN p.turno t
        WHERE p.id = :idPago
        """)
    Optional<Long> buscarIdTurnoAsociado(
        @Param("idPago") Long idPago
    );


}
