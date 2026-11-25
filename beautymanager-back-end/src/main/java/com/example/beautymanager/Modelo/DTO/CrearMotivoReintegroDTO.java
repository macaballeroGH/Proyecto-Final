package com.example.beautymanager.Modelo.DTO;

import com.example.beautymanager.Modelo.Enums.CausaReintegroEnums;

import lombok.Data;

@Data
public class CrearMotivoReintegroDTO {

    private String nombre;

    private String descripcion;

    private CausaReintegroEnums causaBase;
}
