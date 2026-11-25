package com.example.beautymanager.Servicio.servicioImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.beautymanager.Modelo.DTO.DatoResultadoEstadisticaDTO;
import com.example.beautymanager.Modelo.DTO.ResultadoEstadisticaPersonalizadaDTO;
import com.example.beautymanager.Modelo.Entidad.EstadisticaPersonalizadaEntity;
import com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums;
import com.example.beautymanager.Modelo.Enums.EstadoTurnoEnums;
import com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums;
import com.example.beautymanager.Repositorio.EstadisticaPersonalizadaRepository;
import com.example.beautymanager.Servicio.ColorEstadisticaService;
import com.example.beautymanager.Servicio.MotorEstadisticasService;
import com.example.beautymanager.exception.BusinessException;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

@Service
public class MotorEstadisticasServiceImpl implements MotorEstadisticasService {

    private static final Locale IDIOMA =
        Locale.forLanguageTag("es-AR");

    private final EstadisticaPersonalizadaRepository estadisticaRepository;
    private final EntityManager entityManager;
    private final ColorEstadisticaService colorEstadisticaService;
    private final MotorEstadisticasAvanzadasServiceImpl motorAvanzado;

    public MotorEstadisticasServiceImpl(
        EstadisticaPersonalizadaRepository estadisticaRepository,
        EntityManager entityManager,
        ColorEstadisticaService colorEstadisticaService, MotorEstadisticasAvanzadasServiceImpl motorAvanzado
    ) {
        this.estadisticaRepository = estadisticaRepository;
        this.entityManager = entityManager;
        this.colorEstadisticaService = colorEstadisticaService;
        this.motorAvanzado = motorAvanzado;
    }

    //========================================
    //Ejecutar estadística
    //========================================

    @Override
    @Transactional
    public ResultadoEstadisticaPersonalizadaDTO ejecutar(
        Long idEstadistica,
        LocalDate fechaInicio,
        LocalDate fechaFin
    ) {

        //========================================
    //Validar fechas
    //========================================

    validarFechas(fechaInicio, fechaFin);

    if (idEstadistica == null || idEstadistica <= 0) {

        throw new BusinessException(
            "El identificador de la estadística es inválido"
        );
    }

    //========================================
    //Obtener configuración
    //========================================

    EstadisticaPersonalizadaEntity configuracion =
        estadisticaRepository.findById(idEstadistica)
            .orElseThrow(() -> new BusinessException(
                "Estadística personalizada no encontrada"
            ));

    if (!Boolean.TRUE.equals(configuracion.getActivo())) {

        throw new BusinessException(
            "La estadística está desactivada"
        );
    }

    //========================================
    //Delegar estadísticas avanzadas
    //========================================

    if (configuracion.getMetrica().esAvanzada()) {

        return motorAvanzado.calcular(
            configuracion,
            fechaInicio,
            fechaFin
        );
    }

    //========================================
    //Estadísticas de turnos y servicios
    //========================================

    Map<String, DatoResultadoEstadisticaDTO> acumulados =
        new LinkedHashMap<>();

    long total;

    if (configuracion.getMetrica().esServicio()) {

        total = procesarServicios(
            configuracion,
            fechaInicio,
            fechaFin,
            acumulados
        );

    } else {

        total = procesarTurnos(
            configuracion,
            fechaInicio,
            fechaFin,
            acumulados
        );
    }

    //========================================
    //Indicadores sin registros
    //========================================

    if (
        acumulados.isEmpty() &&
        configuracion.getDimension() ==
            DimensionEstadisticaEnums.TOTAL
    ) {

        DatoResultadoEstadisticaDTO dato =
            new DatoResultadoEstadisticaDTO();

        dato.setClave("TOTAL");
        dato.setEtiqueta("Total");
        dato.setCantidad(0L);

        dato.setClaveColor(
            "METRICA:" + configuracion.getMetrica().name()
        );

        acumulados.put("TOTAL", dato);
    }

    //========================================
    //Ordenar datos
    //========================================

    List<DatoResultadoEstadisticaDTO> datos =
        new ArrayList<>(acumulados.values());

    ordenarResultados(
        configuracion.getDimension(),
        datos
    );

    //========================================
    //Obtener colores globales
    //========================================

    Map<String, String> colores =
        colorEstadisticaService.obtenerOAsignarColores(
            datos.stream()
                .map(
                    DatoResultadoEstadisticaDTO::getClaveColor
                )
                .toList()
        );

    for (DatoResultadoEstadisticaDTO dato : datos) {

        dato.setColorHex(
            colores.get(dato.getClaveColor())
        );

        //Valor numérico para el frontend avanzado.

        dato.setValor(
            java.math.BigDecimal.valueOf(
                dato.getCantidad()
            )
        );
    }

    //========================================
    //Construir respuesta
    //========================================

    ResultadoEstadisticaPersonalizadaDTO resultado =
        new ResultadoEstadisticaPersonalizadaDTO();

    resultado.setIdEstadistica(
        configuracion.getId()
    );

    resultado.setNombre(
        configuracion.getNombre()
    );

    resultado.setMetrica(
        configuracion.getMetrica()
    );

    resultado.setDimension(
        configuracion.getDimension()
    );

    resultado.setTipoGrafico(
        configuracion.getTipoGrafico()
    );

    resultado.setFechaInicio(fechaInicio);
    resultado.setFechaFin(fechaFin);

    resultado.setTotal(total);

    resultado.setTotalValor(
        java.math.BigDecimal.valueOf(total)
    );

    resultado.setUnidad("CANTIDAD");

    resultado.setDatos(datos);

    return resultado;
    }

