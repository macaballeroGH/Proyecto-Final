package com.example.beautymanager.Modelo.DTO;

import java.time.LocalDateTime;

import com.example.beautymanager.Modelo.Enums.EstadoCierreLocalEnums;

import lombok.Data;

@Data 
public class ObtenerCierreLocalDTO {

    private Long idCierreLocal;

    private LocalDateTime inicio;

    private LocalDateTime fin;

    private String motivo;

    private EstadoCierreLocalEnums estado;

    private LocalDateTime fechaCreacion;
}
