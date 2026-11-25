package com.example.beautymanager.Servicio;

import java.util.List;

import com.example.beautymanager.Modelo.DTO.ActualizarEspecialidadDTO;
import com.example.beautymanager.Modelo.DTO.CrearEspecialidadDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerEspecialidadDTO;

public interface EspecialidadService {

    ObtenerEspecialidadDTO crearEspecialidad(CrearEspecialidadDTO datos);

    ObtenerEspecialidadDTO actualizarEspecialidad(Long id, ActualizarEspecialidadDTO datos);

    ObtenerEspecialidadDTO buscarPorId(Long id);

    List<ObtenerEspecialidadDTO> listarTodas();

    List<ObtenerEspecialidadDTO> listarActivas();

    ObtenerEspecialidadDTO activarEspecialidad(Long id);

    ObtenerEspecialidadDTO desactivarEspecialidad(Long id);
}
