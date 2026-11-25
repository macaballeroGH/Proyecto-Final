package com.example.beautymanager.Servicio.servicioImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.beautymanager.Modelo.DTO.CrearCierreLocalDTO;
import com.example.beautymanager.Modelo.DTO.CrearNotificacionDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerCierreLocalDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerImpactoCierreDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerTurnoAfectadoCierreDTO;
import com.example.beautymanager.Modelo.Entidad.CierreLocalEntity;
import com.example.beautymanager.Modelo.Entidad.EmpleadoEntity;
import com.example.beautymanager.Modelo.Entidad.TurnoEntity;
import com.example.beautymanager.Modelo.Enums.CausaReintegroEnums;
import com.example.beautymanager.Modelo.Enums.EstadoCierreLocalEnums;
import com.example.beautymanager.Modelo.Enums.EstadoReprogramacionEnums;
import com.example.beautymanager.Modelo.Enums.EstadoTurnoEnums;
import com.example.beautymanager.Repositorio.CierreLocalRepository;
import com.example.beautymanager.Repositorio.EmpleadoRepository;
import com.example.beautymanager.Repositorio.RecordatorioRepository;
import com.example.beautymanager.Repositorio.ReprogramacionTurnoRepository;
import com.example.beautymanager.Repositorio.TurnoRepository;
import com.example.beautymanager.Servicio.AuditoriaService;
import com.example.beautymanager.Servicio.CierreLocalService;
import com.example.beautymanager.Servicio.NotificacionService;
import com.example.beautymanager.Servicio.ReintegroAutomaticoService;
import com.example.beautymanager.exception.BusinessException;

import jakarta.persistence.EntityManager;

@Service 
public class CierreLocalServiceImpl implements CierreLocalService {

    private final CierreLocalRepository cierreLocalRepository;

    private final EmpleadoRepository empleadoRepository;

    private final TurnoRepository turnoRepository;

    private final AuditoriaService auditoriaService;


    private final ReprogramacionTurnoRepository
        reprogramacionTurnoRepository;

    private final RecordatorioRepository recordatorioRepository;

    private final ReintegroAutomaticoService
        reintegroAutomaticoService;

    private final NotificacionService notificacionService;

    private final EntityManager entityManager;

    public CierreLocalServiceImpl(
            CierreLocalRepository cierreLocalRepository,
            EmpleadoRepository empleadoRepository,
            TurnoRepository turnoRepository,
            ReprogramacionTurnoRepository reprogramacionTurnoRepository,
            RecordatorioRepository recordatorioRepository,
            ReintegroAutomaticoService reintegroAutomaticoService,
            NotificacionService notificacionService,
            EntityManager entityManager, AuditoriaService auditoriaService) {

        this.cierreLocalRepository = cierreLocalRepository;
        this.empleadoRepository = empleadoRepository;
        this.turnoRepository = turnoRepository;
        this.reprogramacionTurnoRepository =
            reprogramacionTurnoRepository;
        this.recordatorioRepository = recordatorioRepository;
        this.reintegroAutomaticoService =
            reintegroAutomaticoService;
        this.notificacionService = notificacionService;
        this.entityManager = entityManager;
        this.auditoriaService = auditoriaService;
    }

    //========================================
    //Previsualizar impacto de un cierre
    //========================================

    @Override
    @Transactional(readOnly = true)
    public ObtenerImpactoCierreDTO previsualizarCierre(
            LocalDateTime inicio,
            LocalDateTime fin) {

        validarRango(inicio, fin);

        return calcularImpacto(buscarTurnosAfectados(inicio, fin));
    }

    //========================================
    //Calcular turnos y reintegros
    //========================================

