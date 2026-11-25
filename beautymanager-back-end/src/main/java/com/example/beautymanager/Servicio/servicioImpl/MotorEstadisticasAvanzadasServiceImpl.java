package com.example.beautymanager.Servicio.servicioImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.example.beautymanager.Modelo.DTO.DatoResultadoEstadisticaDTO;
import com.example.beautymanager.Modelo.DTO.ResultadoEstadisticaPersonalizadaDTO;
import com.example.beautymanager.Modelo.Entidad.CompraEntity;
import com.example.beautymanager.Modelo.Entidad.DetalleCompraEntity;
import com.example.beautymanager.Modelo.Entidad.EstadisticaPersonalizadaEntity;
import com.example.beautymanager.Modelo.Entidad.HistorialTratamientoEntity;
import com.example.beautymanager.Modelo.Entidad.MovimientoFinanzasEntity;
import com.example.beautymanager.Modelo.Entidad.ProductoEntity;
import com.example.beautymanager.Modelo.Entidad.ReprogramacionTurnoEntity;
import com.example.beautymanager.Modelo.Entidad.TurnoEntity;
import com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums;
import com.example.beautymanager.Modelo.Enums.EstadoCompraEnums;
import com.example.beautymanager.Modelo.Enums.EstadoMovimientoEnums;
import com.example.beautymanager.Modelo.Enums.EstadoReprogramacionEnums;
import com.example.beautymanager.Modelo.Enums.EstadoTurnoEnums;
import com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums;
import com.example.beautymanager.Modelo.Enums.TipoMovimientoEnums;
import com.example.beautymanager.Servicio.ColorEstadisticaService;

import jakarta.persistence.EntityManager;

@Service
public class MotorEstadisticasAvanzadasServiceImpl {

    private static final BigDecimal CERO = BigDecimal.ZERO;
    private static final BigDecimal UNO = BigDecimal.ONE;

    private static final Locale IDIOMA =
        Locale.forLanguageTag("es-AR");

    private final EntityManager entityManager;
    private final ColorEstadisticaService colorService;

    public MotorEstadisticasAvanzadasServiceImpl(
        EntityManager entityManager,
        ColorEstadisticaService colorService
    ) {
        this.entityManager = entityManager;
        this.colorService = colorService;
    }

    //========================================
    //Datos de agrupación
    //========================================

    private static class Contexto {

        LocalDateTime fecha;

        Long idEmpleado;
        String nombreEmpleado;

        Long idCliente;
        String nombreCliente;

        Long idProducto;
        String nombreProducto;

        Long idTipoGasto;
        String nombreTipoGasto;

        String estadoTurno;
        String estadoCompra;
        String estadoProducto;
        String metodoPago;
        String estadoReprogramacion;
        String medioRecordatorio;
    }

    private record Grupo(
        String clave,
        String etiqueta,
        String claveColor
    ) {}

    private static class Acumulador {

        Grupo grupo;
        BigDecimal suma = CERO;
        BigDecimal divisor = CERO;

        Acumulador(Grupo grupo) {
            this.grupo = grupo;
        }

        void agregar(BigDecimal valor, BigDecimal cantidad) {
            suma = suma.add(valor);
            divisor = divisor.add(cantidad);
        }
    }

    
private static class EstadoCalculo {

    Map<String, Acumulador> acumulados =
        new LinkedHashMap<>();

    BigDecimal sumaTotal = CERO;
    BigDecimal divisorTotal = CERO;
}

private final ThreadLocal<EstadoCalculo> estadoCalculo =
    new ThreadLocal<>();


    //========================================
    //Ejecutar
    //========================================