    //========================================
    //Estadísticas de turnos
    //========================================

    private long procesarTurnos(
        EstadisticaPersonalizadaEntity configuracion,
        LocalDate inicio,
        LocalDate fin,
        Map<String, DatoResultadoEstadisticaDTO> acumulados
    ) {

        MetricaEstadisticaEnums metrica =
            configuracion.getMetrica();

        String campoFecha = metrica.usaFechaCreacion()
            ? "t.fechaCreacion"
            : "t.fechaHoraInicio";

        StringBuilder jpql = new StringBuilder("""
            SELECT
                %s,
                t.estadoTurno,
                e.id,
                u.nombre,
                u.apellido,
                cl.id,
                uc.nombre,
                uc.apellido
            FROM TurnoEntity t
            LEFT JOIN t.empleado e
            LEFT JOIN e.usuario u
            LEFT JOIN t.cliente cl
            LEFT JOIN cl.usuario uc
            WHERE %s >= :inicio
              AND %s < :fin
            """.formatted(
                campoFecha,
                campoFecha,
                campoFecha
            )
        );

        if (metrica.estadoRequerido() != null) {
            jpql.append(" AND t.estadoTurno = :estado");
        }

        if (configuracion.getIdEmpleado() != null) {
            jpql.append(" AND e.id = :idEmpleado");
        }

        TypedQuery<Object[]> consulta =
            entityManager.createQuery(
                jpql.toString(),
                Object[].class
            );

        aplicarPeriodo(consulta, inicio, fin);

        if (metrica.estadoRequerido() != null) {
            consulta.setParameter(
                "estado",
                metrica.estadoRequerido()
            );
        }

        if (configuracion.getIdEmpleado() != null) {
            consulta.setParameter(
                "idEmpleado",
                configuracion.getIdEmpleado()
            );
        }

        long total = 0L;

        for (Object[] fila : consulta.getResultList()) {

            LocalDateTime fecha = (LocalDateTime) fila[0];

            EstadoTurnoEnums estado =
                (EstadoTurnoEnums) fila[1];

            Long idEmpleado = convertirLong(fila[2]);

            String nombreEmpleado = nombreCompleto(
                fila[3],
                fila[4],
                "Sin empleada asignada"
            );

            Long idCliente = convertirLong(fila[5]);

            String nombreCliente = nombreCompleto(
                fila[6],
                fila[7],
                "Sin clienta asignada"
            );

            Grupo grupo = determinarGrupo(
                metrica,
                configuracion.getDimension(),
                fecha,
                estado,
                idEmpleado,
                nombreEmpleado,
                idCliente,
                nombreCliente,
                null,
                null,
                null,
                null
            );

            acumular(acumulados, grupo, 1L);

            total++;
        }

        return total;
    }