    private ObtenerImpactoCierreDTO calcularImpacto(
        List<TurnoEntity> turnos) {


        ObtenerImpactoCierreDTO resultado =
            new ObtenerImpactoCierreDTO();

        resultado.setCantidadTurnos(turnos.size());

        LocalDateTime ahora = LocalDateTime.now();

        for (TurnoEntity turno : turnos) {

            ObtenerTurnoAfectadoCierreDTO detalle =
                new ObtenerTurnoAfectadoCierreDTO();

            detalle.setIdTurno(turno.getId());
            detalle.setInicio(turno.getFechaHoraInicio());
            detalle.setFin(turno.getFechaHoraFin());
            detalle.setEstadoTurno(turno.getEstadoTurno());

            String nombreClienta =
                turno.getCliente().getUsuario().getNombre()
                + " "
                + turno.getCliente().getUsuario().getApellido();

            detalle.setNombreClienta(nombreClienta);

            //====================================
            //Impedir turnos que ya comenzaron
            //====================================

            if (
                turno.getEstadoTurno() == EstadoTurnoEnums.EN_CURSO ||
                turno.getFechaHoraInicio() == null ||
                !turno.getFechaHoraInicio().isAfter(ahora)
            ) {

                detalle.setPuedeResolverse(false);

                detalle.setObservacion(
                    "El turno ya comenzó o está en curso."
                );

                resultado.setPuedeConfirmarse(false);

                resultado.getTurnos().add(detalle);

                continue;
            }

            //====================================
            //Consultar reintegro correspondiente
            //====================================

            try {

                BigDecimal monto =
                    reintegroAutomaticoService.previsualizar(
                        turno,
                        CausaReintegroEnums.CIERRE_NEGOCIO,
                        ahora
                    );

                detalle.setMontoReintegro(monto);

                if (monto.compareTo(BigDecimal.ZERO) > 0) {

                    detalle.setObservacion(
                        "Cancelación con reintegro del 100 %."
                    );

                } else {

                    detalle.setObservacion(
                        "Cancelación sin reintegro pendiente."
                    );
                }

                resultado.setTotalReintegrar(
                    resultado.getTotalReintegrar().add(monto)
                );

            } catch (BusinessException e) {

                detalle.setPuedeResolverse(false);
                detalle.setObservacion(e.getMessage());

                resultado.setPuedeConfirmarse(false);
            }

            resultado.getTurnos().add(detalle);
        }

        return resultado;
    }

    //========================================
    //Crear cierre y resolver turnos
    //========================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ObtenerCierreLocalDTO crearCierre(
            CrearCierreLocalDTO datos) {

        if (datos == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Los datos del cierre son obligatorios."
            );
        }

        LocalDateTime inicio = datos.getInicio();
        LocalDateTime fin = datos.getFin();

        validarRango(inicio, fin);

        if (!fin.isAfter(LocalDateTime.now())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El cierre debe finalizar en el futuro."
            );
        }

        String motivo = datos.getMotivo() == null
            ? ""
            : datos.getMotivo().trim();

        if (motivo.isBlank() || motivo.length() > 500) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El motivo debe tener entre 1 y 500 caracteres."
            );
        }

        //====================================
        //Coordinar con nuevas reservas
        //====================================

        bloquearEmpleadas();

        //====================================
        //Evitar cierres superpuestos
        //====================================

        if (existeCierreEnRango(inicio, fin)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe un cierre activo en ese período."
            );
        }
       
//====================================
//Bloquear turnos afectados
//====================================

List<TurnoEntity> turnos =
    bloquearTurnosAfectados(inicio, fin);

//====================================
//Recalcular impacto con turnos bloqueados
//====================================

ObtenerImpactoCierreDTO impacto =
    calcularImpacto(turnos);


        if (!Boolean.TRUE.equals(
                impacto.getPuedeConfirmarse()
        )) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Hay turnos que no pueden cancelarse "
                + "o reintegrarse automáticamente."
            );
        }

        //====================================
        //Exigir confirmación explícita
        //====================================

        if (
            impacto.getCantidadTurnos() > 0 &&
            !Boolean.TRUE.equals(
                datos.getConfirmarCancelaciones()
            )
        ) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El cierre afecta turnos existentes. "
                + "Debés confirmar sus cancelaciones."
            );
        }
       
//====================================
//Cancelar y reintegrar turnos bloqueados
//====================================