    public ResultadoEstadisticaPersonalizadaDTO calcular(
        EstadisticaPersonalizadaEntity configuracion,
        LocalDate inicio,
        LocalDate fin
    ) {

        estadoCalculo.set(new EstadoCalculo());

        MetricaEstadisticaEnums metrica =
            configuracion.getMetrica();
        try {
        switch (metrica) {

            case COMPRAS_PAGADAS,
                 TICKET_PROMEDIO_TIENDA ->
                procesarCompras(configuracion, inicio, fin);

            case UNIDADES_VENDIDAS,
                 FACTURACION_TIENDA ->
                procesarDetalles(configuracion, inicio, fin);

            case STOCK_ACTUAL,
                 PRODUCTOS_SIN_STOCK,
                 PRODUCTOS_SIN_VENTAS ->
                procesarInventario(configuracion, inicio, fin);

            case INGRESOS_CONFIRMADOS,
                 EGRESOS_CONFIRMADOS,
                 RESULTADO_FINANCIERO ->
                procesarFinanzas(configuracion, inicio, fin);

            case CLIENTAS_UNICAS_ATENDIDAS,
                 CLIENTAS_RECURRENTES,
                 CLIENTAS_PRIMERA_VISITA,
                 EMPLEADAS_CON_TURNOS_FINALIZADOS,
                 MINUTOS_TURNOS_FINALIZADOS,
                 MINUTOS_TURNOS_PROGRAMADOS,
                 TASA_CANCELACION,
                 TASA_AUSENCIAS,
                 TASA_FINALIZACION,
                 ANTICIPACION_PROMEDIO_HORAS ->
                procesarTurnos(configuracion, inicio, fin);

            case TRATAMIENTOS_REGISTRADOS,
                 MINUTOS_REALES_TRATAMIENTOS ->
                procesarTratamientos(configuracion, inicio, fin);

            case REPROGRAMACIONES_SOLICITADAS,
                 REPROGRAMACIONES_ACEPTADAS,
                 REPROGRAMACIONES_RECHAZADAS ->
                procesarReprogramaciones(configuracion, inicio, fin);

            case RECORDATORIOS_PROGRAMADOS,
                 RECORDATORIOS_MARCADOS_ENVIADOS,
                 RECORDATORIOS_PENDIENTES,
                 INTENTOS_RECORDATORIOS ->
                procesarRecordatorios(configuracion, inicio, fin);

            default ->
                throw new IllegalArgumentException(
                    "Métrica avanzada no implementada: " + metrica
                );
        }

        return construirResultado(configuracion, inicio, fin);

    } finally {
        estadoCalculo.remove();
    }
    }

    //========================================
    //Compras
    //========================================

    private void procesarCompras(
        EstadisticaPersonalizadaEntity cfg,
        LocalDate inicio,
        LocalDate fin
    ) {

        List<CompraEntity> compras = entityManager
            .createQuery("""
                SELECT c
                FROM CompraEntity c
                WHERE c.estadoCompra = :estado
                  AND c.fecha >= :inicio
                  AND c.fecha < :fin
                """, CompraEntity.class)
            .setParameter("estado", EstadoCompraEnums.PAGADA)
            .setParameter("inicio", inicio.atStartOfDay())
            .setParameter("fin", fin.plusDays(1).atStartOfDay())
            .getResultList();

        for (CompraEntity compra : compras) {

            Contexto c = new Contexto();
            c.fecha = compra.getFecha();
            c.estadoCompra = compra.getEstadoCompra().name();

            if (compra.getCliente() != null) {

                c.idCliente = compra.getCliente().getId();

                c.nombreCliente = nombreCompleto(
                    compra.getCliente().getUsuario().getNombre(),
                    compra.getCliente().getUsuario().getApellido()
                );
            }

            if (
                cfg.getMetrica() ==
                MetricaEstadisticaEnums.COMPRAS_PAGADAS
            ) {
                registrar(cfg, c, UNO, CERO);
            } else if (compra.getTotal() != null) {
                registrar(cfg, c, compra.getTotal(), UNO);
            }
        }
    }

    //========================================
    //Productos vendidos
    //========================================

    private void procesarDetalles(
        EstadisticaPersonalizadaEntity cfg,
        LocalDate inicio,
        LocalDate fin
    ) {

        List<DetalleCompraEntity> detalles = entityManager
            .createQuery("""
                SELECT d
                FROM DetalleCompraEntity d
                JOIN FETCH d.compra c
                JOIN FETCH d.producto p
                WHERE c.estadoCompra = :estado
                  AND c.fecha >= :inicio
                  AND c.fecha < :fin
                """, DetalleCompraEntity.class)
            .setParameter("estado", EstadoCompraEnums.PAGADA)
            .setParameter("inicio", inicio.atStartOfDay())
            .setParameter("fin", fin.plusDays(1).atStartOfDay())
            .getResultList();

        for (DetalleCompraEntity detalle : detalles) {

           Number cantidadDetalle = detalle.getCantidad();

if (cantidadDetalle == null) {
    continue;
}

            Contexto c = new Contexto();

            c.fecha = detalle.getCompra().getFecha();
            c.estadoCompra = EstadoCompraEnums.PAGADA.name();

            c.idProducto = detalle.getProducto().getId();
            c.nombreProducto = detalle.getProducto().getNombre();

            if (detalle.getCompra().getCliente() != null) {

                c.idCliente =
                    detalle.getCompra().getCliente().getId();

                c.nombreCliente = nombreCompleto(
                    detalle.getCompra().getCliente()
                        .getUsuario().getNombre(),
                    detalle.getCompra().getCliente()
                        .getUsuario().getApellido()
                );
            }

            
BigDecimal unidades = new BigDecimal(
    cantidadDetalle.toString()
);


            if (
                cfg.getMetrica() ==
                MetricaEstadisticaEnums.UNIDADES_VENDIDAS
            ) {

                registrar(cfg, c, unidades, CERO);

            } else if (detalle.getPrecioUnitario() != null) {

                BigDecimal importe = detalle
                    .getPrecioUnitario()
                    .multiply(unidades);

                registrar(cfg, c, importe, CERO);
            }
        }
    }

