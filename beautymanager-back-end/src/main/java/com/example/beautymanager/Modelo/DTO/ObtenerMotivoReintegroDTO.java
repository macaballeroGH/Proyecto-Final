package com.example.beautymanager.Modelo.DTO;

import com.example.beautymanager.Modelo.Enums.CausaReintegroEnums;
import com.example.beautymanager.Modelo.Enums.EstadoMotivoReintegroEnums;

import lombok.Data;

@Data 
public class ObtenerMotivoReintegroDTO {

    private Long idMotivoReintegro;

    private String nombre;

    private String descripcion;

    private CausaReintegroEnums causaBase;

    private EstadoMotivoReintegroEnums estado;
}
