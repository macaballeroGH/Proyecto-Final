package com.example.beautymanager.Servicio.servicioImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.beautymanager.Modelo.DTO.ObtenerBilleteraDTO;
import com.example.beautymanager.Modelo.DTO.RecargarDesdeBancoDTO;
import com.example.beautymanager.Modelo.DTO.RecargarSaldoDTO;
import com.example.beautymanager.Modelo.Entidad.CuentaBancariaSimuladaEntity;
import com.example.beautymanager.Modelo.Entidad.RecargaBancariaSimuladaEntity;
import com.example.beautymanager.Repositorio.CuentaBancariaSimuladaRepository;
import com.example.beautymanager.Repositorio.RecargaBancariaSimuladaRepository;
import com.example.beautymanager.Servicio.BilleteraService;
import com.example.beautymanager.Servicio.CuentaBancariaSimuladaService;
import com.example.beautymanager.Servicio.RecargaBancariaSimuladaService;
import com.example.beautymanager.exception.BusinessException;

import jakarta.transaction.Transactional;

@Service 
public class RecargaBancariaSimuladaServiceImpl implements RecargaBancariaSimuladaService {

    private final CuentaBancariaSimuladaRepository cuentaRepository;
    private final RecargaBancariaSimuladaRepository recargaRepository;
    private final BilleteraService billeteraService;
    private final CuentaBancariaSimuladaService cuentaService;

    public RecargaBancariaSimuladaServiceImpl(
        CuentaBancariaSimuladaRepository cuentaRepository,
        RecargaBancariaSimuladaRepository recargaRepository,
        BilleteraService billeteraService, CuentaBancariaSimuladaService cuentaService
    ) {
        this.cuentaRepository = cuentaRepository;
        this.recargaRepository = recargaRepository;
        this.billeteraService = billeteraService;
        this.cuentaService = cuentaService;
    }

    //========================================
    //Recargar billetera desde banco simulado
    //========================================
    @Override
    @Transactional
    public ObtenerBilleteraDTO recargar(
        Long idUsuario,
        RecargarDesdeBancoDTO datos
    ) {

        if (idUsuario == null || datos == null) {
            throw new BusinessException(
                "Los datos de la recarga son obligatorios"
            );
        }

        BigDecimal monto = datos.getMonto();

        if (monto == null || monto.signum() <= 0) {
            throw new BusinessException(
                "El importe debe ser mayor a cero"
            );
        }

        try {
            monto = monto.setScale(
                2,
                RoundingMode.UNNECESSARY
            );
        } catch (ArithmeticException e) {
            throw new BusinessException(
                "El importe no puede tener más de dos decimales"
            );
        }

        String codigo = datos.getCodigoOperacion();

        if (codigo == null || codigo.isBlank()) {
            throw new BusinessException(
                "El código de operación es obligatorio"
            );
        }

        try {
            UUID.fromString(codigo);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(
                "El código de operación es inválido"
            );
        }

        //====================================
        //Garantizar existencia de la cuenta
        //====================================
        cuentaService.asegurarExistencia(idUsuario);

        //====================================
        //Bloquear cuenta bancaria
        //====================================

        CuentaBancariaSimuladaEntity cuenta =
            cuentaRepository.buscarPorUsuarioConBloqueo(idUsuario)
                .orElseThrow(() ->
                    new BusinessException(
                        "No tenés una cuenta bancaria simulada"
                    )
                );

        //====================================
        //Evitar operaciones duplicadas
        //====================================

        Optional<RecargaBancariaSimuladaEntity> existente =
            recargaRepository.findByCodigoOperacion(codigo);

        if (existente.isPresent()) {

            RecargaBancariaSimuladaEntity anterior =
                existente.get();

            if (
                !anterior.getCuentaBancaria()
                    .getUsuario()
                    .getId()
                    .equals(idUsuario)
                ||
                anterior.getMonto().compareTo(monto) != 0
            ) {
                throw new BusinessException(
                    "El código de operación ya fue utilizado"
                );
            }

            //La misma recarga ya se procesó.
            //No volver a descontar ni acreditar.
            return billeteraService.obtenerPorUsuario(idUsuario);
        }

        //====================================
        //Comprobar fondos disponibles
        //====================================

        if (cuenta.getSaldo().compareTo(monto) < 0) {
            throw new BusinessException(
                "Fondos insuficientes en la cuenta bancaria simulada"
            );
        }

        //====================================
        //Descontar de cuenta bancaria
        //====================================

        cuenta.setSaldo(
            cuenta.getSaldo().subtract(monto)
        );

        cuentaRepository.save(cuenta);

        //====================================
        //Acreditar en billetera BeautyManager
        //====================================

        RecargarSaldoDTO recarga = new RecargarSaldoDTO();

        recarga.setIdUsuario(idUsuario);
        recarga.setMonto(monto);

        ObtenerBilleteraDTO billeteraActualizada =
            billeteraService.recargarSaldo(recarga);

        //====================================
        //Registrar operación completada
        //====================================

        RecargaBancariaSimuladaEntity operacion =
            new RecargaBancariaSimuladaEntity();

        operacion.setCodigoOperacion(codigo);
        operacion.setCuentaBancaria(cuenta);
        operacion.setMonto(monto);
        operacion.setFechaCreacion(LocalDateTime.now());

        recargaRepository.save(operacion);

        return billeteraActualizada;
    }
}
