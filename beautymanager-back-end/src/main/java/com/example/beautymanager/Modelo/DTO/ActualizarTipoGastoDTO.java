package com.example.beautymanager.Modelo.DTO;

import com.example.beautymanager.Modelo.Enums.EstadoTipoGastoEnums;

import lombok.Data;

@Data
public class ActualizarTipoGastoDTO {

    private String nombreGasto;
    private String descripcion;
    private EstadoTipoGastoEnums estado;
}