    //========================================
    //Estadísticas de servicios
    //========================================

    private long procesarServicios(
        EstadisticaPersonalizadaEntity configuracion,
        LocalDate inicio,
        LocalDate fin,
        Map<String, DatoResultadoEstadisticaDTO> acumulados
    ) {

        MetricaEstadisticaEnums metrica =
            configuracion.getMetrica();

        String campoFecha = metrica.usaFechaCreacion()
            ? "t.fechaCreacion"
            : "t.fechaHoraInicio";

        StringBuilder jpql = new StringBuilder("""
            SELECT
                %s,
                t.estadoTurno,
                e.id,
                u.nombre,
                u.apellido,
                cl.id,
                uc.nombre,
                uc.apellido,
                s.id,
                s.nombre,
                cat.id,
                cat.nombre
            FROM TurnoServicioEntity ts
            JOIN ts.turno t
            JOIN ts.servicio s
            LEFT JOIN s.categoria cat
            LEFT JOIN t.empleado e
            LEFT JOIN e.usuario u
            LEFT JOIN t.cliente cl
            LEFT JOIN cl.usuario uc
            WHERE %s >= :inicio
              AND %s < :fin
            """.formatted(
                campoFecha,
                campoFecha,
                campoFecha
            )
        );

        if (metrica.estadoRequerido() != null) {
            jpql.append(" AND t.estadoTurno = :estado");
        }

        if (configuracion.getIdEmpleado() != null) {
            jpql.append(" AND e.id = :idEmpleado");
        }

        if (configuracion.getIdCategoriaServicio() != null) {
            jpql.append(" AND cat.id = :idCategoria");
        }

        if (configuracion.getIdServicio() != null) {
            jpql.append(" AND s.id = :idServicio");
        }

        TypedQuery<Object[]> consulta =
            entityManager.createQuery(
                jpql.toString(),
                Object[].class
            );

        aplicarPeriodo(consulta, inicio, fin);

        if (metrica.estadoRequerido() != null) {
            consulta.setParameter(
                "estado",
                metrica.estadoRequerido()
            );
        }

        if (configuracion.getIdEmpleado() != null) {
            consulta.setParameter(
                "idEmpleado",
                configuracion.getIdEmpleado()
            );
        }

        if (configuracion.getIdCategoriaServicio() != null) {
            consulta.setParameter(
                "idCategoria",
                configuracion.getIdCategoriaServicio()
            );
        }

        if (configuracion.getIdServicio() != null) {
            consulta.setParameter(
                "idServicio",
                configuracion.getIdServicio()
            );
        }

        long total = 0L;

        for (Object[] fila : consulta.getResultList()) {

            LocalDateTime fecha = (LocalDateTime) fila[0];

            EstadoTurnoEnums estado =
                (EstadoTurnoEnums) fila[1];

            Long idEmpleado = convertirLong(fila[2]);

            String nombreEmpleado = nombreCompleto(
                fila[3],
                fila[4],
                "Sin empleada asignada"
            );

            Long idCliente = convertirLong(fila[5]);

            String nombreCliente = nombreCompleto(
                fila[6],
                fila[7],
                "Sin clienta asignada"
            );

            Long idServicio = convertirLong(fila[8]);
            String nombreServicio = texto(fila[9]);

            Long idCategoria = convertirLong(fila[10]);
            String nombreCategoria = texto(fila[11]);

            Grupo grupo = determinarGrupo(
                metrica,
                configuracion.getDimension(),
                fecha,
                estado,
                idEmpleado,
                nombreEmpleado,
                idCliente,
                nombreCliente,
                idServicio,
                nombreServicio,
                idCategoria,
                nombreCategoria
            );

            acumular(acumulados, grupo, 1L);

            total++;
        }

        return total;
    }

