package com.example.beautymanager.Modelo.DTO;

import java.util.List;

import com.example.beautymanager.Modelo.Enums.EstadoCategoriaServicioEnums;

import lombok.Data;

@Data
public class ObtenerCategoriaServicioDTO {

    private Long idCategoria;
    private String nombreCategoria;
    private String descripcion;
    private EstadoCategoriaServicioEnums estado;
    private List<ObtenerEspecialidadDTO> especialidades;
}
