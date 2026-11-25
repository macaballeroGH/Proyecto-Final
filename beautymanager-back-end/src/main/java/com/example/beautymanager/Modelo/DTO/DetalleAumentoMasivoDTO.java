package com.example.beautymanager.Modelo.DTO;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DetalleAumentoMasivoDTO {

    private Long idProducto;

    private String nombre;

    private BigDecimal precioAnterior;

    private BigDecimal precioNuevo;
}
