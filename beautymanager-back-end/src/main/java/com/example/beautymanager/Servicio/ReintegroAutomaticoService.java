package com.example.beautymanager.Servicio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.beautymanager.Modelo.Entidad.TurnoEntity;
import com.example.beautymanager.Modelo.Enums.CausaReintegroEnums;

public interface ReintegroAutomaticoService {

     //Consultar cuánto correspondería devolver,
    //sin modificar el pago ni la billetera.
    BigDecimal previsualizar(
        TurnoEntity turno,
        CausaReintegroEnums causa,
        LocalDateTime fechaEvento
    );

    //Procesar el pago del turno después de que
    //su estado haya cambiado a CANCELADO,
    //RECHAZADO o AUSENTE.
    BigDecimal procesar(
        TurnoEntity turno,
        CausaReintegroEnums causa,
        LocalDateTime fechaEvento
    );
}
