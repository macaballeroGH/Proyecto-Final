package com.example.beautymanager.Modelo.DTO;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data 
public class ObtenerImpactoCierreDTO {

    private Integer cantidadTurnos = 0;

    private BigDecimal totalReintegrar = BigDecimal.ZERO;

    private Boolean puedeConfirmarse = true;

    private List<ObtenerTurnoAfectadoCierreDTO> turnos =
        new ArrayList<>();
}
