package com.example.beautymanager.Modelo.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.beautymanager.Modelo.Enums.EstadoTurnoEnums;

import lombok.Data;

@Data 
public class ObtenerTurnoAfectadoCierreDTO {

    private Long idTurno;

    private LocalDateTime inicio;

    private LocalDateTime fin;

    private String nombreClienta;

    private EstadoTurnoEnums estadoTurno;

    private BigDecimal montoReintegro = BigDecimal.ZERO;

    private Boolean puedeResolverse = true;

    private String observacion;
}
