package com.example.beautymanager.Modelo.DTO;

import java.time.LocalDateTime;

import com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums;
import com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums;
import com.example.beautymanager.Modelo.Enums.TipoGraficoEstadisticaEnums;

import lombok.Data;

@Data 
public class ObtenerEstadisticaPersonalizadaDTO {

    private Long id;

    private String nombre;

    private String descripcion;

    private MetricaEstadisticaEnums metrica;

    private DimensionEstadisticaEnums dimension;

    private TipoGraficoEstadisticaEnums tipoGrafico;

    private Long idCategoriaServicio;

    private Long idServicio;

    private Long idEmpleado;

    private Boolean activo;

    private LocalDateTime fechaCreacion;
}
