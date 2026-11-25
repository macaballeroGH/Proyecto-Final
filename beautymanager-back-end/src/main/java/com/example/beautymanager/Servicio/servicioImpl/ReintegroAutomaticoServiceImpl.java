package com.example.beautymanager.Servicio.servicioImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.example.beautymanager.Modelo.Entidad.PagoEntity;
import com.example.beautymanager.Modelo.Entidad.TurnoEntity;
import com.example.beautymanager.Modelo.Enums.CausaReintegroEnums;
import com.example.beautymanager.Modelo.Enums.EstadoPagoEnums;
import com.example.beautymanager.Modelo.Enums.EstadoTurnoEnums;
import com.example.beautymanager.Modelo.Enums.MetodoPagoEnums;
import com.example.beautymanager.Modelo.Enums.OrigenCobroEnums;
import com.example.beautymanager.Repositorio.PagoRepository;
import com.example.beautymanager.Servicio.ReintegroAutomaticoService;
import com.example.beautymanager.Servicio.ReintegroService;
import com.example.beautymanager.exception.BusinessException;
import com.example.beautymanager.utils.PoliticaReintegro;

@Service 
public class ReintegroAutomaticoServiceImpl implements ReintegroAutomaticoService {

    private final PagoRepository pagoRepository;

    private final ReintegroService reintegroService;

    public ReintegroAutomaticoServiceImpl(
            PagoRepository pagoRepository,
            ReintegroService reintegroService) {

        this.pagoRepository = pagoRepository;
        this.reintegroService = reintegroService;
    }

    //========================================
    //Previsualizar reintegro
    //========================================

    @Override
    @Transactional(readOnly = true)
    public BigDecimal previsualizar(
            TurnoEntity turno,
            CausaReintegroEnums causa,
            LocalDateTime fechaEvento) {

        validarDatos(turno, causa, fechaEvento);

        PagoEntity pago = pagoRepository
            .findByTurnoId(turno.getId())
            .orElse(null);

        if (pago == null) {
            return BigDecimal.ZERO;
        }

        return calcularMonto(
            pago,
            turno,
            causa,
            fechaEvento
        );
    }

    //========================================
    //Procesar automáticamente
    //========================================

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public BigDecimal procesar(
            TurnoEntity turno,
            CausaReintegroEnums causa,
            LocalDateTime fechaEvento) {

        validarDatos(turno, causa, fechaEvento);

        //====================================
        //Validar estado final del turno
        //====================================

        EstadoTurnoEnums estado = turno.getEstadoTurno();

        if (
            estado != EstadoTurnoEnums.CANCELADO &&
            estado != EstadoTurnoEnums.RECHAZADO &&
            estado != EstadoTurnoEnums.AUSENTE
        ) {
            throw new BusinessException(
                "El turno todavía no tiene un estado "
                + "que permita procesar el reintegro"
            );
        }

        //====================================
        //Buscar pago asociado
        //====================================
    
PagoEntity pago = pagoRepository
    .buscarPorTurnoConBloqueo(turno.getId())
    .orElse(null);


        //Turno sin pago: no hay dinero que devolver.
        if (pago == null) {
            return BigDecimal.ZERO;
        }

        //====================================
        //Pago pendiente
        //====================================

        if (pago.getEstado() == EstadoPagoEnums.PENDIENTE) {

            pago.setEstado(EstadoPagoEnums.CANCELADO);

            pagoRepository.save(pago);

            return BigDecimal.ZERO;
        }

        //====================================
        //Pago ya cancelado
        //====================================

        if (pago.getEstado() == EstadoPagoEnums.CANCELADO) {
            return BigDecimal.ZERO;
        }

        //====================================
        //Exigir pago realizado
        //====================================

        if (pago.getEstado() != EstadoPagoEnums.PAGADO) {

            throw new BusinessException(
                "El estado del pago no permite "
                + "procesar automáticamente el reintegro"
            );
        }

        //====================================
        //Calcular según política
        //====================================

        BigDecimal montoReintegro = calcularMonto(
            pago,
            turno,
            causa,
            fechaEvento
        );

        //====================================
        //Ejecutar reintegro existente
        //====================================

        reintegroService.procesarReintegro(
            pago.getId(),
            montoReintegro,
            "Reintegro automático por "
                + causa.name()
                + " - Turno ID: "
                + turno.getId()
        );

        return montoReintegro;
    }

    //========================================
    //Calcular y validar pago
    //========================================

    private BigDecimal calcularMonto(
            PagoEntity pago,
            TurnoEntity turno,
            CausaReintegroEnums causa,
            LocalDateTime fechaEvento) {

        //====================================
        //Pago no realizado
        //====================================

        if (
            pago.getEstado() == EstadoPagoEnums.PENDIENTE ||
            pago.getEstado() == EstadoPagoEnums.CANCELADO
        ) {
            return BigDecimal.ZERO;
        }

        if (pago.getEstado() != EstadoPagoEnums.PAGADO) {

            throw new BusinessException(
                "El pago no tiene un estado válido"
            );
        }

        //====================================
        //Validar medio de cobro
        //====================================

        if (pago.getMetodoPago() != MetodoPagoEnums.BILLETERA) {

            throw new BusinessException(
                "Este pago requiere otro procedimiento "
                + "de devolución"
            );
        }

        if (
            pago.getOrigenCobro() !=
            OrigenCobroEnums.TRANSFERENCIA_ADMIN
        ) {

            throw new BusinessException(
                "No se puede reintegrar automáticamente "
                + "un cobro cuyo origen no fue "
                + "identificado como transferencia "
                + "a la administración"
            );
        }

        //====================================
        //Evitar devoluciones duplicadas
        //====================================

        if (reintegroService.tieneReintegro(pago.getId())) {

            throw new BusinessException(
                "Este pago ya tiene un reintegro registrado"
            );
        }

        //====================================
        //Consultar política de reintegro
        //====================================

        return PoliticaReintegro.calcularMonto(
            pago.getMonto(),
            causa,
            turno.getFechaHoraInicio(),
            fechaEvento
        );
    }

    //========================================
    //Validar datos
    //========================================

    private void validarDatos(
            TurnoEntity turno,
            CausaReintegroEnums causa,
            LocalDateTime fechaEvento) {

        if (
            turno == null ||
            turno.getId() == null ||
            turno.getFechaHoraInicio() == null
        ) {
            throw new BusinessException(
                "Los datos del turno son inválidos"
            );
        }

        if (causa == null) {
            throw new BusinessException(
                "La causa del reintegro es obligatoria"
            );
        }

        if (fechaEvento == null) {
            throw new BusinessException(
                "La fecha del evento es obligatoria"
            );
        }
    }
}