    //========================================
    //Determinar agrupación
    //========================================

    private Grupo determinarGrupo(
        MetricaEstadisticaEnums metrica,
        DimensionEstadisticaEnums dimension,
        LocalDateTime fecha,
        EstadoTurnoEnums estado,
        Long idEmpleado,
        String nombreEmpleado,
        Long idCliente,
        String nombreCliente,
        Long idServicio,
        String nombreServicio,
        Long idCategoria,
        String nombreCategoria
    ) {

        return switch (dimension) {

            case TOTAL ->
                new Grupo(
                    "TOTAL",
                    "Total",
                    "METRICA:" + metrica.name()
                );

            case FECHA -> {

                String valor = fecha.toLocalDate().toString();

                yield new Grupo(
                    "FECHA:" + valor,
                    valor,
                    "FECHA:" + valor
                );
            }

            case DIA_SEMANA -> {

                int dia = fecha.getDayOfWeek().getValue();

                String nombre = fecha.getDayOfWeek()
                    .getDisplayName(
                        TextStyle.FULL,
                        IDIOMA
                    );

                yield new Grupo(
                    String.format("DIA:%02d", dia),
                    capitalizar(nombre),
                    "DIA_SEMANA:" + dia
                );
            }

            case HORA -> {

                int hora = fecha.getHour();

                String valor = String.format(
                    "%02d:00",
                    hora
                );

                yield new Grupo(
                    "HORA:" + valor,
                    valor,
                    "FRANJA_HORARIA:" + hora
                );
            }

            case SEMANA -> {

                int anio = fecha.get(
                    IsoFields.WEEK_BASED_YEAR
                );

                int semana = fecha.get(
                    IsoFields.WEEK_OF_WEEK_BASED_YEAR
                );

                String valor = String.format(
                    "%04d-%02d",
                    anio,
                    semana
                );

                yield new Grupo(
                    "SEMANA:" + valor,
                    "Semana " + semana + " · " + anio,
                    "SEMANA:" + valor
                );
            }

            case MES -> {

                String valor =
                    YearMonth.from(fecha).toString();

                yield new Grupo(
                    "MES:" + valor,
                    valor,
                    "MES:" + valor
                );
            }

            case ANIO -> {

                String valor =
                    String.valueOf(fecha.getYear());

                yield new Grupo(
                    "ANIO:" + valor,
                    valor,
                    "ANIO:" + valor
                );
            }

            case EMPLEADO ->
                new Grupo(
                    "EMPLEADO:" + idEmpleado,
                    nombreEmpleado,
                    idEmpleado == null
                        ? "EMPLEADO:SIN_ASIGNAR"
                        : "EMPLEADO:" + idEmpleado
                );

            case CLIENTE ->
                new Grupo(
                    "CLIENTE:" + idCliente,
                    nombreCliente,
                    idCliente == null
                        ? "CLIENTE:SIN_ASIGNAR"
                        : "CLIENTE:" + idCliente
                );

            case SERVICIO ->
                new Grupo(
                    "SERVICIO:" + idServicio,
                    nombreServicio,
                    "SERVICIO:" + idServicio
                );

            case CATEGORIA_SERVICIO ->
                new Grupo(
                    "CATEGORIA:" + idCategoria,
                    nombreCategoria.isBlank()
                        ? "Sin categoría"
                        : nombreCategoria,
                    idCategoria == null
                        ? "CATEGORIA_SERVICIO:SIN_ASIGNAR"
                        : "CATEGORIA_SERVICIO:" + idCategoria
                );

            case ESTADO_TURNO ->
                new Grupo(
                    "ESTADO:" + estado.name(),
                    estado.name().replace('_', ' '),
                    "ESTADO_TURNO:" + estado.name()
                );

            
case PRODUCTO,
     ESTADO_PRODUCTO,
     ESTADO_COMPRA,
     TIPO_GASTO,
     METODO_PAGO,
     ESTADO_REPROGRAMACION,
     MEDIO_RECORDATORIO ->

    throw new BusinessException(
        "La dimensión " + dimension +
        " debe procesarse mediante el motor avanzado"
    );

        };
    }

