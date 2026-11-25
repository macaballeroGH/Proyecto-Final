package com.example.beautymanager.Servicio;

import java.util.List;
import java.util.Map;

import com.example.beautymanager.Modelo.DTO.GuardarEstadisticaPersonalizadaDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerEstadisticaPersonalizadaDTO;
import com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums;
import com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums;

public interface EstadisticaPersonalizadaService {

    ObtenerEstadisticaPersonalizadaDTO crear(
        GuardarEstadisticaPersonalizadaDTO datos
    );

    ObtenerEstadisticaPersonalizadaDTO actualizar(
        Long id,
        GuardarEstadisticaPersonalizadaDTO datos
    );

    List<ObtenerEstadisticaPersonalizadaDTO> listar();

    ObtenerEstadisticaPersonalizadaDTO cambiarEstado(
        Long id,
        boolean activo
    );

    Map<MetricaEstadisticaEnums, List<DimensionEstadisticaEnums>>
        obtenerCatalogo();

    int crearPredeterminadas();
}