    //========================================
    //Inventario actual
    //========================================

    private void procesarInventario(
        EstadisticaPersonalizadaEntity cfg,
        LocalDate inicio,
        LocalDate fin
    ) {

        List<ProductoEntity> productos = entityManager
            .createQuery(
                "SELECT p FROM ProductoEntity p",
                ProductoEntity.class
            )
            .getResultList();

        Set<Long> vendidos = new HashSet<>();

        if (
            cfg.getMetrica() ==
            MetricaEstadisticaEnums.PRODUCTOS_SIN_VENTAS
        ) {

            vendidos.addAll(
                entityManager.createQuery("""
                    SELECT DISTINCT d.producto.id
                    FROM DetalleCompraEntity d
                    JOIN d.compra c
                    WHERE c.estadoCompra = :estado
                      AND c.fecha >= :inicio
                      AND c.fecha < :fin
                    """, Long.class)
                    .setParameter(
                        "estado",
                        EstadoCompraEnums.PAGADA
                    )
                    .setParameter(
                        "inicio",
                        inicio.atStartOfDay()
                    )
                    .setParameter(
                        "fin",
                        fin.plusDays(1).atStartOfDay()
                    )
                    .getResultList()
            );
        }

        for (ProductoEntity producto : productos) {

            Contexto c = new Contexto();

            c.fecha = fin.atStartOfDay();

            c.idProducto = producto.getId();
            c.nombreProducto = producto.getNombre();

            c.estadoProducto =
                producto.getEstadoProducto().name();

            Number stockActual = producto.getStock();

            long stock = stockActual == null
                ? 0L
                : producto.getStock().longValue();

            switch (cfg.getMetrica()) {

                case STOCK_ACTUAL ->
                    registrar(
                        cfg,
                        c,
                        BigDecimal.valueOf(stock),
                        CERO
                    );

                case PRODUCTOS_SIN_STOCK -> {

                    if (stock == 0L) {
                        registrar(cfg, c, UNO, CERO);
                    }
                }

                case PRODUCTOS_SIN_VENTAS -> {

                    if (!vendidos.contains(producto.getId())) {
                        registrar(cfg, c, UNO, CERO);
                    }
                }

                default -> {
                }
            }
        }
    }

    //========================================
    //Finanzas
    //========================================

    private void procesarFinanzas(
        EstadisticaPersonalizadaEntity cfg,
        LocalDate inicio,
        LocalDate fin
    ) {

        List<MovimientoFinanzasEntity> movimientos =
            entityManager.createQuery("""
                SELECT m
                FROM MovimientoFinanzasEntity m
                WHERE m.estado = :estado
                  AND m.fechaGasto >= :inicio
                  AND m.fechaGasto < :fin
                """, MovimientoFinanzasEntity.class)
                .setParameter(
                    "estado",
                    EstadoMovimientoEnums.CONFIRMADO
                )
                .setParameter(
                    "inicio",
                    inicio.atStartOfDay()
                )
                .setParameter(
                    "fin",
                    fin.plusDays(1).atStartOfDay()
                )
                .getResultList();

        for (MovimientoFinanzasEntity movimiento : movimientos) {

            if (
                movimiento.getMonto() == null ||
                movimiento.getTipoMovimiento() == null
            ) {
                continue;
            }

            boolean ingreso =
                movimiento.getTipoMovimiento() ==
                TipoMovimientoEnums.INGRESO;

            boolean egreso =
                movimiento.getTipoMovimiento() ==
                TipoMovimientoEnums.EGRESO;

            if (
                cfg.getMetrica() ==
                MetricaEstadisticaEnums.INGRESOS_CONFIRMADOS &&
                !ingreso
            ) {
                continue;
            }

            if (
                cfg.getMetrica() ==
                MetricaEstadisticaEnums.EGRESOS_CONFIRMADOS &&
                !egreso
            ) {
                continue;
            }

            Contexto c = new Contexto();
            c.fecha = movimiento.getFechaGasto();

            if (movimiento.getMetodoPago() != null) {
                c.metodoPago =
                    movimiento.getMetodoPago().name();
            }

            if (movimiento.getTipoGasto() != null) {

                c.idTipoGasto =
                    movimiento.getTipoGasto().getId();

                c.nombreTipoGasto =
                    movimiento.getTipoGasto().getNombreGasto();
            }

            BigDecimal monto = movimiento.getMonto();

            if (
                cfg.getMetrica() ==
                MetricaEstadisticaEnums.RESULTADO_FINANCIERO &&
                egreso
            ) {
                monto = monto.negate();
            }

            registrar(cfg, c, monto, CERO);
        }
    }

