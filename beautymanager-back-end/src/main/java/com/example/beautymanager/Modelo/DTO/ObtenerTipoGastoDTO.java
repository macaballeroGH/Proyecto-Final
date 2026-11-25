package com.example.beautymanager.Modelo.DTO;

import com.example.beautymanager.Modelo.Enums.EstadoTipoGastoEnums;

import lombok.Data;

@Data
public class ObtenerTipoGastoDTO {

    private Long idTipoGasto;
    private String nombreGasto;
    private String descripcion;
    private EstadoTipoGastoEnums estado;
    private Integer cantidadMovimientos;
}
