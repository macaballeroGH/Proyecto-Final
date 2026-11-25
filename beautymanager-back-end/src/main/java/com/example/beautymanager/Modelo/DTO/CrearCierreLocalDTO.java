package com.example.beautymanager.Modelo.DTO;

import java.time.LocalDateTime;

import lombok.Data;

@Data 
public class CrearCierreLocalDTO {

    private LocalDateTime inicio;

    private LocalDateTime fin;

    private String motivo;

    //Debe ser true para cancelar automáticamente
    //turnos que ya existen en el período.
    private Boolean confirmarCancelaciones = false;
}
