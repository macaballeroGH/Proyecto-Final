package com.example.beautymanager.Modelo.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums;
import com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums;
import com.example.beautymanager.Modelo.Enums.TipoGraficoEstadisticaEnums;

import lombok.Data;

@Data 
public class ResultadoEstadisticaPersonalizadaDTO {

    private Long idEstadistica;

    private String nombre;

    private MetricaEstadisticaEnums metrica;

    private DimensionEstadisticaEnums dimension;

    private TipoGraficoEstadisticaEnums tipoGrafico;

    private BigDecimal totalValor;

    private String unidad;

    private LocalDate fechaInicio;

    private LocalDate fechaFin;

    private Long total = 0L;

    private List<DatoResultadoEstadisticaDTO> datos =
        new ArrayList<>();
}
