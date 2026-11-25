package com.example.beautymanager.Servicio;

import com.example.beautymanager.Modelo.DTO.ObtenerBilleteraDTO;
import com.example.beautymanager.Modelo.DTO.RecargarDesdeBancoDTO;

public interface RecargaBancariaSimuladaService {

    ObtenerBilleteraDTO recargar(
        Long idUsuario,
        RecargarDesdeBancoDTO datos
    );
}