    //========================================
    //Clientas, empleadas y calidad
    //========================================

    private void procesarTurnos(
        EstadisticaPersonalizadaEntity cfg,
        LocalDate inicio,
        LocalDate fin
    ) {

        MetricaEstadisticaEnums metrica =
            cfg.getMetrica();

        //Primera visita: revisar todo el historial
        //para no confundir primera visita del mes
        //con primera visita de la clienta.

        LocalDate fechaConsultaInicio =
            metrica == MetricaEstadisticaEnums.CLIENTAS_PRIMERA_VISITA
                ? LocalDate.of(1900, 1, 1)
                : inicio;

        List<TurnoEntity> turnos = entityManager
            .createQuery("""
                SELECT t
                FROM TurnoEntity t
                WHERE t.fechaHoraInicio >= :inicio
                  AND t.fechaHoraInicio < :fin
                ORDER BY t.fechaHoraInicio ASC
                """, TurnoEntity.class)
            .setParameter(
                "inicio",
                fechaConsultaInicio.atStartOfDay()
            )
            .setParameter(
                "fin",
                fin.plusDays(1).atStartOfDay()
            )
            .getResultList();

        Map<Long, Integer> visitasPorClienta = new HashMap<>();
        Map<Long, TurnoEntity> ultimaVisita = new HashMap<>();
        Set<Long> clientasVistas = new HashSet<>();
        Set<Long> empleadasVistas = new HashSet<>();

        if (
            metrica == MetricaEstadisticaEnums.CLIENTAS_RECURRENTES
        ) {

            for (TurnoEntity turno : turnos) {

                if (
                    turno.getEstadoTurno() == EstadoTurnoEnums.FINALIZADO &&
                    turno.getCliente() != null
                ) {

                    Long id = turno.getCliente().getId();

                    visitasPorClienta.merge(id, 1, Integer::sum);
                    ultimaVisita.put(id, turno);
                }
            }

            for (Map.Entry<Long, Integer> entrada :
                    visitasPorClienta.entrySet()) {

                if (entrada.getValue() >= 2) {

                    TurnoEntity turno =
                        ultimaVisita.get(entrada.getKey());

                    registrar(
                        cfg,
                        contextoTurno(
                            turno,
                            turno.getFechaHoraInicio()
                        ),
                        UNO,
                        CERO
                    );
                }
            }

            return;
        }

        for (TurnoEntity turno : turnos) {

            if (turno.getFechaHoraInicio() == null) {
                continue;
            }

            Contexto c = contextoTurno(
                turno,
                turno.getFechaHoraInicio()
            );

            boolean finalizado =
                turno.getEstadoTurno() ==
                EstadoTurnoEnums.FINALIZADO;

            switch (metrica) {

                case CLIENTAS_UNICAS_ATENDIDAS -> {

                    if (finalizado && c.idCliente != null) {

                        if (clientasVistas.add(c.idCliente)) {
                            registrar(cfg, c, UNO, CERO);
                        }
                    }
                }

                case CLIENTAS_PRIMERA_VISITA -> {

                    if (
                        finalizado &&
                        c.idCliente != null &&
                        clientasVistas.add(c.idCliente) &&
                        !c.fecha.toLocalDate().isBefore(inicio)
                    ) {
                        registrar(cfg, c, UNO, CERO);
                    }
                }

                case EMPLEADAS_CON_TURNOS_FINALIZADOS -> {

                    if (finalizado && c.idEmpleado != null) {

                        if (empleadasVistas.add(c.idEmpleado)) {
                            registrar(cfg, c, UNO, CERO);
                        }
                    }
                }

                case MINUTOS_TURNOS_FINALIZADOS,
                     MINUTOS_TURNOS_PROGRAMADOS -> {

                    if (
                        metrica ==
                            MetricaEstadisticaEnums.MINUTOS_TURNOS_FINALIZADOS
                        && !finalizado
                    ) {
                        continue;
                    }

                    if (
                        metrica ==
                            MetricaEstadisticaEnums.MINUTOS_TURNOS_PROGRAMADOS
                        && (
                            turno.getEstadoTurno() ==
                                EstadoTurnoEnums.CANCELADO ||
                            turno.getEstadoTurno() ==
                                EstadoTurnoEnums.RECHAZADO ||
                            turno.getEstadoTurno() ==
                                EstadoTurnoEnums.AUSENTE
                        )
                    ) {
                        continue;
                    }

                    if (turno.getFechaHoraFin() != null) {

                        long minutos = Duration.between(
                            turno.getFechaHoraInicio(),
                            turno.getFechaHoraFin()
                        ).toMinutes();

                        if (minutos > 0) {
                            registrar(
                                cfg,
                                c,
                                BigDecimal.valueOf(minutos),
                                CERO
                            );
                        }
                    }
                }

                case TASA_CANCELACION,
                     TASA_AUSENCIAS,
                     TASA_FINALIZACION -> {

                    EstadoTurnoEnums objetivo = switch (metrica) {

                        case TASA_CANCELACION ->
                            EstadoTurnoEnums.CANCELADO;

                        case TASA_AUSENCIAS ->
                            EstadoTurnoEnums.AUSENTE;

                        default ->
                            EstadoTurnoEnums.FINALIZADO;
                    };

                    registrar(
                        cfg,
                        c,
                        turno.getEstadoTurno() == objetivo
                            ? UNO
                            : CERO,
                        UNO
                    );
                }

                case ANTICIPACION_PROMEDIO_HORAS -> {

                    if (turno.getFechaCreacion() != null) {

                        long minutos = Duration.between(
                            turno.getFechaCreacion(),
                            turno.getFechaHoraInicio()
                        ).toMinutes();

                        if (minutos >= 0) {
                            registrar(
                                cfg,
                                c,
                                BigDecimal.valueOf(minutos)
                                    .divide(
                                        BigDecimal.valueOf(60),
                                        6,
                                        RoundingMode.HALF_UP
                                    ),
                                UNO
                            );
                        }
                    }
                }

                default -> {
                }
            }
        }
    }

