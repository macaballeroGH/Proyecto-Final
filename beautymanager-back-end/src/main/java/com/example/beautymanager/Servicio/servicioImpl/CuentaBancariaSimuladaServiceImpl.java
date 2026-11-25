package com.example.beautymanager.Servicio.servicioImpl;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.beautymanager.Modelo.DTO.ObtenerCuentaBancariaSimuladaDTO;
import com.example.beautymanager.Modelo.Entidad.CuentaBancariaSimuladaEntity;
import com.example.beautymanager.Modelo.Entidad.UsuarioEntity;
import com.example.beautymanager.Modelo.Enums.EstadoUsuarioEnums;
import com.example.beautymanager.Repositorio.CuentaBancariaSimuladaRepository;
import com.example.beautymanager.Servicio.CuentaBancariaSimuladaService;
import com.example.beautymanager.exception.BusinessException;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

@Service 
public class CuentaBancariaSimuladaServiceImpl implements CuentaBancariaSimuladaService {

    private static final BigDecimal SALDO_INICIAL =
        new BigDecimal("500000.00");

    private final CuentaBancariaSimuladaRepository cuentaRepository;

    private final EntityManager entityManager;

    public CuentaBancariaSimuladaServiceImpl(
        CuentaBancariaSimuladaRepository cuentaRepository,
        EntityManager entityManager
    ) {
        this.cuentaRepository = cuentaRepository;
        this.entityManager = entityManager;
    }

    //========================================
    //Obtener o crear cuenta bancaria
    //========================================
    private CuentaBancariaSimuladaEntity obtenerOCrear(
        Long idUsuario
    ) {

        if (idUsuario == null || idUsuario <= 0) {
            throw new BusinessException(
                "El identificador del usuario es inválido"
            );
        }

        //====================================
        //Bloquear usuario durante la creación
        //====================================

        UsuarioEntity usuario = entityManager.find(
            UsuarioEntity.class,
            idUsuario,
            LockModeType.PESSIMISTIC_WRITE
        );

        if (usuario == null) {
            throw new BusinessException(
                "Usuario no encontrado"
            );
        }

        if (
            usuario.getEstadoUsuario() != EstadoUsuarioEnums.ACTIVO
        ) {
            throw new BusinessException(
                "El usuario no está activo"
            );
        }

        //====================================
        //Reutilizar cuenta existente
        //====================================

        return cuentaRepository.findByUsuario(usuario)
            .orElseGet(() -> {

                //================================
                //Crear cuenta por primera vez
                //================================

                CuentaBancariaSimuladaEntity cuenta =
                    new CuentaBancariaSimuladaEntity();

                cuenta.setUsuario(usuario);

                cuenta.setSaldo(SALDO_INICIAL);

                return cuentaRepository.saveAndFlush(cuenta);
            });
    }

    //========================================
    //Consultar cuenta bancaria
    //========================================
    @Override
    @Transactional
    public ObtenerCuentaBancariaSimuladaDTO obtenerPorUsuario(
        Long idUsuario
    ) {

        CuentaBancariaSimuladaEntity cuenta =
            obtenerOCrear(idUsuario);

        ObtenerCuentaBancariaSimuladaDTO dto =
            new ObtenerCuentaBancariaSimuladaDTO();

        dto.setIdCuenta(cuenta.getId());
        dto.setSaldo(cuenta.getSaldo());
        dto.setFechaCreacion(cuenta.getFechaCreacion());

        return dto;
    }

    //========================================
    //Asegurar que la cuenta exista
    //========================================
    @Override
    @Transactional
    public void asegurarExistencia(Long idUsuario) {

        obtenerOCrear(idUsuario);
    }
}