for (TurnoEntity turno : turnos) {

    cancelarTurnoPorCierre(turno, motivo);
}


        //====================================
        //Guardar cierre
        //====================================

        CierreLocalEntity cierre = new CierreLocalEntity();

        cierre.setInicio(inicio);
        cierre.setFin(fin);
        cierre.setMotivo(motivo);
        cierre.setEstado(EstadoCierreLocalEnums.ACTIVO);

        
        cierre = cierreLocalRepository.saveAndFlush(cierre);

        auditoriaService.registrarCambioSesion(
            "CREAR_CIERRE_LOCAL",
            "cierre_local",
            cierre.getId(),
            "Se creó un cierre temporal del negocio.",
            Map.of(),
            Map.of(
                "inicio", cierre.getInicio(),
                "fin", cierre.getFin(),
                "motivo", cierre.getMotivo(),
                "estado", cierre.getEstado(),
                "turnosAfectados", turnos.size()
            )
        );

        return toMap(cierre);

    }

    //========================================
    //Bloquear empleadas en orden
    //========================================

    private void bloquearEmpleadas() {

        List<Long> idsEmpleadas = empleadoRepository
            .findAll()
            .stream()
            .map(EmpleadoEntity::getId)
            .sorted()
            .toList();

        for (Long idEmpleada : idsEmpleadas) {

            empleadoRepository.bloquearParaReserva(idEmpleada)
                .orElseThrow(() ->
                    new BusinessException(
                        "No se pudo bloquear la agenda "
                        + "de la empleada " + idEmpleada
                    )
                );
        }
    }


//========================================
//Bloquear turnos afectados por un cierre
//========================================