    //========================================
    //Tratamientos
    //========================================

    private void procesarTratamientos(
        EstadisticaPersonalizadaEntity cfg,
        LocalDate inicio,
        LocalDate fin
    ) {

        List<HistorialTratamientoEntity> tratamientos =
            entityManager.createQuery("""
                SELECT h
                FROM HistorialTratamientoEntity h
                WHERE h.fecha >= :inicio
                  AND h.fecha < :fin
                """, HistorialTratamientoEntity.class)
                .setParameter("inicio", inicio.atStartOfDay())
                .setParameter("fin", fin.plusDays(1).atStartOfDay())
                .getResultList();

        for (HistorialTratamientoEntity tratamiento : tratamientos) {

            Contexto c = contextoTurno(
                tratamiento.getTurno(),
                tratamiento.getFecha()
            );

            if (
                cfg.getMetrica() ==
                MetricaEstadisticaEnums.TRATAMIENTOS_REGISTRADOS
            ) {
                registrar(cfg, c, UNO, CERO);

            } else if (tratamiento.getDuracionReal() != null) {

                registrar(
                    cfg,
                    c,
                    new BigDecimal(
                        tratamiento.getDuracionReal().toString()
                    ),
                    CERO
                );
            }
        }
    }

    //========================================
    //Reprogramaciones
    //========================================

    private void procesarReprogramaciones(
        EstadisticaPersonalizadaEntity cfg,
        LocalDate inicio,
        LocalDate fin
    ) {

        List<ReprogramacionTurnoEntity> registros =
            entityManager.createQuery("""
                SELECT r
                FROM ReprogramacionTurnoEntity r
                WHERE r.fechaCambio >= :inicio
                  AND r.fechaCambio < :fin
                """, ReprogramacionTurnoEntity.class)
                .setParameter("inicio", inicio.atStartOfDay())
                .setParameter("fin", fin.plusDays(1).atStartOfDay())
                .getResultList();

        for (ReprogramacionTurnoEntity registro : registros) {

            EstadoReprogramacionEnums estado =
                registro.getEstadoPropuesta();

            if (
                cfg.getMetrica() ==
                    MetricaEstadisticaEnums.REPROGRAMACIONES_ACEPTADAS &&
                estado != EstadoReprogramacionEnums.ACEPTADA
            ) {
                continue;
            }

            if (
                cfg.getMetrica() ==
                    MetricaEstadisticaEnums.REPROGRAMACIONES_RECHAZADAS &&
                estado != EstadoReprogramacionEnums.RECHAZADA
            ) {
                continue;
            }

            Contexto c = contextoTurno(
                registro.getTurno(),
                registro.getFechaCambio()
            );

            c.estadoReprogramacion = estado.name();

            registrar(cfg, c, UNO, CERO);
        }
    }

    //========================================
    //Recordatorios
    //========================================

