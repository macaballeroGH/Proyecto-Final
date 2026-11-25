package com.example.beautymanager.Modelo.DTO;

import com.example.beautymanager.Modelo.Enums.EstadoEspecialidadEnums;

import lombok.Data;

@Data
public class ActualizarEspecialidadDTO {

    private String nombre;
    private String descripcion;
    private EstadoEspecialidadEnums estado;
}
