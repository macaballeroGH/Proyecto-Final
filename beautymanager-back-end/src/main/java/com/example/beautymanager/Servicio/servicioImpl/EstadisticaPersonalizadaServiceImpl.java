package com.example.beautymanager.Servicio.servicioImpl;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.beautymanager.Modelo.DTO.GuardarEstadisticaPersonalizadaDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerEstadisticaPersonalizadaDTO;
import com.example.beautymanager.Modelo.Entidad.EstadisticaPersonalizadaEntity;
import com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.CATEGORIA_SERVICIO;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.CLIENTE;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.DIA_SEMANA;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.EMPLEADO;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.ESTADO_REPROGRAMACION;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.ESTADO_TURNO;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.FECHA;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.HORA;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.MEDIO_RECORDATORIO;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.MES;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.METODO_PAGO;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.PRODUCTO;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.SEMANA;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.SERVICIO;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.TIPO_GASTO;
import static com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums.TOTAL;
import com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.ANTICIPACION_PROMEDIO_HORAS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.CLIENTAS_PRIMERA_VISITA;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.CLIENTAS_RECURRENTES;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.CLIENTAS_UNICAS_ATENDIDAS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.COMPRAS_PAGADAS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.EGRESOS_CONFIRMADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.EMPLEADAS_CON_TURNOS_FINALIZADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.FACTURACION_TIENDA;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.INGRESOS_CONFIRMADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.INTENTOS_RECORDATORIOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.MINUTOS_REALES_TRATAMIENTOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.MINUTOS_TURNOS_FINALIZADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.MINUTOS_TURNOS_PROGRAMADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.PRODUCTOS_SIN_STOCK;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.PRODUCTOS_SIN_VENTAS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.RECORDATORIOS_MARCADOS_ENVIADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.RECORDATORIOS_PENDIENTES;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.RECORDATORIOS_PROGRAMADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.REPROGRAMACIONES_ACEPTADAS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.REPROGRAMACIONES_RECHAZADAS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.REPROGRAMACIONES_SOLICITADAS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.RESULTADO_FINANCIERO;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.SERVICIOS_AUSENTES;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.SERVICIOS_CANCELADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.SERVICIOS_CONFIRMADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.SERVICIOS_EN_CURSO;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.SERVICIOS_FINALIZADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.SERVICIOS_PENDIENTES;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.SERVICIOS_RECHAZADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.SERVICIOS_REPROGRAMADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.SERVICIOS_SOLICITADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.STOCK_ACTUAL;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.TASA_AUSENCIAS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.TASA_CANCELACION;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.TASA_FINALIZACION;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.TICKET_PROMEDIO_TIENDA;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.TRATAMIENTOS_REGISTRADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.TURNOS_AUSENTES;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.TURNOS_CANCELADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.TURNOS_FINALIZADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.TURNOS_PENDIENTES;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.TURNOS_RECHAZADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.TURNOS_REGISTRADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.TURNOS_REPROGRAMADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.TURNOS_SOLICITADOS;
import static com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums.UNIDADES_VENDIDAS;
import com.example.beautymanager.Modelo.Enums.TipoGraficoEstadisticaEnums;
import static com.example.beautymanager.Modelo.Enums.TipoGraficoEstadisticaEnums.BARRAS;
import static com.example.beautymanager.Modelo.Enums.TipoGraficoEstadisticaEnums.DONA;
import static com.example.beautymanager.Modelo.Enums.TipoGraficoEstadisticaEnums.INDICADOR;
import static com.example.beautymanager.Modelo.Enums.TipoGraficoEstadisticaEnums.LINEAS;
import com.example.beautymanager.Repositorio.CategoriaServicioRepository;
import com.example.beautymanager.Repositorio.EmpleadoRepository;
import com.example.beautymanager.Repositorio.EstadisticaPersonalizadaRepository;
import com.example.beautymanager.Repositorio.ServicioRepository;
import com.example.beautymanager.Servicio.AuditoriaService;
import com.example.beautymanager.Servicio.EstadisticaPersonalizadaService;
import com.example.beautymanager.exception.BusinessException;