    private void procesarRecordatorios(
        EstadisticaPersonalizadaEntity cfg,
        LocalDate inicio,
        LocalDate fin
    ) {

        List<Object[]> registros = entityManager
            .createQuery("""
                SELECT r.fechaEnvio, r.enviado,
                       r.intentos, r.tipo, r.turno
                FROM RecordatorioEntity r
                WHERE r.fechaEnvio >= :inicio
                  AND r.fechaEnvio < :fin
                """, Object[].class)
            .setParameter("inicio", inicio.atStartOfDay())
            .setParameter("fin", fin.plusDays(1).atStartOfDay())
            .getResultList();

        for (Object[] fila : registros) {

            LocalDateTime fecha = (LocalDateTime) fila[0];

            boolean enviado =
                Boolean.TRUE.equals(fila[1]);

            int intentos = fila[2] == null
                ? 0
                : ((Number) fila[2]).intValue();

            TurnoEntity turno = (TurnoEntity) fila[4];

            Contexto c = contextoTurno(turno, fecha);

            c.medioRecordatorio =
                fila[3] == null ? null : fila[3].toString();

            switch (cfg.getMetrica()) {

                case RECORDATORIOS_PROGRAMADOS ->
                    registrar(cfg, c, UNO, CERO);

                case RECORDATORIOS_MARCADOS_ENVIADOS -> {

                    if (enviado) {
                        registrar(cfg, c, UNO, CERO);
                    }
                }

                case RECORDATORIOS_PENDIENTES -> {

                    if (!enviado) {
                        registrar(cfg, c, UNO, CERO);
                    }
                }

                case INTENTOS_RECORDATORIOS ->
                    registrar(
                        cfg,
                        c,
                        BigDecimal.valueOf(intentos),
                        CERO
                    );

                default -> {
                }
            }
        }
    }

    //========================================
    //Contexto común de turnos
    //========================================

    private Contexto contextoTurno(
        TurnoEntity turno,
        LocalDateTime fecha
    ) {

        Contexto c = new Contexto();
        c.fecha = fecha;

        if (turno == null) {
            return c;
        }

        if (turno.getEstadoTurno() != null) {
            c.estadoTurno = turno.getEstadoTurno().name();
        }

        if (turno.getEmpleado() != null) {

            c.idEmpleado = turno.getEmpleado().getId();

            if (turno.getEmpleado().getUsuario() != null) {

                c.nombreEmpleado = nombreCompleto(
                    turno.getEmpleado().getUsuario().getNombre(),
                    turno.getEmpleado().getUsuario().getApellido()
                );
            }
        }

        if (turno.getCliente() != null) {

            c.idCliente = turno.getCliente().getId();

            if (turno.getCliente().getUsuario() != null) {

                c.nombreCliente = nombreCompleto(
                    turno.getCliente().getUsuario().getNombre(),
                    turno.getCliente().getUsuario().getApellido()
                );
            }
        }

        return c;
    }

    private String nombreCompleto(
        String nombre,
        String apellido
    ) {

        return (
            (nombre == null ? "" : nombre) + " " +
            (apellido == null ? "" : apellido)
        ).trim();
    }

    //========================================
    //Agrupación y acumulación
    //========================================

    private void registrar(
        EstadisticaPersonalizadaEntity cfg,
        Contexto contexto,
        BigDecimal valor,
        BigDecimal divisor
    ) {

        if (cfg.getIdEmpleado() != null) {

            if (!cfg.getIdEmpleado().equals(contexto.idEmpleado)) {
                return;
            }
        }

        Grupo grupo = obtenerGrupo(
            cfg.getDimension(),
            cfg.getMetrica(),
            contexto
        );

       
EstadoCalculo actual = estadoCalculo.get();

Acumulador acumulador =
    actual.acumulados.computeIfAbsent(
        grupo.clave(),
        clave -> new Acumulador(grupo)
    );

acumulador.agregar(valor, divisor);

actual.sumaTotal = actual.sumaTotal.add(valor);
actual.divisorTotal = actual.divisorTotal.add(divisor);

    }

