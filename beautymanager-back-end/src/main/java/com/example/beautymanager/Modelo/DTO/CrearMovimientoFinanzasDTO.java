package com.example.beautymanager.Modelo.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.beautymanager.Modelo.Enums.EstadoMovimientoEnums;
import com.example.beautymanager.Modelo.Enums.MetodoPagoEnums;
import com.example.beautymanager.Modelo.Enums.TipoGastoEnums;
import com.example.beautymanager.Modelo.Enums.TipoMovimientoEnums;

import lombok.Data;

@Data
public class CrearMovimientoFinanzasDTO {

    private LocalDateTime fechaGasto;
    private BigDecimal monto;
    private TipoMovimientoEnums tipoMovimiento;
    private String descripcion;
    private EstadoMovimientoEnums estado;
    private MetodoPagoEnums metodoPago;
    private Long idUsuario;

    //Tipo de gasto anterior
    private TipoGastoEnums nombreGasto;

    //Tipo de gasto dinámico
    private Long idTipoGasto;

    private Long idCompra;
}
