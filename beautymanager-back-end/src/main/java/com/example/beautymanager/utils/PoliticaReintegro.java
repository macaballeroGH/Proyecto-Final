package com.example.beautymanager.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import com.example.beautymanager.Modelo.Enums.CausaReintegroEnums;
import com.example.beautymanager.exception.BusinessException;

public class PoliticaReintegro {

    private static final BigDecimal REINTEGRO_TOTAL =
        BigDecimal.ONE;

    private static final BigDecimal REINTEGRO_MITAD =
        new BigDecimal("0.50");

    private static final BigDecimal REINTEGRO_AUSENCIA =
        new BigDecimal("0.10");

    private PoliticaReintegro() {
    }

    public static BigDecimal calcularMonto(
            BigDecimal montoPagado,
            CausaReintegroEnums causa,
            LocalDateTime inicioTurno,
            LocalDateTime fechaEvento) {

        if (montoPagado == null ||
                montoPagado.compareTo(BigDecimal.ZERO) <= 0) {

            throw new BusinessException(
                "El importe pagado debe ser mayor a cero"
            );
        }

        if (causa == null ||
                inicioTurno == null ||
                fechaEvento == null) {

            throw new BusinessException(
                "Los datos para calcular el reintegro son obligatorios"
            );
        }

        BigDecimal porcentaje = switch (causa) {

            case CANCELACION_CLIENTE -> {

                if (!fechaEvento.isBefore(inicioTurno)) {
                    throw new BusinessException(
                        "No se puede cancelar un turno que ya comenzó"
                    );
                }

                // Con 24 horas o más: devolución total.
                // Con menos de 24 horas: devolución del 50 %.

                boolean anticipacionSuficiente =
                    !fechaEvento.plusHours(24).isAfter(inicioTurno);

                yield anticipacionSuficiente
                    ? REINTEGRO_TOTAL
                    : REINTEGRO_MITAD;
            }

            case AUSENCIA_CLIENTE -> {

                if (fechaEvento.isBefore(inicioTurno)) {
                    throw new BusinessException(
                        "No se puede registrar una ausencia antes del turno"
                    );
                }

                // Se devuelve el 10 %.
                // El negocio conserva el 90 %.

                yield REINTEGRO_AUSENCIA;
            }

            case RECHAZO_EMPLEADA,
                 RECHAZO_ADMIN,
                 CANCELACION_ADMIN,
                 VACACIONES_EMPLEADA,
                 CIERRE_NEGOCIO -> REINTEGRO_TOTAL;
        };

        return montoPagado
            .multiply(porcentaje)
            .setScale(2, RoundingMode.HALF_UP);
    }
}
