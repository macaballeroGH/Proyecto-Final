package com.example.beautymanager.Modelo.Enums;

public enum MetricaEstadisticaEnums {

    //========================================
    //Turnos
    //========================================

    TURNOS_REGISTRADOS,
    TURNOS_SOLICITADOS,
    TURNOS_PENDIENTES,
    TURNOS_CONFIRMADOS,
    TURNOS_EN_CURSO,
    TURNOS_FINALIZADOS,
    TURNOS_CANCELADOS,
    TURNOS_AUSENTES,
    TURNOS_RECHAZADOS,
    TURNOS_REPROGRAMADOS,

    //========================================
    //Servicios
    //========================================

    SERVICIOS_REGISTRADOS,
    SERVICIOS_SOLICITADOS,
    SERVICIOS_PENDIENTES,
    SERVICIOS_CONFIRMADOS,
    SERVICIOS_EN_CURSO,
    SERVICIOS_FINALIZADOS,
    SERVICIOS_CANCELADOS,
    SERVICIOS_AUSENTES,
    SERVICIOS_RECHAZADOS,
    SERVICIOS_REPROGRAMADOS,

    //========================================
    //Tienda
    //========================================

    COMPRAS_PAGADAS,
    UNIDADES_VENDIDAS,
    FACTURACION_TIENDA,
    TICKET_PROMEDIO_TIENDA,
    STOCK_ACTUAL,
    PRODUCTOS_SIN_STOCK,
    PRODUCTOS_SIN_VENTAS,

    //========================================
    //Finanzas
    //========================================

    INGRESOS_CONFIRMADOS,
    EGRESOS_CONFIRMADOS,
    RESULTADO_FINANCIERO,

    //========================================
    //Clientas
    //========================================

    CLIENTAS_UNICAS_ATENDIDAS,
    CLIENTAS_RECURRENTES,
    CLIENTAS_PRIMERA_VISITA,

    //========================================
    //Empleadas
    //========================================

    EMPLEADAS_CON_TURNOS_FINALIZADOS,
    MINUTOS_TURNOS_FINALIZADOS,
    MINUTOS_TURNOS_PROGRAMADOS,

    //========================================
    //Tratamientos
    //========================================

    TRATAMIENTOS_REGISTRADOS,
    MINUTOS_REALES_TRATAMIENTOS,

    //========================================
    //Reprogramaciones
    //========================================

    REPROGRAMACIONES_SOLICITADAS,
    REPROGRAMACIONES_ACEPTADAS,
    REPROGRAMACIONES_RECHAZADAS,

    //========================================
    //Recordatorios
    //========================================

    RECORDATORIOS_PROGRAMADOS,
    RECORDATORIOS_MARCADOS_ENVIADOS,
    RECORDATORIOS_PENDIENTES,
    INTENTOS_RECORDATORIOS,

    //========================================
    //Indicadores de calidad
    //========================================

    TASA_CANCELACION,
    TASA_AUSENCIAS,
    TASA_FINALIZACION,
    ANTICIPACION_PROMEDIO_HORAS;

    //========================================
    //Identificar métricas de servicios
    //========================================

    public boolean esServicio() {

        return name().startsWith("SERVICIOS_");
    }

    //========================================
    //Determinar fecha de referencia
    //========================================

    public boolean usaFechaCreacion() {

        return this == TURNOS_REGISTRADOS ||
               this == SERVICIOS_REGISTRADOS;
    }

    //========================================
    //Determinar estado del turno
    //========================================

    public EstadoTurnoEnums estadoRequerido() {

        return switch (this) {

            case TURNOS_PENDIENTES,
                 SERVICIOS_PENDIENTES ->
                EstadoTurnoEnums.PENDIENTE;

            case TURNOS_CONFIRMADOS,
                 SERVICIOS_CONFIRMADOS ->
                EstadoTurnoEnums.CONFIRMADO;

            case TURNOS_EN_CURSO,
                 SERVICIOS_EN_CURSO ->
                EstadoTurnoEnums.EN_CURSO;

            case TURNOS_FINALIZADOS,
                 SERVICIOS_FINALIZADOS ->
                EstadoTurnoEnums.FINALIZADO;

            case TURNOS_CANCELADOS,
                 SERVICIOS_CANCELADOS ->
                EstadoTurnoEnums.CANCELADO;

            case TURNOS_AUSENTES,
                 SERVICIOS_AUSENTES ->
                EstadoTurnoEnums.AUSENTE;

            case TURNOS_RECHAZADOS,
                 SERVICIOS_RECHAZADOS ->
                EstadoTurnoEnums.RECHAZADO;

            case TURNOS_REPROGRAMADOS,
                 SERVICIOS_REPROGRAMADOS ->
                EstadoTurnoEnums.REPROGRAMADO;

            default -> null;
        };
    }

    //========================================
    //Identificar métricas avanzadas
    //========================================

    public boolean esAvanzada() {

        return switch (this) {

            case COMPRAS_PAGADAS,
                 UNIDADES_VENDIDAS,
                 FACTURACION_TIENDA,
                 TICKET_PROMEDIO_TIENDA,
                 STOCK_ACTUAL,
                 PRODUCTOS_SIN_STOCK,
                 PRODUCTOS_SIN_VENTAS,

                 INGRESOS_CONFIRMADOS,
                 EGRESOS_CONFIRMADOS,
                 RESULTADO_FINANCIERO,

                 CLIENTAS_UNICAS_ATENDIDAS,
                 CLIENTAS_RECURRENTES,
                 CLIENTAS_PRIMERA_VISITA,

                 EMPLEADAS_CON_TURNOS_FINALIZADOS,
                 MINUTOS_TURNOS_FINALIZADOS,
                 MINUTOS_TURNOS_PROGRAMADOS,

                 TRATAMIENTOS_REGISTRADOS,
                 MINUTOS_REALES_TRATAMIENTOS,

                 REPROGRAMACIONES_SOLICITADAS,
                 REPROGRAMACIONES_ACEPTADAS,
                 REPROGRAMACIONES_RECHAZADAS,

                 RECORDATORIOS_PROGRAMADOS,
                 RECORDATORIOS_MARCADOS_ENVIADOS,
                 RECORDATORIOS_PENDIENTES,
                 INTENTOS_RECORDATORIOS,

                 TASA_CANCELACION,
                 TASA_AUSENCIAS,
                 TASA_FINALIZACION,
                 ANTICIPACION_PROMEDIO_HORAS -> true;

            default -> false;
        };
    }

}
