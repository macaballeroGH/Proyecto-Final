package com.example.beautymanager.Servicio.servicioImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.beautymanager.Modelo.DTO.ObtenerReintegroDTO;
import com.example.beautymanager.Modelo.Entidad.PagoEntity;
import com.example.beautymanager.Modelo.Entidad.ReintegroEntity;
import com.example.beautymanager.Modelo.Entidad.TurnoEntity;
import com.example.beautymanager.Modelo.Enums.EstadoPagoEnums;
import com.example.beautymanager.Modelo.Enums.EstadoTurnoEnums;
import com.example.beautymanager.Modelo.Enums.MetodoPagoEnums;
import com.example.beautymanager.Modelo.Enums.OrigenCobroEnums;
import com.example.beautymanager.Repositorio.PagoRepository;
import com.example.beautymanager.Repositorio.ReintegroRepository;
import com.example.beautymanager.Servicio.BilleteraService;
import com.example.beautymanager.Servicio.ReintegroService;
import com.example.beautymanager.exception.BusinessException;

@Service 
public class ReintegroServiceImpl implements ReintegroService {

    private final ReintegroRepository reintegroRepository;

    private final PagoRepository pagoRepository;

    private final BilleteraService billeteraService;

    private final Long idUsuarioAdministrador;

    public ReintegroServiceImpl(
            ReintegroRepository reintegroRepository,
            PagoRepository pagoRepository,
            BilleteraService billeteraService,
            @Value("${beautymanager.cobros.admin-usuario-id}")
            Long idUsuarioAdministrador) {

        this.reintegroRepository = reintegroRepository;
        this.pagoRepository = pagoRepository;
        this.billeteraService = billeteraService;
        this.idUsuarioAdministrador = idUsuarioAdministrador;
    }

    //========================================
    //Procesar reintegro
    //========================================
    @Override
    @Transactional
    public ObtenerReintegroDTO procesarReintegro(
            Long idPago,
            BigDecimal monto,
            String motivo) {

        //====================================
        //Validar datos
        //====================================

        if (idPago == null || idPago <= 0) {
            throw new BusinessException(
                "El identificador del pago es inválido"
            );
        }

        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(
                "El importe del reintegro debe ser mayor a cero"
            );
        }

        if (motivo == null || motivo.isBlank()) {
            throw new BusinessException(
                "El motivo del reintegro es obligatorio"
            );
        }

        motivo = motivo.trim();

        if (motivo.length() > 500) {
            throw new BusinessException(
                "El motivo no puede superar los 500 caracteres"
            );
        }

        //====================================
        //Bloquear pago
        //====================================

        PagoEntity pago = pagoRepository
            .buscarPorIdConBloqueo(idPago)
            .orElseThrow(() ->
                new BusinessException("Pago no encontrado")
            );

        //====================================
        //Validar estado del pago
        //====================================

        if (pago.getEstado() != EstadoPagoEnums.PAGADO) {
            throw new BusinessException(
                "Solo se pueden reintegrar pagos realizados"
            );
        }

        if (pago.getMetodoPago() != MetodoPagoEnums.BILLETERA) {
            throw new BusinessException(
                "El pago no fue realizado mediante billetera"
            );
        }

        //====================================
        //Validar turno
        //====================================

        TurnoEntity turno = pago.getTurno();

        if (turno == null ||
                turno.getCliente() == null ||
                turno.getCliente().getUsuario() == null) {

            throw new BusinessException(
                "El pago no corresponde a un turno válido"
            );
        }

        EstadoTurnoEnums estadoTurno = turno.getEstadoTurno();

        if (estadoTurno != EstadoTurnoEnums.CANCELADO &&
                estadoTurno != EstadoTurnoEnums.RECHAZADO &&
                estadoTurno != EstadoTurnoEnums.AUSENTE) {

            throw new BusinessException(
                "El estado del turno no permite reintegros"
            );
        }

        //====================================
        //Evitar reintegros duplicados
        //====================================

        if (reintegroRepository.existsByPago_Id(idPago)) {
            throw new BusinessException(
                "Este pago ya tiene un reintegro registrado"
            );
        }

        //====================================
        //Validar importe
        //====================================

        BigDecimal montoReintegro = monto.setScale(
            2,
            RoundingMode.HALF_UP
        );

        if (montoReintegro.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(
                "El importe calculado del reintegro es inválido"
            );
        }

        if (pago.getMonto() == null ||
                montoReintegro.compareTo(pago.getMonto()) > 0) {

            throw new BusinessException(
                "El reintegro no puede superar el importe pagado"
            );
        }

        //====================================
        //Validar origen del cobro
        //====================================

        if (pago.getOrigenCobro() !=
                OrigenCobroEnums.TRANSFERENCIA_ADMIN) {

            throw new BusinessException(
                "El origen del cobro requiere un procedimiento "
                + "de reintegro diferente o una verificación previa"
            );
        }

        //====================================
        //Identificar billetera de la clienta
        //====================================

        Long idUsuarioCliente =
            turno.getCliente().getUsuario().getId();

        //====================================
        //Registrar reintegro
        //====================================

        ReintegroEntity reintegro = new ReintegroEntity();

        reintegro.setPago(pago);
        reintegro.setMonto(montoReintegro);
        reintegro.setMotivo(motivo);

        reintegro = reintegroRepository.saveAndFlush(reintegro);

        //====================================
        //Devolver dinero
        //====================================

        billeteraService.transferirSaldo(
            idUsuarioAdministrador,
            idUsuarioCliente,
            montoReintegro,
            "Reintegro de turno ID: " + turno.getId()
                + " - Pago ID: " + pago.getId()
                + " - Motivo: " + motivo
        );

        //====================================
        //Devolver resultado
        //====================================

        return toMap(reintegro);
    }

    //========================================
    //Comprobar reintegro existente
    //========================================
    @Override
    public boolean tieneReintegro(Long idPago) {

        if (idPago == null || idPago <= 0) {
            throw new BusinessException(
                "El identificador del pago es inválido"
            );
        }

        return reintegroRepository.existsByPago_Id(idPago);
    }

    //========================================
    //Obtener reintegro por pago
    //========================================
    @Override
    @Transactional(readOnly = true)
    public ObtenerReintegroDTO obtenerPorPago(Long idPago) {

        if (idPago == null || idPago <= 0) {
            throw new BusinessException(
                "El identificador del pago es inválido"
            );
        }

        ReintegroEntity reintegro = reintegroRepository
            .findByPago_Id(idPago)
            .orElseThrow(() ->
                new BusinessException(
                    "No existe un reintegro para este pago"
                )
            );

        return toMap(reintegro);
    }

    //========================================
    //Convertir entidad a DTO
    //========================================
    @Override
    public ObtenerReintegroDTO toMap(ReintegroEntity reintegro) {

        ObtenerReintegroDTO dto = new ObtenerReintegroDTO();

        dto.setIdReintegro(reintegro.getId());
        dto.setMonto(reintegro.getMonto());
        dto.setMotivo(reintegro.getMotivo());
        dto.setFecha(reintegro.getFecha());

        PagoEntity pago = reintegro.getPago();

        if (pago != null) {

            dto.setIdPago(pago.getId());

            if (pago.getTurno() != null) {
                dto.setIdTurno(pago.getTurno().getId());
            }
        }

        return dto;
    }
}
