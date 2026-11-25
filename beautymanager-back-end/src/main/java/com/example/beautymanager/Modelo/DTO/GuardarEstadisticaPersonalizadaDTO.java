package com.example.beautymanager.Modelo.DTO;

import com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums;
import com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums;
import com.example.beautymanager.Modelo.Enums.TipoGraficoEstadisticaEnums;

import lombok.Data;

@Data 
public class GuardarEstadisticaPersonalizadaDTO {

    private String nombre;

    private String descripcion;

    private MetricaEstadisticaEnums metrica;

    private DimensionEstadisticaEnums dimension;

    private TipoGraficoEstadisticaEnums tipoGrafico;

    private Long idCategoriaServicio;

    private Long idServicio;

    private Long idEmpleado;
}