@Service 
public class EstadisticaPersonalizadaServiceImpl implements EstadisticaPersonalizadaService {

    
private static final Map<
    MetricaEstadisticaEnums,
    Set<DimensionEstadisticaEnums>
> DIMENSIONES_PERMITIDAS = crearDimensionesPermitidas();

//========================================
//Construir catálogo dinámico
//========================================


private static Map<
    MetricaEstadisticaEnums,
    Set<DimensionEstadisticaEnums>
> crearDimensionesPermitidas() {

    Map<
        MetricaEstadisticaEnums,
        Set<DimensionEstadisticaEnums>
    > resultado = new EnumMap<>(
        MetricaEstadisticaEnums.class
    );

    for (MetricaEstadisticaEnums metrica :
            MetricaEstadisticaEnums.values()) {

        EnumSet<DimensionEstadisticaEnums> dimensiones =
            EnumSet.of(
                DimensionEstadisticaEnums.TOTAL,
                DimensionEstadisticaEnums.FECHA,
                DimensionEstadisticaEnums.DIA_SEMANA,
                DimensionEstadisticaEnums.HORA,
                DimensionEstadisticaEnums.SEMANA,
                DimensionEstadisticaEnums.MES,
                DimensionEstadisticaEnums.ANIO
            );

        if (!metrica.esAvanzada()) {

            dimensiones.add(
                DimensionEstadisticaEnums.EMPLEADO
            );

            dimensiones.add(
                DimensionEstadisticaEnums.CLIENTE
            );

            dimensiones.add(
                DimensionEstadisticaEnums.ESTADO_TURNO
            );

            if (metrica.esServicio()) {

                dimensiones.add(
                    DimensionEstadisticaEnums.SERVICIO
                );

                dimensiones.add(
                    DimensionEstadisticaEnums.CATEGORIA_SERVICIO
                );
            }

        } else {

            switch (metrica) {

                case COMPRAS_PAGADAS,
                     TICKET_PROMEDIO_TIENDA -> {

                    dimensiones.add(
                        DimensionEstadisticaEnums.CLIENTE
                    );

                    dimensiones.add(
                        DimensionEstadisticaEnums.ESTADO_COMPRA
                    );
                }

                case UNIDADES_VENDIDAS,
                     FACTURACION_TIENDA -> {

                    dimensiones.add(
                        DimensionEstadisticaEnums.PRODUCTO
                    );

                    dimensiones.add(
                        DimensionEstadisticaEnums.CLIENTE
                    );
                }

                case STOCK_ACTUAL,
                     PRODUCTOS_SIN_STOCK,
                     PRODUCTOS_SIN_VENTAS -> {

                    dimensiones = EnumSet.of(
                        DimensionEstadisticaEnums.TOTAL,
                        DimensionEstadisticaEnums.PRODUCTO,
                        DimensionEstadisticaEnums.ESTADO_PRODUCTO
                    );
                }

                case INGRESOS_CONFIRMADOS,
                     RESULTADO_FINANCIERO -> {

                    dimensiones.add(
                        DimensionEstadisticaEnums.METODO_PAGO
                    );
                }

                case EGRESOS_CONFIRMADOS -> {

                    dimensiones.add(
                        DimensionEstadisticaEnums.METODO_PAGO
                    );

                    dimensiones.add(
                        DimensionEstadisticaEnums.TIPO_GASTO
                    );
                }

                case CLIENTAS_UNICAS_ATENDIDAS,
                     CLIENTAS_RECURRENTES -> {

                    //La deduplicación actual es global
                    //para todo el período.

                    dimensiones = EnumSet.of(
                        DimensionEstadisticaEnums.TOTAL,
                        DimensionEstadisticaEnums.CLIENTE
                    );
                }

                case CLIENTAS_PRIMERA_VISITA -> {

                    dimensiones.add(
                        DimensionEstadisticaEnums.CLIENTE
                    );
                }

                case EMPLEADAS_CON_TURNOS_FINALIZADOS -> {

                    dimensiones = EnumSet.of(
                        DimensionEstadisticaEnums.TOTAL,
                        DimensionEstadisticaEnums.EMPLEADO
                    );
                }

                case MINUTOS_TURNOS_FINALIZADOS,
                     MINUTOS_TURNOS_PROGRAMADOS,
                     TRATAMIENTOS_REGISTRADOS,
                     MINUTOS_REALES_TRATAMIENTOS,
                     TASA_CANCELACION,
                     TASA_AUSENCIAS,
                     TASA_FINALIZACION,
                     ANTICIPACION_PROMEDIO_HORAS -> {

                    dimensiones.add(
                        DimensionEstadisticaEnums.EMPLEADO
                    );

                    dimensiones.add(
                        DimensionEstadisticaEnums.CLIENTE
                    );
                }

                case REPROGRAMACIONES_SOLICITADAS,
                     REPROGRAMACIONES_ACEPTADAS,
                     REPROGRAMACIONES_RECHAZADAS -> {

                    dimensiones.add(
                        DimensionEstadisticaEnums.EMPLEADO
                    );

                    dimensiones.add(
                        DimensionEstadisticaEnums.CLIENTE
                    );

                    dimensiones.add(
                        DimensionEstadisticaEnums.ESTADO_REPROGRAMACION
                    );
                }

                case RECORDATORIOS_PROGRAMADOS,
                     RECORDATORIOS_MARCADOS_ENVIADOS,
                     RECORDATORIOS_PENDIENTES,
                     INTENTOS_RECORDATORIOS -> {

                    dimensiones.add(
                        DimensionEstadisticaEnums.EMPLEADO
                    );

                    dimensiones.add(
                        DimensionEstadisticaEnums.MEDIO_RECORDATORIO
                    );
                }

                default -> {
                }
            }
        }

        resultado.put(metrica, dimensiones);
    }

    return resultado;
}



