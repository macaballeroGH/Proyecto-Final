package com.example.beautymanager.Modelo.DTO;

import java.math.BigDecimal;

import lombok.Data;

@Data 
public class DatoResultadoEstadisticaDTO {

    private String clave;

    private String etiqueta;

    private Long cantidad;

    private BigDecimal valor;

    //Identificador permanente del elemento
    //para el sistema global de colores.

    private String claveColor;

    private String colorHex;
}