    //========================================
    //Acumular registros
    //========================================

    private void acumular(
        Map<String, DatoResultadoEstadisticaDTO> acumulados,
        Grupo grupo,
        long cantidad
    ) {

        DatoResultadoEstadisticaDTO dato =
            acumulados.computeIfAbsent(
                grupo.clave(),
                clave -> {

                    DatoResultadoEstadisticaDTO nuevo =
                        new DatoResultadoEstadisticaDTO();

                    nuevo.setClave(grupo.clave());
                    nuevo.setEtiqueta(grupo.etiqueta());
                    nuevo.setClaveColor(grupo.claveColor());
                    nuevo.setCantidad(0L);

                    return nuevo;
                }
            );

        dato.setCantidad(
            dato.getCantidad() + cantidad
        );
    }

    //========================================
    //Parámetros temporales
    //========================================

    private void aplicarPeriodo(
        TypedQuery<Object[]> consulta,
        LocalDate inicio,
        LocalDate fin
    ) {

        consulta.setParameter(
            "inicio",
            inicio.atStartOfDay()
        );

        consulta.setParameter(
            "fin",
            fin.plusDays(1).atStartOfDay()
        );
    }

    //========================================
    //Ordenar resultados
    //========================================

    private void ordenarResultados(
        DimensionEstadisticaEnums dimension,
        List<DatoResultadoEstadisticaDTO> datos
    ) {

        if (
            dimension == DimensionEstadisticaEnums.FECHA ||
            dimension == DimensionEstadisticaEnums.DIA_SEMANA ||
            dimension == DimensionEstadisticaEnums.HORA ||
            dimension == DimensionEstadisticaEnums.SEMANA ||
            dimension == DimensionEstadisticaEnums.MES ||
            dimension == DimensionEstadisticaEnums.ANIO
        ) {

            datos.sort(
                Comparator.comparing(
                    DatoResultadoEstadisticaDTO::getClave
                )
            );

        } else {

            datos.sort(
                Comparator
                    .comparingLong(
                        DatoResultadoEstadisticaDTO::getCantidad
                    )
                    .reversed()
                    .thenComparing(
                        DatoResultadoEstadisticaDTO::getEtiqueta,
                        String.CASE_INSENSITIVE_ORDER
                    )
            );
        }
    }

    //========================================
    //Validar fechas
    //========================================

    private void validarFechas(
        LocalDate inicio,
        LocalDate fin
    ) {

        if (inicio == null || fin == null) {
            throw new BusinessException(
                "Las fechas son obligatorias"
            );
        }

        if (inicio.isAfter(fin)) {
            throw new BusinessException(
                "La fecha inicial no puede superar a la final"
            );
        }
    }

    //========================================
    //Utilidades
    //========================================

    private Long convertirLong(Object valor) {

        return valor == null
            ? null
            : ((Number) valor).longValue();
    }

    private String texto(Object valor) {

        return valor == null
            ? ""
            : valor.toString();
    }

    private String nombreCompleto(
        Object nombre,
        Object apellido,
        String valorPredeterminado
    ) {

        String completo = (
            texto(nombre) + " " + texto(apellido)
        ).trim();

        return completo.isBlank()
            ? valorPredeterminado
            : completo;
    }

    private String capitalizar(String valor) {

        if (valor.isBlank()) {
            return valor;
        }

        return valor.substring(0, 1).toUpperCase(IDIOMA)
            + valor.substring(1);
    }

    private record Grupo(
        String clave,
        String etiqueta,
        String claveColor
    ) {
    }
}