    private final EstadisticaPersonalizadaRepository estadisticaRepository;
    private final CategoriaServicioRepository categoriaRepository;
    private final ServicioRepository servicioRepository;
    private final EmpleadoRepository empleadoRepository;
    private final AuditoriaService auditoriaService;


    public EstadisticaPersonalizadaServiceImpl(
        EstadisticaPersonalizadaRepository estadisticaRepository,
        CategoriaServicioRepository categoriaRepository,
        ServicioRepository servicioRepository,
        EmpleadoRepository empleadoRepository, AuditoriaService auditoriaService
    ) {
        this.estadisticaRepository = estadisticaRepository;
        this.categoriaRepository = categoriaRepository;
        this.servicioRepository = servicioRepository;
        this.empleadoRepository = empleadoRepository;
        this.auditoriaService = auditoriaService;
    }

    //========================================
    //Crear estadística
    //========================================
    @Override
    @Transactional
    public ObtenerEstadisticaPersonalizadaDTO crear(
        GuardarEstadisticaPersonalizadaDTO datos
    ) {

        validar(datos);

        EstadisticaPersonalizadaEntity entidad =
            new EstadisticaPersonalizadaEntity();

        aplicarDatos(entidad, datos);

        entidad =
            estadisticaRepository.saveAndFlush(entidad);

        auditoriaService.registrarCambioSesion(
            "CREAR_ESTADISTICA_PERSONALIZADA",
            "estadistica_personalizada",
            entidad.getId(),
            "Se creó la estadística: "
                + entidad.getNombre(),
            Map.of(),
            datosAuditoria(entidad)
        );

        return convertirDTO(entidad);
    }

    //========================================
    //Actualizar estadística
    //========================================
    @Override
    @Transactional
    public ObtenerEstadisticaPersonalizadaDTO actualizar(
        Long id,
        GuardarEstadisticaPersonalizadaDTO datos
    ) {

        validar(datos);

        EstadisticaPersonalizadaEntity entidad =
            buscar(id);

        Map<String, Object> anteriores =
            datosAuditoria(entidad);

        aplicarDatos(entidad, datos);

        entidad =
            estadisticaRepository.saveAndFlush(entidad);

        auditoriaService.registrarCambioSesion(
            "ACTUALIZAR_ESTADISTICA_PERSONALIZADA",
            "estadistica_personalizada",
            entidad.getId(),
            "Se modificó la estadística: "
                + entidad.getNombre(),
            anteriores,
            datosAuditoria(entidad)
        );

        return convertirDTO(entidad);
    }

    //========================================
    //Listar estadísticas
    //========================================
    @Override
    @Transactional(readOnly = true)
    public List<ObtenerEstadisticaPersonalizadaDTO> listar() {

        return estadisticaRepository.findAllByOrderByIdDesc()
            .stream()
            .map(this::convertirDTO)
            .toList();
    }

    //========================================
    //Activar o desactivar
    //========================================
    @Override
    @Transactional
    public ObtenerEstadisticaPersonalizadaDTO cambiarEstado(
        Long id,
        boolean activo
    ) {

       EstadisticaPersonalizadaEntity entidad =
            buscar(id);

        Map<String, Object> anteriores =
            datosAuditoria(entidad);

        entidad.setActivo(activo);

        entidad =
            estadisticaRepository.saveAndFlush(entidad);

        auditoriaService.registrarCambioSesion(
            activo
                ? "ACTIVAR_ESTADISTICA_PERSONALIZADA"
                : "DESACTIVAR_ESTADISTICA_PERSONALIZADA",
            "estadistica_personalizada",
            entidad.getId(),
            (activo
                ? "Se activó la estadística: "
                : "Se desactivó la estadística: ")
                + entidad.getNombre(),
            anteriores,
            datosAuditoria(entidad)
        );

        return convertirDTO(entidad);
    }

    //========================================
    //Catálogo de posibilidades
    //========================================
    @Override
    @Transactional(readOnly = true)
    public Map<MetricaEstadisticaEnums, List<DimensionEstadisticaEnums>>
        obtenerCatalogo() {

        Map<MetricaEstadisticaEnums, List<DimensionEstadisticaEnums>>
            resultado = new LinkedHashMap<>();

        for (MetricaEstadisticaEnums metrica :
                MetricaEstadisticaEnums.values()) {

            Set<DimensionEstadisticaEnums> dimensiones =
                DIMENSIONES_PERMITIDAS.getOrDefault(
                    metrica,
                    Set.of()
                );

            resultado.put(
                metrica,
                dimensiones.stream().toList()
            );
        }

        return resultado;
    }

    //========================================
    //Buscar entidad
    //========================================
    private EstadisticaPersonalizadaEntity buscar(Long id) {

        if (id == null || id <= 0) {
            throw new BusinessException(
                "El identificador de la estadística es inválido"
            );
        }

        return estadisticaRepository.findById(id)
            .orElseThrow(() -> new BusinessException(
                "Estadística personalizada no encontrada"
            ));
    }

