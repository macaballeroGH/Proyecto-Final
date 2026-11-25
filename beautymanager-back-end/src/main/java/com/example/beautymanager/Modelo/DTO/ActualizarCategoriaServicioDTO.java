package com.example.beautymanager.Modelo.DTO;

import java.util.List;

import com.example.beautymanager.Modelo.Enums.EstadoCategoriaServicioEnums;

import lombok.Data;

@Data
public class ActualizarCategoriaServicioDTO {

    private String nombreCategoria;
    private String descripcion;
    private EstadoCategoriaServicioEnums estado;
    private List<Long> especialidadesIds;
}
