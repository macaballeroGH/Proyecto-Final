package com.example.beautymanager.Servicio;

import java.time.LocalDateTime;
import java.util.List;

import com.example.beautymanager.Modelo.DTO.CrearCierreLocalDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerCierreLocalDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerImpactoCierreDTO;

public interface CierreLocalService {

    ObtenerCierreLocalDTO crearCierre(
        CrearCierreLocalDTO datos
    );

    ObtenerCierreLocalDTO cancelarCierre(
        Long idCierreLocal
    );

    List<ObtenerCierreLocalDTO> listarTodos();

    List<ObtenerCierreLocalDTO> listarActivosEnRango(
        LocalDateTime inicio,
        LocalDateTime fin
    );

    boolean existeCierreEnRango(
        LocalDateTime inicio,
        LocalDateTime fin
    );

    void validarLocalAbierto(
        LocalDateTime inicio,
        LocalDateTime fin
    );


ObtenerImpactoCierreDTO previsualizarCierre(
    LocalDateTime inicio,
    LocalDateTime fin
);

}
