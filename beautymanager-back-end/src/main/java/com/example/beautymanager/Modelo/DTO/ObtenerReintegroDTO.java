package com.example.beautymanager.Modelo.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data 
public class ObtenerReintegroDTO {

    private Long idReintegro;

    private Long idPago;

    private Long idTurno;

    private BigDecimal monto;

    private String motivo;

    private LocalDateTime fecha;
}
