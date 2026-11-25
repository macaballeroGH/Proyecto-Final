package com.example.beautymanager.Modelo.DTO;

import java.util.List;

import com.example.beautymanager.Modelo.Enums.EspecialidadEmpleadoEnums;
import com.example.beautymanager.Modelo.Enums.EstadoEmpleadoEnums;

import lombok.Data;

@Data
public class ActualizarEmpleadoDTO {

    //Temporal: compatibilidad
    private EspecialidadEmpleadoEnums especialidad;

    //Nuevas especialidades
    private List<Long> especialidadesIds;

    private EstadoEmpleadoEnums estadoEmpleado;
}
