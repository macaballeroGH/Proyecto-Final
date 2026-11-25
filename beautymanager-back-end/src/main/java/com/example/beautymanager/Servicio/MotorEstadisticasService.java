package com.example.beautymanager.Servicio;

import java.time.LocalDate;

import com.example.beautymanager.Modelo.DTO.ResultadoEstadisticaPersonalizadaDTO;

public interface MotorEstadisticasService {

    ResultadoEstadisticaPersonalizadaDTO ejecutar(
        Long idEstadistica,
        LocalDate fechaInicio,
        LocalDate fechaFin
    );
}
