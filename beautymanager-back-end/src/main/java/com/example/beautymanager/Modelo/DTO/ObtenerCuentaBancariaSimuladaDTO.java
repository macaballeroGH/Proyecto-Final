package com.example.beautymanager.Modelo.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data 
public class ObtenerCuentaBancariaSimuladaDTO {

    private Long idCuenta;

    private BigDecimal saldo;

    private LocalDateTime fechaCreacion;
}