    //========================================
    //Validaciones
    //========================================
    private void validar(
        GuardarEstadisticaPersonalizadaDTO datos
    ) {

        if (datos == null) {
            throw new BusinessException(
                "Los datos de la estadística son obligatorios"
            );
        }

        if (
            datos.getNombre() == null ||
            datos.getNombre().isBlank() ||
            datos.getNombre().trim().length() > 100
        ) {
            throw new BusinessException(
                "El nombre debe contener entre 1 y 100 caracteres"
            );
        }

        if (
            datos.getDescripcion() != null &&
            datos.getDescripcion().length() > 500
        ) {
            throw new BusinessException(
                "La descripción no puede superar los 500 caracteres"
            );
        }

        if (
            datos.getMetrica() == null ||
            datos.getDimension() == null ||
            datos.getTipoGrafico() == null
        ) {
            throw new BusinessException(
                "La métrica, dimensión y tipo de gráfico son obligatorios"
            );
        }

        Set<DimensionEstadisticaEnums> dimensiones =
            DIMENSIONES_PERMITIDAS.get(datos.getMetrica());

        if (
            dimensiones == null ||
            !dimensiones.contains(datos.getDimension())
        ) {
            throw new BusinessException(
                "La dimensión seleccionada no es compatible con la métrica"
            );
        }

        if (
            datos.getTipoGrafico() == TipoGraficoEstadisticaEnums.INDICADOR &&
            datos.getDimension() != DimensionEstadisticaEnums.TOTAL
        ) {
            throw new BusinessException(
                "Un indicador debe utilizar la dimensión TOTAL"
            );
        }

        if (
            datos.getDimension() == DimensionEstadisticaEnums.TOTAL &&
            datos.getTipoGrafico() != TipoGraficoEstadisticaEnums.INDICADOR &&
            datos.getTipoGrafico() != TipoGraficoEstadisticaEnums.TABLA
        ) {
            throw new BusinessException(
                "La dimensión TOTAL requiere un indicador o una tabla"
            );
        }

        if (
            datos.getTipoGrafico() == TipoGraficoEstadisticaEnums.LINEAS &&
            !EnumSet.of(
                DimensionEstadisticaEnums.FECHA,
    DimensionEstadisticaEnums.DIA_SEMANA,
    DimensionEstadisticaEnums.HORA,
    DimensionEstadisticaEnums.SEMANA,
    DimensionEstadisticaEnums.MES,
    DimensionEstadisticaEnums.ANIO
            ).contains(datos.getDimension())
        ) {
            throw new BusinessException(
                "El gráfico de líneas requiere una dimensión temporal"
            );
        }

        validarIdentificador(datos.getIdCategoriaServicio());
        validarIdentificador(datos.getIdServicio());
        validarIdentificador(datos.getIdEmpleado());

        if (
            datos.getIdCategoriaServicio() != null &&
            !categoriaRepository.existsById(datos.getIdCategoriaServicio())
        ) {
            throw new BusinessException(
                "La categoría seleccionada no existe"
            );
        }

        if (
            datos.getIdServicio() != null &&
            !servicioRepository.existsById(datos.getIdServicio())
        ) {
            throw new BusinessException(
                "El servicio seleccionado no existe"
            );
        }

        if (
            datos.getIdEmpleado() != null &&
            !empleadoRepository.existsById(datos.getIdEmpleado())
        ) {
            throw new BusinessException(
                "La empleada seleccionada no existe"
            );
        }

        if (
            !datos.getMetrica().esServicio() &&
            (
                datos.getIdCategoriaServicio() != null ||
                datos.getIdServicio() != null
            )
        ) {
            throw new BusinessException(
                "Los filtros de categoría y servicio requieren " +
                "la métrica SERVICIOS_SOLICITADOS"
            );
        }


//========================================
//Validar filtro de empleada
//========================================

if (datos.getIdEmpleado() != null) {

    boolean permiteEmpleado =
        DIMENSIONES_PERMITIDAS.get(datos.getMetrica())
            .contains(DimensionEstadisticaEnums.EMPLEADO);

    if (!permiteEmpleado) {

        throw new BusinessException(
            "La métrica seleccionada no permite filtrar por empleada"
        );
    }
}

    }

    private void validarIdentificador(Long id) {

        if (id != null && id <= 0) {
            throw new BusinessException(
                "Los identificadores de filtros deben ser positivos"
            );
        }
    }

    //========================================
    //Aplicar datos
    //========================================
    private void aplicarDatos(
        EstadisticaPersonalizadaEntity entidad,
        GuardarEstadisticaPersonalizadaDTO datos
    ) {

        entidad.setNombre(datos.getNombre().trim());
        entidad.setDescripcion(datos.getDescripcion());
        entidad.setMetrica(datos.getMetrica());
        entidad.setDimension(datos.getDimension());
        entidad.setTipoGrafico(datos.getTipoGrafico());

        entidad.setIdCategoriaServicio(datos.getIdCategoriaServicio());
        entidad.setIdServicio(datos.getIdServicio());
        entidad.setIdEmpleado(datos.getIdEmpleado());
    }

