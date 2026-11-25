package com.example.beautymanager.Modelo.DTO;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class RecargarDesdeBancoDTO {

    private BigDecimal monto;

    private String codigoOperacion;
}
