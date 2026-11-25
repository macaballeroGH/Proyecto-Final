package com.example.beautymanager.Servicio;

import java.util.List;

import com.example.beautymanager.Modelo.DTO.ActualizarMotivoReintegroDTO;
import com.example.beautymanager.Modelo.DTO.CrearMotivoReintegroDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerMotivoReintegroDTO;
import com.example.beautymanager.Modelo.Entidad.MotivoReintegroEntity;

public interface MotivoReintegroService {

    ObtenerMotivoReintegroDTO crearMotivo(
        CrearMotivoReintegroDTO datos
    );

    ObtenerMotivoReintegroDTO actualizarMotivo(
        Long id,
        ActualizarMotivoReintegroDTO datos
    );

    ObtenerMotivoReintegroDTO obtenerPorId(Long id);

    List<ObtenerMotivoReintegroDTO> listarTodos();

    List<ObtenerMotivoReintegroDTO> listarActivos();

    ObtenerMotivoReintegroDTO toMap(
        MotivoReintegroEntity motivo
    );
}
