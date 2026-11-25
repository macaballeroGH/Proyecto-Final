package com.example.beautymanager.Repositorio;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.beautymanager.Modelo.Entidad.TurnoEntity;
import com.example.beautymanager.Modelo.Enums.EstadoTurnoEnums;

import jakarta.persistence.LockModeType;

public interface TurnoRepository extends JpaRepository<TurnoEntity, Long> {
    List<TurnoEntity> findByFechaHoraInicioBetween(LocalDateTime inicio, LocalDateTime fin);

    List<TurnoEntity> findByFechaHoraInicioAfter(LocalDateTime fecha);

    List<TurnoEntity> findByClienteId(Long idCliente);

    List<TurnoEntity> findByEmpleadoId(Long idEmpleado);

    @Query("SELECT DISTINCT t FROM TurnoEntity t JOIN t.servicios ts WHERE ts.servicio.id = :idServicio")
    List<TurnoEntity> findByServicioId(@Param("idServicio") Long idServicio);

    List<TurnoEntity> findByEstadoTurno(EstadoTurnoEnums estadoTurno);

    List<TurnoEntity> findByClienteIdAndFechaHoraInicioBetween(Long idCliente, LocalDateTime inicio, LocalDateTime fin);

    List<TurnoEntity> findByEmpleadoIdAndFechaHoraInicioBetween(Long idEmpleado, LocalDateTime inicio, LocalDateTime fin);

    @Query("SELECT DISTINCT t FROM TurnoEntity t JOIN t.servicios ts WHERE ts.servicio.id = :idServicio AND t.fechaHoraInicio BETWEEN :inicio AND :fin")
    List<TurnoEntity> findByServicioIdAndFechaHoraInicioBetween(@Param("idServicio") Long idServicio, @Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    List<TurnoEntity> findByReservaId(Long idReserva);

    List<TurnoEntity> findByEstadoTurnoAndFechaHoraInicioBetween(EstadoTurnoEnums estadoTurno, LocalDateTime inicio, LocalDateTime fin);

    List<TurnoEntity> findByEmpleadoIdAndFechaHoraInicioLessThanAndFechaHoraFinGreaterThan(Long idEmpleado, LocalDateTime inicio, LocalDateTime fin);

    List<TurnoEntity> findByClienteIdAndFechaHoraInicioLessThanAndFechaHoraFinGreaterThan(Long idCliente, LocalDateTime inicio, LocalDateTime fin);

    List<TurnoEntity>
        findByEmpleadoIdAndIdNotAndFechaHoraInicioLessThanAndFechaHoraFinGreaterThan(
            Long idEmpleado,
            Long idTurno,
            LocalDateTime fin,
            LocalDateTime inicio
        );

    List<TurnoEntity>
        findByClienteIdAndIdNotAndFechaHoraInicioLessThanAndFechaHoraFinGreaterThan(
            Long idCliente,
            Long idTurno,
            LocalDateTime fin,
            LocalDateTime inicio
        );

    @Query("""
        SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END
        FROM TurnoEntity t
        WHERE t.empleado.id = :idEmpleado
          AND t.cliente.id = :idCliente
          AND t.estadoTurno IN :estadosPermitidos
          AND t.fechaHoraFin >= :fechaActual
    """)
    boolean existeTurnoVigenteEntreEmpleadoYCliente(
        @Param("idEmpleado") Long idEmpleado,
        @Param("idCliente") Long idCliente,
        @Param("estadosPermitidos") List<EstadoTurnoEnums> estadosPermitidos,
        @Param("fechaActual") LocalDateTime fechaActual
    );


    //========================================
    //Bloquear turno durante operaciones
    //de pago, cancelación y reintegro
    //========================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT t
        FROM TurnoEntity t
        WHERE t.id = :idTurno
        """)
    Optional<TurnoEntity> buscarPorIdConBloqueo(
        @Param("idTurno") Long idTurno
    );


    //========================================
    //Obtener clienta asociada a un turno
    //========================================

    @Query("""
        SELECT t.cliente.id
        FROM TurnoEntity t
        WHERE t.id = :idTurno
        """)
    Optional<Long> buscarIdClientePorTurno(
        @Param("idTurno") Long idTurno
    );


//========================================
//Obtener empleada asignada a un turno
//========================================

@Query("""
    SELECT t.empleado.id
    FROM TurnoEntity t
    WHERE t.id = :idTurno
    """)
Optional<Long> buscarIdEmpleadoPorTurno(
    @Param("idTurno") Long idTurno
);

}