    private Grupo obtenerGrupo(
        DimensionEstadisticaEnums dimension,
        MetricaEstadisticaEnums metrica,
        Contexto c
    ) {

        LocalDateTime fecha = c.fecha;

        return switch (dimension) {

            case TOTAL ->
                grupo(
                    "METRICA:" + metrica.name(),
                    "Total"
                );

            case FECHA -> {

                String valor = fecha.toLocalDate().toString();

                yield grupo(
                    "FECHA:" + valor,
                    valor
                );
            }

            case DIA_SEMANA -> {

                int dia = fecha.getDayOfWeek().getValue();

                yield grupo(
                    "DIA_SEMANA:" + dia,
                    capitalizar(
                        fecha.getDayOfWeek().getDisplayName(
                            TextStyle.FULL,
                            IDIOMA
                        )
                    )
                );
            }

            case HORA -> {

                String hora = String.format(
                    "%02d:00",
                    fecha.getHour()
                );

                yield grupo(
                    "FRANJA_HORARIA:" + fecha.getHour(),
                    hora
                );
            }

            case SEMANA -> {

                int anio = fecha.get(
                    IsoFields.WEEK_BASED_YEAR
                );

                int semana = fecha.get(
                    IsoFields.WEEK_OF_WEEK_BASED_YEAR
                );

                String clave = String.format(
                    "%04d-%02d",
                    anio,
                    semana
                );

                yield grupo(
                    "SEMANA:" + clave,
                    "Semana " + semana + " · " + anio
                );
            }

            case MES -> {

                String valor =
                    YearMonth.from(fecha).toString();

                yield grupo("MES:" + valor, valor);
            }

            case ANIO -> {

                String valor =
                    String.valueOf(fecha.getYear());

                yield grupo("ANIO:" + valor, valor);
            }

            case EMPLEADO ->
                grupo(
                    "EMPLEADO:" + c.idEmpleado,
                    texto(c.nombreEmpleado, "Sin empleada")
                );

            case CLIENTE ->
                grupo(
                    "CLIENTE:" + c.idCliente,
                    texto(c.nombreCliente, "Sin clienta")
                );

            case PRODUCTO ->
                grupo(
                    "PRODUCTO:" + c.idProducto,
                    texto(c.nombreProducto, "Sin producto")
                );

            case TIPO_GASTO ->
                grupo(
                    "TIPO_GASTO:" + c.idTipoGasto,
                    texto(c.nombreTipoGasto, "Sin tipo de gasto")
                );

            case ESTADO_COMPRA ->
                grupo(
                    "ESTADO_COMPRA:" + c.estadoCompra,
                    texto(c.estadoCompra, "Sin estado")
                );

            case ESTADO_PRODUCTO ->
                grupo(
                    "ESTADO_PRODUCTO:" + c.estadoProducto,
                    texto(c.estadoProducto, "Sin estado")
                );

            case METODO_PAGO ->
                grupo(
                    "METODO_PAGO:" + c.metodoPago,
                    texto(c.metodoPago, "Sin método")
                );

            case ESTADO_TURNO ->
                grupo(
                    "ESTADO_TURNO:" + c.estadoTurno,
                    texto(c.estadoTurno, "Sin estado")
                );

            case ESTADO_REPROGRAMACION ->
                grupo(
                    "ESTADO_REPROGRAMACION:" +
                        c.estadoReprogramacion,
                    texto(
                        c.estadoReprogramacion,
                        "Sin estado"
                    )
                );

            case MEDIO_RECORDATORIO ->
                grupo(
                    "MEDIO_RECORDATORIO:" +
                        c.medioRecordatorio,
                    texto(
                        c.medioRecordatorio,
                        "Sin medio"
                    )
                );

            case SERVICIO, CATEGORIA_SERVICIO ->
                throw new IllegalArgumentException(
                    "La dimensión no está disponible " +
                    "para esta métrica"
                );
        };
    }

    private Grupo grupo(
        String clave,
        String etiqueta
    ) {
        return new Grupo(clave, etiqueta, clave);
    }

    private String texto(
        String valor,
        String predeterminado
    ) {

        return valor == null || valor.isBlank()
            ? predeterminado
            : valor.replace('_', ' ');
    }

    private String capitalizar(String valor) {

        if (valor == null || valor.isBlank()) {
            return "";
        }

        return valor.substring(0, 1).toUpperCase(IDIOMA)
            + valor.substring(1);
    }

    //========================================
    //Resultado
    //========================================

