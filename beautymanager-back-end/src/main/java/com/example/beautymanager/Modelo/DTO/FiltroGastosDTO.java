package com.example.beautymanager.Modelo.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.beautymanager.Modelo.Enums.TipoGastoEnums;

import lombok.Data;

@Data 
public class FiltroGastosDTO {
    
    private LocalDateTime fechaDesde;
    private LocalDateTime fechaHasta;

    //Filtro anterior
    private TipoGastoEnums nombreGasto;

    //Filtro dinámico
    private Long idTipoGasto;

    private BigDecimal montoMinimo;
    private BigDecimal montoMaximo;
    private String ordenarPor;
    private String sentido;
}