private List<TurnoEntity> bloquearTurnosAfectados(
        LocalDateTime inicio,
        LocalDateTime fin) {

    //====================================
    //Identificar los turnos afectados
    //====================================

    List<Long> idsTurnos = entityManager
        .createQuery(
            """
            SELECT t.id
            FROM TurnoEntity t
            WHERE t.fechaHoraInicio < :fin
              AND t.fechaHoraFin > :inicio
              AND t.estadoTurno IN :estados
            ORDER BY t.id ASC
            """,
            Long.class
        )
        .setParameter("inicio", inicio)
        .setParameter("fin", fin)
        .setParameter(
            "estados",
            List.of(
                EstadoTurnoEnums.PENDIENTE,
                EstadoTurnoEnums.CONFIRMADO,
                EstadoTurnoEnums.EN_CURSO
            )
        )
        .getResultList();

    List<TurnoEntity> turnosBloqueados =
        new ArrayList<>();

    //====================================
    //Bloquear turnos en orden de ID
    //====================================

    for (Long idTurno : idsTurnos) {

        TurnoEntity turno = turnoRepository
            .buscarPorIdConBloqueo(idTurno)
            .orElseThrow(() ->
                new BusinessException(
                    "Turno no encontrado: " + idTurno
                )
            );

        //====================================
        //Actualizar datos después del bloqueo
        //====================================

        entityManager.refresh(turno);

        //====================================
        //Revalidar si sigue afectado
        //====================================

        EstadoTurnoEnums estado =
            turno.getEstadoTurno();

        boolean estadoAfectado =
            estado == EstadoTurnoEnums.PENDIENTE ||
            estado == EstadoTurnoEnums.CONFIRMADO ||
            estado == EstadoTurnoEnums.EN_CURSO;

        boolean horarioAfectado =
            turno.getFechaHoraInicio() != null &&
            turno.getFechaHoraFin() != null &&
            turno.getFechaHoraInicio().isBefore(fin) &&
            turno.getFechaHoraFin().isAfter(inicio);

        if (estadoAfectado && horarioAfectado) {
            turnosBloqueados.add(turno);
        }
    }

    //====================================
    //Ordenar para mostrar cronológicamente
    //====================================

    turnosBloqueados.sort(
        (a, b) -> a.getFechaHoraInicio()
            .compareTo(b.getFechaHoraInicio())
    );

    return turnosBloqueados;
}


    //========================================
    //Cancelar turno por cierre
    //========================================

    private void cancelarTurnoPorCierre(
            TurnoEntity turno,
            String motivoCierre) {

        LocalDateTime ahora = LocalDateTime.now();

        if (
            turno.getEstadoTurno() != EstadoTurnoEnums.PENDIENTE &&
            turno.getEstadoTurno() != EstadoTurnoEnums.CONFIRMADO
        ) {

            throw new BusinessException(
                "El turno " + turno.getId()
                + " no puede cancelarse por cierre"
            );
        }

        if (!turno.getFechaHoraInicio().isAfter(ahora)) {

            throw new BusinessException(
                "El turno " + turno.getId()
                + " ya comenzó"
            );
        }

        //====================================
        //Cambiar estado
        //====================================


        EstadoTurnoEnums estadoAnterior = turno.getEstadoTurno();


        turno.setEstadoTurno(EstadoTurnoEnums.CANCELADO);

        turnoRepository.saveAndFlush(turno);

        //====================================
        //Procesar reintegro automático
        //====================================

        BigDecimal montoReintegrado =
            reintegroAutomaticoService.procesar(
                turno,
                CausaReintegroEnums.CIERRE_NEGOCIO,
                ahora
            );

        //====================================
        //Anular reprogramación pendiente
        //====================================

        reprogramacionTurnoRepository
            .findByTurnoIdAndEstadoPropuesta(
                turno.getId(),
                EstadoReprogramacionEnums.PENDIENTE
            )
            .ifPresent(propuesta -> {

                propuesta.setEstadoPropuesta(
                    EstadoReprogramacionEnums.ANULADA
                );

                propuesta.setFechaRespuesta(
                    LocalDateTime.now()
                );

                reprogramacionTurnoRepository.save(
                    propuesta
                );
            });

        //====================================
        //Eliminar recordatorios no enviados
        //====================================

        recordatorioRepository.deleteAll(
            recordatorioRepository.findByTurnoIdAndEnviadoFalse(
                turno.getId()
            )
        );

        //====================================
        //Notificar a la clienta
        //====================================

        DateTimeFormatter formato =
            DateTimeFormatter.ofPattern(
                "dd/MM/yyyy 'a las' HH:mm"
            );

        String mensaje =
            "Tu turno del "
            + turno.getFechaHoraInicio().format(formato)
            + " fue cancelado por cierre del local. "
            + "Motivo: "
            + motivoCierre
            + ".";

        if (montoReintegrado.compareTo(BigDecimal.ZERO) > 0) {

            mensaje +=
                " Se reintegraron $"
                + montoReintegrado.toPlainString()
                + " a tu billetera.";
        }

        CrearNotificacionDTO notificacion =
            new CrearNotificacionDTO();

        notificacion.setIdUsuario(
            turno.getCliente().getUsuario().getId()
        );

        notificacion.setMensaje(mensaje);

        notificacionService.crearNotificacion(notificacion);


        auditoriaService.registrarCambioSesion(
            "ACTUALIZAR_ESTADO_TURNO_POR_CIERRE",
            "turno",
            turno.getId(),
            "Turno cancelado por cierre del negocio.",
            Map.of(
                "estado", estadoAnterior
            ),
            Map.of(
                "estado", EstadoTurnoEnums.CANCELADO,
                "causa", "CIERRE_NEGOCIO",
                "montoReintegrado", montoReintegrado
            )
        );

    }

    //========================================
    //Buscar turnos afectados
    //========================================

    private List<TurnoEntity> buscarTurnosAfectados(
            LocalDateTime inicio,
            LocalDateTime fin) {

        return entityManager.createQuery(
            """
            SELECT t
            FROM TurnoEntity t
            WHERE t.fechaHoraInicio < :fin
              AND t.fechaHoraFin > :inicio
              AND t.estadoTurno IN :estados
            ORDER BY t.fechaHoraInicio ASC
            """,
            TurnoEntity.class
        )
        .setParameter("inicio", inicio)
        .setParameter("fin", fin)
        .setParameter(
            "estados",
            List.of(
                EstadoTurnoEnums.PENDIENTE,
                EstadoTurnoEnums.CONFIRMADO,
                EstadoTurnoEnums.EN_CURSO
            )
        )
        .getResultList();
    }

    //========================================
    //Cancelar cierre programado
    //========================================

    @Override
    @Transactional
    public ObtenerCierreLocalDTO cancelarCierre(
            Long idCierreLocal) {

        CierreLocalEntity cierre =
            cierreLocalRepository.findById(idCierreLocal)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el cierre del local."
                    )
                );

        if (
            cierre.getEstado() ==
            EstadoCierreLocalEnums.CANCELADO
        ) {
            return toMap(cierre);
        }

        EstadoCierreLocalEnums estadoAnterior = cierre.getEstado();

        cierre.setEstado(EstadoCierreLocalEnums.CANCELADO);

        
        cierre = cierreLocalRepository.saveAndFlush(cierre);

        auditoriaService.registrarCambioSesion(
            "ACTUALIZAR_ESTADO_CIERRE_LOCAL",
            "cierre_local",
            cierre.getId(),
            "Se canceló el cierre temporal del negocio.",
            Map.of(
                "estado", estadoAnterior
            ),
            Map.of(
                "estado", cierre.getEstado()
            )
        );

        return toMap(cierre);

    }

    //========================================
    //Listar todos
    //========================================

    @Override
    @Transactional(readOnly = true)
    public List<ObtenerCierreLocalDTO> listarTodos() {

        return cierreLocalRepository
            .findAllByOrderByInicioDesc()
            .stream()
            .map(this::toMap)
            .toList();
    }

    //========================================
    //Listar activos en un rango
    //========================================

    @Override
    @Transactional(readOnly = true)
    public List<ObtenerCierreLocalDTO> listarActivosEnRango(
            LocalDateTime inicio,
            LocalDateTime fin) {

        validarRango(inicio, fin);

        return cierreLocalRepository
            .findByEstadoAndInicioLessThanAndFinGreaterThanOrderByInicioAsc(
                EstadoCierreLocalEnums.ACTIVO,
                fin,
                inicio
            )
            .stream()
            .map(this::toMap)
            .toList();
    }

    //========================================
    //Verificar existencia de cierre
    //========================================

    @Override
    @Transactional(readOnly = true)
    public boolean existeCierreEnRango(
            LocalDateTime inicio,
            LocalDateTime fin) {

        validarRango(inicio, fin);

        return cierreLocalRepository
            .existsByEstadoAndInicioLessThanAndFinGreaterThan(
                EstadoCierreLocalEnums.ACTIVO,
                fin,
                inicio
            );
    }

    //========================================
    //Validar local abierto
    //========================================

    @Override
    @Transactional(readOnly = true)
    public void validarLocalAbierto(
            LocalDateTime inicio,
            LocalDateTime fin) {

        if (existeCierreEnRango(inicio, fin)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El local estará cerrado en "
                + "el horario seleccionado."
            );
        }
    }

    //========================================
    //Validar rango
    //========================================

    private void validarRango(
            LocalDateTime inicio,
            LocalDateTime fin) {

        if (inicio == null || fin == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debés indicar el inicio y fin del cierre."
            );
        }

        if (!fin.isAfter(inicio)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La finalización debe ser posterior al inicio."
            );
        }
    }

    //========================================
    //Convertir entidad a DTO
    //========================================

    private ObtenerCierreLocalDTO toMap(
            CierreLocalEntity cierre) {

        ObtenerCierreLocalDTO dto =
            new ObtenerCierreLocalDTO();

        dto.setIdCierreLocal(cierre.getId());
        dto.setInicio(cierre.getInicio());
        dto.setFin(cierre.getFin());
        dto.setMotivo(cierre.getMotivo());
        dto.setEstado(cierre.getEstado());
        dto.setFechaCreacion(cierre.getFechaCreacion());

        return dto;
    }
}