    private ResultadoEstadisticaPersonalizadaDTO construirResultado(
        EstadisticaPersonalizadaEntity cfg,
        LocalDate inicio,
        LocalDate fin
    ) {

        //====================================
        //Obtener acumuladores de la ejecución
        //====================================

        EstadoCalculo actual = estadoCalculo.get();

        String unidad = obtenerUnidad(cfg.getMetrica());

        List<DatoResultadoEstadisticaDTO> datos =
            new ArrayList<>();

        //====================================
        //Convertir acumuladores a DTOs
        //====================================

        for (Acumulador acumulador : actual.acumulados.values()) {

            BigDecimal valor = resolverValor(
                acumulador.suma,
                acumulador.divisor,
                unidad
            );

            DatoResultadoEstadisticaDTO dato =
                new DatoResultadoEstadisticaDTO();

            dato.setClave(
                acumulador.grupo.clave()
            );

            dato.setEtiqueta(
                acumulador.grupo.etiqueta()
            );

            dato.setClaveColor(
                acumulador.grupo.claveColor()
            );

            dato.setValor(valor);

            dato.setCantidad(
                valor.longValue()
            );

            datos.add(dato);
        }

        //====================================
        //Identificar dimensión temporal
        //====================================

        boolean temporal = switch (cfg.getDimension()) {

            case FECHA,
                 DIA_SEMANA,
                 HORA,
                 SEMANA,
                 MES,
                 ANIO -> true;

            default -> false;
        };

        //====================================
        //Ordenar resultados
        //====================================

        if (temporal) {

            //================================
            //Orden cronológico para horas
            //================================

            if (
                cfg.getDimension() ==
                    DimensionEstadisticaEnums.HORA
            ) {

                datos.sort(
                    Comparator.comparing(
                        DatoResultadoEstadisticaDTO::getEtiqueta
                    )
                );

            } else {

                //============================
                //Fechas, días, semanas, meses
                //============================

                datos.sort(
                    Comparator.comparing(
                        DatoResultadoEstadisticaDTO::getClave
                    )
                );
            }

        } else {

            //================================
            //Rankings de mayor a menor
            //================================

            datos.sort(
                Comparator.comparing(
                    DatoResultadoEstadisticaDTO::getValor
                ).reversed()
            );
        }

        //====================================
        //Obtener colores únicos y permanentes
        //====================================

        Map<String, String> colores =
            colorService.obtenerOAsignarColores(
                datos.stream()
                    .map(
                        DatoResultadoEstadisticaDTO::getClaveColor
                    )
                    .toList()
            );

        //====================================
        //Asignar colores a los resultados
        //====================================

        for (DatoResultadoEstadisticaDTO dato : datos) {

            dato.setColorHex(
                colores.get(dato.getClaveColor())
            );
        }

        //====================================
        //Calcular valor total
        //====================================

        BigDecimal total = resolverValor(
            actual.sumaTotal,
            actual.divisorTotal,
            unidad
        );

        //====================================
        //Construir respuesta final
        //====================================

        ResultadoEstadisticaPersonalizadaDTO respuesta =
            new ResultadoEstadisticaPersonalizadaDTO();

        respuesta.setIdEstadistica(
            cfg.getId()
        );

        respuesta.setNombre(
            cfg.getNombre()
        );

        respuesta.setMetrica(
            cfg.getMetrica()
        );

        respuesta.setDimension(
            cfg.getDimension()
        );

        respuesta.setTipoGrafico(
            cfg.getTipoGrafico()
        );

        respuesta.setFechaInicio(inicio);
        respuesta.setFechaFin(fin);

        respuesta.setTotal(
            total.longValue()
        );

        respuesta.setTotalValor(total);

        respuesta.setUnidad(unidad);

        respuesta.setDatos(datos);

        return respuesta;
    }

    private BigDecimal resolverValor(
        BigDecimal suma,
        BigDecimal divisor,
        String unidad
    ) {

        if (
            unidad.equals("PORCENTAJE") ||
            unidad.equals("PROMEDIO") ||
            unidad.equals("HORAS_PROMEDIO")
        ) {

            if (divisor.signum() == 0) {
                return CERO;
            }

            BigDecimal resultado = suma.divide(
                divisor,
                2,
                RoundingMode.HALF_UP
            );

            if (unidad.equals("PORCENTAJE")) {
                return resultado.multiply(
                    BigDecimal.valueOf(100)
                );
            }

            return resultado;
        }

        return suma;
    }

    private String obtenerUnidad(
        MetricaEstadisticaEnums metrica
    ) {

        return switch (metrica) {

            case FACTURACION_TIENDA,
                 INGRESOS_CONFIRMADOS,
                 EGRESOS_CONFIRMADOS,
                 RESULTADO_FINANCIERO ->
                "DINERO";

            case TICKET_PROMEDIO_TIENDA ->
                "PROMEDIO";

            case TASA_CANCELACION,
                 TASA_AUSENCIAS,
                 TASA_FINALIZACION ->
                "PORCENTAJE";

            case ANTICIPACION_PROMEDIO_HORAS ->
                "HORAS_PROMEDIO";

            case MINUTOS_TURNOS_FINALIZADOS,
                 MINUTOS_TURNOS_PROGRAMADOS,
                 MINUTOS_REALES_TRATAMIENTOS ->
                "MINUTOS";

            case UNIDADES_VENDIDAS,
                 STOCK_ACTUAL ->
                "UNIDADES";

            default -> "CANTIDAD";
        };
    }
}
