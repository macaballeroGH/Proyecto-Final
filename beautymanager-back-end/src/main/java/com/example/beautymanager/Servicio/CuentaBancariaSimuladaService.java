package com.example.beautymanager.Servicio;

import com.example.beautymanager.Modelo.DTO.ObtenerCuentaBancariaSimuladaDTO;

public interface CuentaBancariaSimuladaService {

    //========================================
    //Obtener o crear cuenta del usuario
    //========================================
    ObtenerCuentaBancariaSimuladaDTO obtenerPorUsuario(
        Long idUsuario
    );

    //========================================
    //Garantizar existencia de la cuenta
    //========================================
    void asegurarExistencia(Long idUsuario);
}
