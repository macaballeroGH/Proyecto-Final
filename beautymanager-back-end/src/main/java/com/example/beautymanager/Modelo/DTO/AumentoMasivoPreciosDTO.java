package com.example.beautymanager.Modelo.DTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class AumentoMasivoPreciosDTO {

    private BigDecimal porcentaje;

    private List<Long> idsProductos;

    //Para verificar que los precios no hayan
    //cambiado entre la vista previa y la confirmación.
    private Map<Long, BigDecimal> preciosEsperados;
}
