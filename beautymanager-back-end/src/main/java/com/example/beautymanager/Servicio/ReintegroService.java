package com.example.beautymanager.Servicio;

import java.math.BigDecimal;

import com.example.beautymanager.Modelo.DTO.ObtenerReintegroDTO;
import com.example.beautymanager.Modelo.Entidad.ReintegroEntity;

public interface ReintegroService {

    // Procesar la devolución de un pago.
    ObtenerReintegroDTO procesarReintegro(
        Long idPago,
        BigDecimal monto,
        String motivo
    );

    // Comprobar si el pago ya fue reintegrado.
    boolean tieneReintegro(Long idPago);

    // Consultar un reintegro por su pago original.
    ObtenerReintegroDTO obtenerPorPago(Long idPago);

    // Convertir entidad a DTO.
    ObtenerReintegroDTO toMap(ReintegroEntity reintegro);
}