    //========================================
    //Convertir a DTO
    //========================================
    private ObtenerEstadisticaPersonalizadaDTO convertirDTO(
        EstadisticaPersonalizadaEntity entidad
    ) {

        ObtenerEstadisticaPersonalizadaDTO dto =
            new ObtenerEstadisticaPersonalizadaDTO();

        dto.setId(entidad.getId());
        dto.setNombre(entidad.getNombre());
        dto.setDescripcion(entidad.getDescripcion());
        dto.setMetrica(entidad.getMetrica());
        dto.setDimension(entidad.getDimension());
        dto.setTipoGrafico(entidad.getTipoGrafico());

        dto.setIdCategoriaServicio(entidad.getIdCategoriaServicio());
        dto.setIdServicio(entidad.getIdServicio());
        dto.setIdEmpleado(entidad.getIdEmpleado());

        dto.setActivo(entidad.getActivo());
        dto.setFechaCreacion(entidad.getFechaCreacion());

        return dto;
    }

    @Override
    @Transactional 
    public int crearPredeterminadas() {
        
        List<PlantillaEstadistica> plantillas = List.of(

        //====================================
        //INDICADORES GENERALES
        //====================================

        new PlantillaEstadistica(
            "Total de turnos solicitados",
            TURNOS_SOLICITADOS, TOTAL, INDICADOR
        ),
        new PlantillaEstadistica(
            "Total de turnos finalizados",
            TURNOS_FINALIZADOS, TOTAL, INDICADOR
        ),
        new PlantillaEstadistica(
            "Total de turnos pendientes",
            TURNOS_PENDIENTES, TOTAL, INDICADOR
        ),
        new PlantillaEstadistica(
            "Total de turnos cancelados",
            TURNOS_CANCELADOS, TOTAL, INDICADOR
        ),
        new PlantillaEstadistica(
            "Total de ausencias",
            TURNOS_AUSENTES, TOTAL, INDICADOR
        ),
        new PlantillaEstadistica(
            "Total de servicios solicitados",
            SERVICIOS_SOLICITADOS, TOTAL, INDICADOR
        ),
        new PlantillaEstadistica(
            "Total de servicios realizados",
            SERVICIOS_FINALIZADOS, TOTAL, INDICADOR
        ),

        //====================================
        //AGENDA Y DEMANDA
        //====================================

        new PlantillaEstadistica(
            "Turnos solicitados por día de semana",
            TURNOS_SOLICITADOS, DIA_SEMANA, BARRAS
        ),
        new PlantillaEstadistica(
            "Horarios más solicitados",
            TURNOS_SOLICITADOS, HORA, BARRAS
        ),
        new PlantillaEstadistica(
            "Evolución diaria de turnos",
            TURNOS_SOLICITADOS, FECHA, LINEAS
        ),
        new PlantillaEstadistica(
            "Evolución semanal de turnos",
            TURNOS_SOLICITADOS, SEMANA, LINEAS
        ),
        new PlantillaEstadistica(
            "Evolución mensual de turnos",
            TURNOS_SOLICITADOS, MES, LINEAS
        ),
        new PlantillaEstadistica(
            "Días en que se registran más reservas",
            TURNOS_REGISTRADOS, DIA_SEMANA, BARRAS
        ),
        new PlantillaEstadistica(
            "Horas en que se registran más reservas",
            TURNOS_REGISTRADOS, HORA, BARRAS
        ),
        new PlantillaEstadistica(
            "Distribución de turnos por estado",
            TURNOS_SOLICITADOS, ESTADO_TURNO, DONA
        ),

        //====================================
        //TURNOS FINALIZADOS
        //====================================

        new PlantillaEstadistica(
            "Turnos finalizados por empleada",
            TURNOS_FINALIZADOS, EMPLEADO, BARRAS
        ),
        new PlantillaEstadistica(
            "Turnos finalizados por día de semana",
            TURNOS_FINALIZADOS, DIA_SEMANA, BARRAS
        ),
        new PlantillaEstadistica(
            "Evolución mensual de turnos finalizados",
            TURNOS_FINALIZADOS, MES, LINEAS
        ),

        //====================================
        //CANCELACIONES Y AUSENCIAS
        //====================================

        new PlantillaEstadistica(
            "Cancelaciones por día de semana",
            TURNOS_CANCELADOS, DIA_SEMANA, BARRAS
        ),
        new PlantillaEstadistica(
            "Evolución mensual de cancelaciones",
            TURNOS_CANCELADOS, MES, LINEAS
        ),
        new PlantillaEstadistica(
            "Cancelaciones por empleada asignada",
            TURNOS_CANCELADOS, EMPLEADO, BARRAS
        ),
        new PlantillaEstadistica(
            "Ausencias por día de semana",
            TURNOS_AUSENTES, DIA_SEMANA, BARRAS
        ),
        new PlantillaEstadistica(
            "Ausencias por empleada asignada",
            TURNOS_AUSENTES, EMPLEADO, BARRAS
        ),
        new PlantillaEstadistica(
            "Evolución mensual de ausencias",
            TURNOS_AUSENTES, MES, LINEAS
        ),
        new PlantillaEstadistica(
            "Rechazos por empleada",
            TURNOS_RECHAZADOS, EMPLEADO, BARRAS
        ),
        new PlantillaEstadistica(
            "Turnos actualmente reprogramados por mes",
            TURNOS_REPROGRAMADOS, MES, LINEAS
        ),

        //====================================
        //CLIENTAS
        //====================================

        new PlantillaEstadistica(
            "Clientas con más turnos solicitados",
            TURNOS_SOLICITADOS, CLIENTE, BARRAS
        ),
        new PlantillaEstadistica(
            "Clientas con más turnos realizados",
            TURNOS_FINALIZADOS, CLIENTE, BARRAS
        ),
        new PlantillaEstadistica(
            "Clientas con más servicios solicitados",
            SERVICIOS_SOLICITADOS, CLIENTE, BARRAS
        ),
        new PlantillaEstadistica(
            "Clientas con más servicios realizados",
            SERVICIOS_FINALIZADOS, CLIENTE, BARRAS
        ),

        //====================================
        //SERVICIOS Y CATEGORÍAS
        //====================================

        new PlantillaEstadistica(
            "Servicios más solicitados",
            SERVICIOS_SOLICITADOS, SERVICIO, BARRAS
        ),
        new PlantillaEstadistica(
            "Participación de categorías de servicios",
            SERVICIOS_SOLICITADOS, CATEGORIA_SERVICIO, DONA
        ),
        new PlantillaEstadistica(
            "Servicios solicitados por día de semana",
            SERVICIOS_SOLICITADOS, DIA_SEMANA, BARRAS
        ),
        new PlantillaEstadistica(
            "Horarios con más servicios solicitados",
            SERVICIOS_SOLICITADOS, HORA, BARRAS
        ),
        new PlantillaEstadistica(
            "Evolución semanal de servicios solicitados",
            SERVICIOS_SOLICITADOS, SEMANA, LINEAS
        ),
        new PlantillaEstadistica(
            "Evolución mensual de servicios solicitados",
            SERVICIOS_SOLICITADOS, MES, LINEAS
        ),
        new PlantillaEstadistica(
            "Servicios más realizados",
            SERVICIOS_FINALIZADOS, SERVICIO, BARRAS
        ),
        new PlantillaEstadistica(
            "Categorías con más servicios realizados",
            SERVICIOS_FINALIZADOS, CATEGORIA_SERVICIO, DONA
        ),
        new PlantillaEstadistica(
            "Servicios realizados por empleada",
            SERVICIOS_FINALIZADOS, EMPLEADO, BARRAS
        ),
        new PlantillaEstadistica(
            "Servicios realizados por día de semana",
            SERVICIOS_FINALIZADOS, DIA_SEMANA, BARRAS
        ),

        //====================================
        //SERVICIOS SEGÚN ESTADO
        //====================================

        new PlantillaEstadistica(
            "Servicios agrupados por estado del turno",
            SERVICIOS_SOLICITADOS, ESTADO_TURNO, DONA
        ),
        new PlantillaEstadistica(
            "Servicios pendientes por categoría",
            SERVICIOS_PENDIENTES, CATEGORIA_SERVICIO, BARRAS
        ),
        new PlantillaEstadistica(
            "Servicios confirmados por empleada",
            SERVICIOS_CONFIRMADOS, EMPLEADO, BARRAS
        ),
        new PlantillaEstadistica(
            "Servicios actualmente en curso",
            SERVICIOS_EN_CURSO, SERVICIO, BARRAS
        ),
        new PlantillaEstadistica(
            "Servicios incluidos en turnos cancelados",
            SERVICIOS_CANCELADOS, SERVICIO, BARRAS
        ),
        new PlantillaEstadistica(
            "Servicios afectados por ausencias",
            SERVICIOS_AUSENTES, SERVICIO, BARRAS
        ),
        new PlantillaEstadistica(
            "Servicios afectados por rechazos",
            SERVICIOS_RECHAZADOS, SERVICIO, BARRAS
        ),
        new PlantillaEstadistica(
            "Servicios en turnos reprogramados",
            SERVICIOS_REPROGRAMADOS, SERVICIO, BARRAS
        ),

//========================================
//TIENDA
//========================================

new PlantillaEstadistica(
    "Total de compras pagadas",
    COMPRAS_PAGADAS, TOTAL, INDICADOR
),
new PlantillaEstadistica(
    "Compras pagadas por mes",
    COMPRAS_PAGADAS, MES, LINEAS
),
new PlantillaEstadistica(
    "Compras pagadas por clienta",
    COMPRAS_PAGADAS, CLIENTE, BARRAS
),
new PlantillaEstadistica(
    "Unidades vendidas por producto",
    UNIDADES_VENDIDAS, PRODUCTO, BARRAS
),
new PlantillaEstadistica(
    "Evolución mensual de unidades vendidas",
    UNIDADES_VENDIDAS, MES, LINEAS
),
new PlantillaEstadistica(
    "Facturación bruta de productos",
    FACTURACION_TIENDA, TOTAL, INDICADOR
),
new PlantillaEstadistica(
    "Facturación por producto",
    FACTURACION_TIENDA, PRODUCTO, BARRAS
),
new PlantillaEstadistica(
    "Facturación de tienda por mes",
    FACTURACION_TIENDA, MES, LINEAS
),
new PlantillaEstadistica(
    "Importe promedio por compra",
    TICKET_PROMEDIO_TIENDA, TOTAL, INDICADOR
),
new PlantillaEstadistica(
    "Importe promedio por compra mensual",
    TICKET_PROMEDIO_TIENDA, MES, LINEAS
),
new PlantillaEstadistica(
    "Stock actual por producto",
    STOCK_ACTUAL, PRODUCTO, BARRAS
),
new PlantillaEstadistica(
    "Total de unidades en inventario",
    STOCK_ACTUAL, TOTAL, INDICADOR
),
new PlantillaEstadistica(
    "Productos agotados",
    PRODUCTOS_SIN_STOCK, PRODUCTO, BARRAS
),
new PlantillaEstadistica(
    "Productos sin ventas en el período",
    PRODUCTOS_SIN_VENTAS, PRODUCTO, BARRAS
),

//========================================
//FINANZAS
//========================================

new PlantillaEstadistica(
    "Ingresos financieros confirmados",
    INGRESOS_CONFIRMADOS, TOTAL, INDICADOR
),
new PlantillaEstadistica(
    "Ingresos confirmados por mes",
    INGRESOS_CONFIRMADOS, MES, LINEAS
),
new PlantillaEstadistica(
    "Ingresos por método de pago",
    INGRESOS_CONFIRMADOS, METODO_PAGO, DONA
),
new PlantillaEstadistica(
    "Egresos financieros confirmados",
    EGRESOS_CONFIRMADOS, TOTAL, INDICADOR
),
new PlantillaEstadistica(
    "Egresos confirmados por mes",
    EGRESOS_CONFIRMADOS, MES, LINEAS
),
new PlantillaEstadistica(
    "Gastos por tipo de gasto",
    EGRESOS_CONFIRMADOS, TIPO_GASTO, DONA
),
new PlantillaEstadistica(
    "Resultado financiero neto",
    RESULTADO_FINANCIERO, TOTAL, INDICADOR
),
new PlantillaEstadistica(
    "Evolución del resultado financiero neto",
    RESULTADO_FINANCIERO, MES, LINEAS
),

//========================================
//CLIENTAS
//========================================

new PlantillaEstadistica(
    "Cantidad de clientas diferentes atendidas",
    CLIENTAS_UNICAS_ATENDIDAS, TOTAL, INDICADOR
),
new PlantillaEstadistica(
    "Clientas con al menos dos visitas en el período",
    CLIENTAS_RECURRENTES, CLIENTE, BARRAS
),
new PlantillaEstadistica(
    "Total de clientas recurrentes",
    CLIENTAS_RECURRENTES, TOTAL, INDICADOR
),
new PlantillaEstadistica(
    "Clientas en su primera visita finalizada",
    CLIENTAS_PRIMERA_VISITA, MES, LINEAS
),

//========================================
//EMPLEADAS Y PRODUCTIVIDAD
//========================================

new PlantillaEstadistica(
    "Empleadas con turnos finalizados",
    EMPLEADAS_CON_TURNOS_FINALIZADOS,
    EMPLEADO, BARRAS
),
new PlantillaEstadistica(
    "Minutos de turnos finalizados por empleada",
    MINUTOS_TURNOS_FINALIZADOS,
    EMPLEADO, BARRAS
),
new PlantillaEstadistica(
    "Evolución de minutos de turnos finalizados",
    MINUTOS_TURNOS_FINALIZADOS,
    MES, LINEAS
),
new PlantillaEstadistica(
    "Minutos programados por empleada",
    MINUTOS_TURNOS_PROGRAMADOS,
    EMPLEADO, BARRAS
),

//========================================
//TRATAMIENTOS
//========================================

new PlantillaEstadistica(
    "Tratamientos registrados por empleada",
    TRATAMIENTOS_REGISTRADOS,
    EMPLEADO, BARRAS
),
new PlantillaEstadistica(
    "Tratamientos registrados por mes",
    TRATAMIENTOS_REGISTRADOS,
    MES, LINEAS
),
new PlantillaEstadistica(
    "Minutos reales de tratamientos por empleada",
    MINUTOS_REALES_TRATAMIENTOS,
    EMPLEADO, BARRAS
),

//========================================
//REPROGRAMACIONES
//========================================

new PlantillaEstadistica(
    "Propuestas de reprogramación registradas",
    REPROGRAMACIONES_SOLICITADAS,
    MES, LINEAS
),
new PlantillaEstadistica(
    "Reprogramaciones según su estado actual",
    REPROGRAMACIONES_SOLICITADAS,
    ESTADO_REPROGRAMACION, DONA
),
new PlantillaEstadistica(
    "Reprogramaciones aceptadas por mes de solicitud",
    REPROGRAMACIONES_ACEPTADAS,
    MES, LINEAS
),
new PlantillaEstadistica(
    "Reprogramaciones rechazadas por mes de solicitud",
    REPROGRAMACIONES_RECHAZADAS,
    MES, LINEAS
),

//========================================
//RECORDATORIOS
//========================================

new PlantillaEstadistica(
    "Recordatorios programados por medio",
    RECORDATORIOS_PROGRAMADOS,
    MEDIO_RECORDATORIO, DONA
),
new PlantillaEstadistica(
    "Recordatorios marcados enviados por mes",
    RECORDATORIOS_MARCADOS_ENVIADOS,
    MES, LINEAS
),
new PlantillaEstadistica(
    "Recordatorios pendientes por medio",
    RECORDATORIOS_PENDIENTES,
    MEDIO_RECORDATORIO, BARRAS
),
new PlantillaEstadistica(
    "Intentos de envío por medio",
    INTENTOS_RECORDATORIOS,
    MEDIO_RECORDATORIO, BARRAS
),

//========================================
//INDICADORES DE CALIDAD
//========================================

new PlantillaEstadistica(
    "Tasa general de cancelaciones",
    TASA_CANCELACION,
    TOTAL, INDICADOR
),
new PlantillaEstadistica(
    "Tasa de cancelaciones por empleada asignada",
    TASA_CANCELACION,
    EMPLEADO, BARRAS
),
new PlantillaEstadistica(
    "Tasa general de ausencias",
    TASA_AUSENCIAS,
    TOTAL, INDICADOR
),
new PlantillaEstadistica(
    "Tasa de ausencias por día de semana",
    TASA_AUSENCIAS,
    DIA_SEMANA, BARRAS
),
new PlantillaEstadistica(
    "Tasa general de finalización",
    TASA_FINALIZACION,
    TOTAL, INDICADOR
),
new PlantillaEstadistica(
    "Tasa de finalización por empleada",
    TASA_FINALIZACION,
    EMPLEADO, BARRAS
),
new PlantillaEstadistica(
    "Horas de anticipación promedio al reservar",
    ANTICIPACION_PROMEDIO_HORAS,
    TOTAL, INDICADOR
),
new PlantillaEstadistica(
    "Anticipación promedio por mes del turno",
    ANTICIPACION_PROMEDIO_HORAS,
    MES, LINEAS
)

    );

    int creadas = 0;

    for (PlantillaEstadistica plantilla : plantillas) {

        if (
            estadisticaRepository.existsByNombreIgnoreCase(
                plantilla.nombre()
            )
        ) {
            continue;
        }

        GuardarEstadisticaPersonalizadaDTO datos =
            new GuardarEstadisticaPersonalizadaDTO();

        datos.setNombre(plantilla.nombre());

        datos.setDescripcion(
            "Estadística prediseñada de BeautyManager. " +
            "Podés personalizar sus filtros y visualización."
        );

        datos.setMetrica(plantilla.metrica());
        datos.setDimension(plantilla.dimension());
        datos.setTipoGrafico(plantilla.tipoGrafico());

        crear(datos);

        creadas++;
    }

    return creadas;
}

//========================================
//Definición de plantilla interna
//========================================

private record PlantillaEstadistica(
    String nombre,
    MetricaEstadisticaEnums metrica,
    DimensionEstadisticaEnums dimension,
    TipoGraficoEstadisticaEnums tipoGrafico
) {
    }


    //========================================
    //Datos de estadística para auditoría
    //========================================

    private Map<String, Object> datosAuditoria(
        EstadisticaPersonalizadaEntity entidad
    ) {

        Map<String, Object> valores =
            new LinkedHashMap<>();

        valores.put(
            "nombre",
            entidad.getNombre()
        );

        valores.put(
            "descripcion",
            entidad.getDescripcion()
        );

        valores.put(
            "metrica",
            entidad.getMetrica()
        );

        valores.put(
            "dimension",
            entidad.getDimension()
        );

        valores.put(
            "tipoGrafico",
            entidad.getTipoGrafico()
        );

        valores.put(
            "idCategoriaServicio",
            entidad.getIdCategoriaServicio()
        );

        valores.put(
            "idServicio",
            entidad.getIdServicio()
        );

        valores.put(
            "idEmpleado",
            entidad.getIdEmpleado()
        );

        valores.put(
            "activo",
            entidad.getActivo()
        );

        return valores;
    }

}
