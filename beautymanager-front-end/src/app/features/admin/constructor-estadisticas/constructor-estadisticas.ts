import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { BaseChartDirective } from 'ng2-charts';
import { ResultadoEstadisticaPersonalizada } from '../../../core/models/resultado-estadistica-personalizada';
import { ObtenerEstadisticaPersonalizada } from '../../../core/models/obtener-estadistica-personalizada';
import { GuardarEstadisticaPersonalizada } from '../../../core/models/guardar-estadistica-personalizada';
import { DimensionEstadisticaPersonalizada } from '../../../core/enums/dimensionEstadisticaPersonalizada';
import { ObtenerServicio } from '../../../core/models/obtener-servicio';
import { EstadisticasPersonalizadasService } from '../../../core/services/estadisticas-personalizadas';
import { MetricaEstadisticaPersonalizada } from '../../../core/enums/metricaEstadisticaPersonalizada';
import { TipoGraficoEstadistica } from '../../../core/enums/tipoGraficoEstadistica';
import { EmpleadoService } from '../../../core/services/empleado';
import { ServicioService } from '../../../core/services/servicio';
import { CategoriaServicioService } from '../../../core/services/categoria-servicio';
import { ChartData, ChartOptions } from 'chart.js';
import { CatalogoEstadisticasPersonalizadas } from '../../../core/models/catalogo-estadisticas-personalizadas';
import { ObtenerCategoriaServicio } from '../../../core/models/obtener-categoria-servicio';
import { Empleado } from '../../../core/models/empleado';
import { forkJoin, map } from 'rxjs';

@Component({
  selector: 'app-constructor-estadisticas',
  standalone: true,
  imports: [CommonModule, FormsModule, MatIconModule, BaseChartDirective],
  templateUrl: './constructor-estadisticas.html',
  styleUrl: './constructor-estadisticas.css',
})
export class ConstructorEstadisticas implements OnInit {

  readonly Metrica = MetricaEstadisticaPersonalizada;
  readonly Dimension = DimensionEstadisticaPersonalizada;
  readonly TipoGrafico = TipoGraficoEstadistica;

  catalogo: CatalogoEstadisticasPersonalizadas = {};

  estadisticasGuardadas: ObtenerEstadisticaPersonalizada[] = [];

  categorias: ObtenerCategoriaServicio[] = [];
  servicios: ObtenerServicio[] = [];
  empleados: Empleado[] = [];

  cargando = false;
  guardando = false;
  ejecutando = false;

  error = '';
  mensajeExito = '';

  mostrarFormulario = false;

  idEditando: number | null = null;

  estadisticaSeleccionada: ObtenerEstadisticaPersonalizada | null = null;
  resultado: ResultadoEstadisticaPersonalizada | null = null;

compararPeriodoAnterior = false;


busquedaEstadisticas = '';

filtroArea:
  'TODAS' | 'TURNOS' | 'SERVICIOS' |
  'TIENDA' | 'FINANZAS' | 'CLIENTAS' |
  'EMPLEADAS' | 'OPERACIONES' = 'TODAS';

get estadisticasFiltradas(): ObtenerEstadisticaPersonalizada[] {

  const busqueda =
    this.busquedaEstadisticas.trim().toLowerCase();

  return this.estadisticasGuardadas.filter(estadistica => {

    const nombre = estadistica.nombre.toLowerCase();

    const metrica = estadistica.metrica;

    const coincideBusqueda =
      !busqueda ||
      nombre.includes(busqueda) ||
      this.nombresMetricas[metrica]
        .toLowerCase()
        .includes(busqueda);

    if (!coincideBusqueda) {
      return false;
    }

    if (this.filtroArea === 'TODAS') {
      return true;
    }

    const area = metrica.startsWith('SERVICIOS_')
      ? 'SERVICIOS'
      : metrica.startsWith('TURNOS_') ||
        metrica.startsWith('TASA_') ||
        metrica ===
          MetricaEstadisticaPersonalizada.ANTICIPACION_PROMEDIO_HORAS
        ? 'TURNOS'
      : metrica.startsWith('COMPRAS_') ||
        metrica.startsWith('UNIDADES_') ||
        metrica.startsWith('FACTURACION_') ||
        metrica.startsWith('TICKET_') ||
        metrica.startsWith('STOCK_') ||
        metrica.startsWith('PRODUCTOS_')
        ? 'TIENDA'
      : metrica.startsWith('INGRESOS_') ||
        metrica.startsWith('EGRESOS_') ||
        metrica.startsWith('RESULTADO_')
        ? 'FINANZAS'
      : metrica.startsWith('CLIENTAS_')
        ? 'CLIENTAS'
      : metrica.startsWith('EMPLEADAS_') ||
        metrica.startsWith('MINUTOS_TURNOS_')
        ? 'EMPLEADAS'
      : 'OPERACIONES';

    return area === this.filtroArea;
  });
}


  //========================================
  //Paginación de estadísticas guardadas
  //========================================

  readonly estadisticasPorPagina = 10;

  paginaActual = 1;

  get totalPaginas(): number {

    return Math.max(
      1,
      Math.ceil(
        this.estadisticasFiltradas.length /
        this.estadisticasPorPagina
      )
    );
  }

  get paginaVisible(): number {

    return Math.min(
      Math.max(this.paginaActual, 1),
      this.totalPaginas
    );
  }

  get estadisticasPaginadas():
    ObtenerEstadisticaPersonalizada[] {

    const inicio =
      (this.paginaVisible - 1) *
      this.estadisticasPorPagina;

    return this.estadisticasFiltradas.slice(
      inicio,
      inicio + this.estadisticasPorPagina
    );
  }

  get inicioListado(): number {

    if (this.estadisticasFiltradas.length === 0) {
      return 0;
    }

    return (
      (this.paginaVisible - 1) *
      this.estadisticasPorPagina
    ) + 1;
  }

  get finListado(): number {

    return Math.min(
      this.paginaVisible * this.estadisticasPorPagina,
      this.estadisticasFiltradas.length
    );
  }

  cambiarPagina(pagina: number): void {

    this.paginaActual = Math.max(
      1,
      Math.min(pagina, this.totalPaginas)
    );
  }



resultadoAnterior: ResultadoEstadisticaPersonalizada | null = null;

  fechaInicio = '';
  fechaFin = '';

  formulario: GuardarEstadisticaPersonalizada =
    this.nuevoFormulario();

  readonly nombresMetricas:
  Record<MetricaEstadisticaPersonalizada, string> = {

  TURNOS_REGISTRADOS: 'Reservas registradas',
  TURNOS_SOLICITADOS: 'Turnos solicitados',
  TURNOS_PENDIENTES: 'Turnos pendientes',
  TURNOS_CONFIRMADOS: 'Turnos confirmados',
  TURNOS_EN_CURSO: 'Turnos en curso',
  TURNOS_FINALIZADOS: 'Turnos finalizados',
  TURNOS_CANCELADOS: 'Turnos cancelados',
  TURNOS_AUSENTES: 'Turnos con ausencia',
  TURNOS_RECHAZADOS: 'Turnos rechazados',
  TURNOS_REPROGRAMADOS: 'Turnos actualmente reprogramados',

  SERVICIOS_REGISTRADOS: 'Servicios incluidos en reservas creadas',
  SERVICIOS_SOLICITADOS: 'Servicios solicitados',
  SERVICIOS_PENDIENTES: 'Servicios en turnos pendientes',
  SERVICIOS_CONFIRMADOS: 'Servicios en turnos confirmados',
  SERVICIOS_EN_CURSO: 'Servicios en curso',
  SERVICIOS_FINALIZADOS: 'Servicios realizados',
  SERVICIOS_CANCELADOS: 'Servicios en turnos cancelados',
  SERVICIOS_AUSENTES: 'Servicios en turnos con ausencia',
  SERVICIOS_RECHAZADOS: 'Servicios en turnos rechazados',
  SERVICIOS_REPROGRAMADOS: 'Servicios en turnos reprogramados',


COMPRAS_PAGADAS: 'Compras pagadas',
UNIDADES_VENDIDAS: 'Unidades de productos vendidas',
FACTURACION_TIENDA: 'Facturación bruta de la tienda',
TICKET_PROMEDIO_TIENDA: 'Importe promedio por compra',
STOCK_ACTUAL: 'Unidades en stock actualmente',
PRODUCTOS_SIN_STOCK: 'Productos sin stock',
PRODUCTOS_SIN_VENTAS: 'Productos sin ventas en el período',

INGRESOS_CONFIRMADOS: 'Ingresos financieros confirmados',
EGRESOS_CONFIRMADOS: 'Egresos financieros confirmados',
RESULTADO_FINANCIERO: 'Resultado financiero neto',

CLIENTAS_UNICAS_ATENDIDAS: 'Clientas diferentes atendidas',
CLIENTAS_RECURRENTES: 'Clientas con dos o más visitas en el período',
CLIENTAS_PRIMERA_VISITA: 'Clientas en su primera visita finalizada',

EMPLEADAS_CON_TURNOS_FINALIZADOS:
  'Empleadas con turnos finalizados',

MINUTOS_TURNOS_FINALIZADOS:
  'Minutos de turnos finalizados',

MINUTOS_TURNOS_PROGRAMADOS:
  'Minutos de turnos no cancelados ni rechazados',

TRATAMIENTOS_REGISTRADOS: 'Tratamientos registrados',
MINUTOS_REALES_TRATAMIENTOS:
  'Minutos reales registrados en tratamientos',

REPROGRAMACIONES_SOLICITADAS:
  'Propuestas de reprogramación registradas',

REPROGRAMACIONES_ACEPTADAS:
  'Propuestas de reprogramación aceptadas',

REPROGRAMACIONES_RECHAZADAS:
  'Propuestas de reprogramación rechazadas',

RECORDATORIOS_PROGRAMADOS:
  'Recordatorios programados por fecha prevista',

RECORDATORIOS_MARCADOS_ENVIADOS:
  'Recordatorios marcados como enviados',

RECORDATORIOS_PENDIENTES:
  'Recordatorios todavía no marcados como enviados',

INTENTOS_RECORDATORIOS:
  'Intentos de envío registrados',

TASA_CANCELACION: 'Porcentaje de turnos cancelados',
TASA_AUSENCIAS: 'Porcentaje de ausencias',
TASA_FINALIZACION: 'Porcentaje de turnos finalizados',

ANTICIPACION_PROMEDIO_HORAS:
  'Anticipación promedio de las reservas (horas)'

};

  
readonly nombresDimensiones:
  Record<DimensionEstadisticaPersonalizada, string> = {

  TOTAL: 'Total general',

  FECHA: 'Fecha',
  DIA_SEMANA: 'Día de la semana',
  HORA: 'Hora del día',
  SEMANA: 'Semana',
  MES: 'Mes',
  ANIO: 'Año',

  CATEGORIA_SERVICIO: 'Categoría de servicio',
  SERVICIO: 'Servicio',

  EMPLEADO: 'Empleada',
  CLIENTE: 'Clienta',

  ESTADO_TURNO: 'Estado del turno',


ESTADO_COMPRA: 'Estado de la compra',

PRODUCTO: 'Producto',
ESTADO_PRODUCTO: 'Estado del producto',
TIPO_GASTO: 'Tipo de gasto',
METODO_PAGO: 'Método de pago',
ESTADO_REPROGRAMACION: 'Estado de la reprogramación',
MEDIO_RECORDATORIO: 'Medio del recordatorio'

};


  readonly nombresGraficos:
    Record<TipoGraficoEstadistica, string> = {

    INDICADOR: 'Indicador numérico',
    BARRAS: 'Gráfico de barras',
    LINEAS: 'Gráfico de líneas',
    DONA: 'Gráfico circular',
    TABLA: 'Tabla de datos'
  };

  datosBarras: ChartData<'bar'> = {
    labels: [],
    datasets: []
  };

  datosLineas: ChartData<'line'> = {
    labels: [],
    datasets: []
  };

  datosDona: ChartData<'doughnut'> = {
    labels: [],
    datasets: []
  };

  opcionesBarras: ChartOptions<'bar'> = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: false }
    },
    scales: {
      y: {
        beginAtZero: true,
        ticks: {
          precision: 0
        }
      }
    }
  };

  opcionesLineas: ChartOptions<'line'> = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: false }
    },
    scales: {
      y: {
        beginAtZero: true,
        ticks: {
          precision: 0
        }
      }
    }
  };

  opcionesDona: ChartOptions<'doughnut'> = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        display: true,
        position: 'bottom'
      }
    }
  };

  constructor(
    private estadisticasService: EstadisticasPersonalizadasService,
    private categoriaService: CategoriaServicioService,
    private servicioService: ServicioService,
    private empleadoService: EmpleadoService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {

    this.inicializarFechas();

    this.cargarCatalogo();
    this.cargarEstadisticas();
    this.cargarOpcionesFiltros();
  }

  //========================================
  //Formulario inicial
  //========================================

  private nuevoFormulario(): GuardarEstadisticaPersonalizada {

    return {
      nombre: '',
      descripcion: '',
      metrica: MetricaEstadisticaPersonalizada.SERVICIOS_SOLICITADOS,
      dimension: DimensionEstadisticaPersonalizada.SERVICIO,
      tipoGrafico: TipoGraficoEstadistica.BARRAS,
      idCategoriaServicio: null,
      idServicio: null,
      idEmpleado: null
    };
  }

  //========================================
  //Fechas
  //========================================

  private inicializarFechas(): void {

    const hoy = new Date();

    const inicio = new Date(
      hoy.getFullYear(),
      hoy.getMonth(),
      1
    );

    const fin = new Date(
      hoy.getFullYear(),
      hoy.getMonth() + 1,
      0
    );

    this.fechaInicio = this.formatearFecha(inicio);
    this.fechaFin = this.formatearFecha(fin);
  }

  private formatearFecha(fecha: Date): string {

    const anio = fecha.getFullYear();

    const mes = String(
      fecha.getMonth() + 1
    ).padStart(2, '0');

    const dia = String(
      fecha.getDate()
    ).padStart(2, '0');

    return `${anio}-${mes}-${dia}`;
  }

  //========================================
  //Cargar catálogo
  //========================================

  cargarCatalogo(): void {

    this.estadisticasService.obtenerCatalogo().subscribe({

      next: (respuesta) => {
        this.catalogo = respuesta;
        this.cdr.detectChanges();
      },

      error: (error) => {
        console.error('Error al cargar catálogo:', error);

        this.error =
          'No se pudo cargar el catálogo de estadísticas.';

        this.cdr.detectChanges();
      }
    });
  }

  //========================================
  //Cargar estadísticas guardadas
  //========================================

  cargarEstadisticas(): void {

    this.cargando = true;

    this.estadisticasService.listar().subscribe({

      next: (respuesta) => {

        this.estadisticasGuardadas = respuesta;
        this.cargando = false;

        if (this.estadisticaSeleccionada) {

          this.estadisticaSeleccionada =
            respuesta.find(
              estadistica =>
                estadistica.id ===
                this.estadisticaSeleccionada?.id
            ) ?? null;
        }

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Error al listar estadísticas:', error);

        this.cargando = false;

        this.error =
          'No se pudieron cargar las estadísticas guardadas.';

        this.cdr.detectChanges();
      }
    });
  }

  //========================================
  //Cargar filtros disponibles
  //========================================

  cargarOpcionesFiltros(): void {

    this.categoriaService.listarActivas().subscribe({

      next: (respuesta) => {
        this.categorias = respuesta;
        this.cdr.detectChanges();
      },

      error: (error) => {
        console.error('Error al cargar categorías:', error);
      }
    });

    this.servicioService.listarActivos().subscribe({

      next: (respuesta) => {
        this.servicios = respuesta;
        this.cdr.detectChanges();
      },

      error: (error) => {
        console.error('Error al cargar servicios:', error);
      }
    });

    this.empleadoService.listarTodos().subscribe({

      next: (respuesta) => {
        this.empleados = respuesta;
        this.cdr.detectChanges();
      },

      error: (error) => {
        console.error('Error al cargar empleadas:', error);
      }
    });
  }

  //========================================
  //Opciones de métricas y dimensiones
  //========================================

  get metricasDisponibles():
    MetricaEstadisticaPersonalizada[] {

    return Object.values(
      MetricaEstadisticaPersonalizada
    ).filter(metrica =>
      this.catalogo[metrica] !== undefined
    );
  }

  get dimensionesDisponibles():
    DimensionEstadisticaPersonalizada[] {

    return this.catalogo[this.formulario.metrica] ?? [];
  }

  get graficosDisponibles(): TipoGraficoEstadistica[] {

    if (
      this.formulario.dimension ===
      DimensionEstadisticaPersonalizada.TOTAL
    ) {

      return [
        TipoGraficoEstadistica.INDICADOR,
        TipoGraficoEstadistica.TABLA
      ];
    }

    const graficos = [
      TipoGraficoEstadistica.BARRAS,
      TipoGraficoEstadistica.DONA,
      TipoGraficoEstadistica.TABLA
    ];

    if (
      this.formulario.dimension === DimensionEstadisticaPersonalizada.FECHA ||
  this.formulario.dimension === DimensionEstadisticaPersonalizada.DIA_SEMANA ||
  this.formulario.dimension === DimensionEstadisticaPersonalizada.HORA ||
  this.formulario.dimension === DimensionEstadisticaPersonalizada.SEMANA ||
  this.formulario.dimension === DimensionEstadisticaPersonalizada.MES ||
  this.formulario.dimension === DimensionEstadisticaPersonalizada.ANIO
    ) {

      graficos.splice(
        1,
        0,
        TipoGraficoEstadistica.LINEAS
      );
    }

    return graficos;
  }
  
get permiteFiltroServicio(): boolean {

  return this.formulario.metrica.startsWith('SERVICIOS_');
}

get permiteFiltroEmpleado(): boolean {

  return this.dimensionesDisponibles.includes(
    DimensionEstadisticaPersonalizada.EMPLEADO
  );
}


  get serviciosFiltrados(): ObtenerServicio[] {

    if (this.formulario.idCategoriaServicio === null) {
      return this.servicios;
    }

    return this.servicios.filter(
      servicio =>
        servicio.idCategoria ===
        this.formulario.idCategoriaServicio
    );
  }

  //========================================
  //Cambiar opciones
  //========================================

  alCambiarMetrica(): void {

    const dimensiones = this.dimensionesDisponibles;

    if (!dimensiones.includes(this.formulario.dimension)) {

      this.formulario.dimension =
        dimensiones[0] ??
        DimensionEstadisticaPersonalizada.TOTAL;
    }

    if (!this.permiteFiltroServicio) {

      this.formulario.idCategoriaServicio = null;
      this.formulario.idServicio = null;
    }


if (!this.permiteFiltroEmpleado) {
  this.formulario.idEmpleado = null;
}


    this.alCambiarDimension();
  }

  alCambiarDimension(): void {

    if (
      !this.graficosDisponibles.includes(
        this.formulario.tipoGrafico
      )
    ) {

      this.formulario.tipoGrafico =
        this.graficosDisponibles[0];
    }
  }

  alCambiarCategoria(): void {

    if (
      this.formulario.idServicio !== null &&
      !this.serviciosFiltrados.some(
        servicio =>
          servicio.id === this.formulario.idServicio
      )
    ) {

      this.formulario.idServicio = null;
    }
  }

  //========================================
  //Abrir formulario nuevo
  //========================================

  crearNueva(): void {

    this.idEditando = null;

    this.formulario = this.nuevoFormulario();

    this.mostrarFormulario = true;

    this.error = '';
    this.mensajeExito = '';
  }


crearRankingEmpleadas(): void {

  this.idEditando = null;

  this.formulario = {
    nombre: 'Empleadas más solicitadas',
    descripcion:
      'Cantidad de turnos solicitados por cada empleada.',
    metrica:
      MetricaEstadisticaPersonalizada.TURNOS_SOLICITADOS,
    dimension:
      DimensionEstadisticaPersonalizada.EMPLEADO,
    tipoGrafico:
      TipoGraficoEstadistica.BARRAS,
    idCategoriaServicio: null,
    idServicio: null,
    idEmpleado: null
  };

  this.mostrarFormulario = true;

  this.error = '';
  this.mensajeExito = '';
}


  //========================================
  //Editar una existente
  //========================================

  editar(
    estadistica: ObtenerEstadisticaPersonalizada
  ): void {

    this.idEditando = estadistica.id;

    this.formulario = {
      nombre: estadistica.nombre,
      descripcion: estadistica.descripcion ?? '',
      metrica: estadistica.metrica,
      dimension: estadistica.dimension,
      tipoGrafico: estadistica.tipoGrafico,
      idCategoriaServicio: estadistica.idCategoriaServicio,
      idServicio: estadistica.idServicio,
      idEmpleado: estadistica.idEmpleado
    };

    this.mostrarFormulario = true;

    this.error = '';
    this.mensajeExito = '';
  }

  cancelarEdicion(): void {

    if (this.guardando) {
      return;
    }

    this.mostrarFormulario = false;

    this.idEditando = null;

    this.error = '';

    this.cdr.detectChanges();
  }

  //========================================
  //Guardar
  //========================================

  guardar(): void {

    if (this.guardando) {
      return;
    }

    this.error = '';
    this.mensajeExito = '';

    if (!this.formulario.nombre.trim()) {

      this.error = 'Ingresá un nombre para la estadística.';
      return;
    }

    if (
      !this.dimensionesDisponibles.includes(
        this.formulario.dimension
      ) ||
      !this.graficosDisponibles.includes(
        this.formulario.tipoGrafico
      )
    ) {

      this.error =
        'Seleccioná una combinación válida de métrica, dimensión y gráfico.';

      return;
    }

    if (
      this.fechaInicio &&
      this.fechaFin &&
      this.fechaInicio > this.fechaFin
    ) {

      this.error =
        'La fecha de inicio no puede superar a la fecha de fin.';

      return;
    }

    this.guardando = true;

    const datos: GuardarEstadisticaPersonalizada = {
      ...this.formulario,
      nombre: this.formulario.nombre.trim()
    };

    const peticion = this.idEditando === null
      ? this.estadisticasService.crear(datos)
      : this.estadisticasService.actualizar(
          this.idEditando,
          datos
        );

    peticion.subscribe({

      next: (respuesta) => {

        this.guardando = false;

        this.mostrarFormulario = false;
        this.idEditando = null;

        this.mensajeExito =
          'La estadística se guardó correctamente.';

        this.cargarEstadisticas();

        
if (respuesta.activo) {
  this.visualizar(respuesta, true);
}


        this.cdr.detectChanges();
      },

      error: (error: HttpErrorResponse) => {

        this.guardando = false;
        this.error = this.obtenerMensajeError(error);

        this.cdr.detectChanges();
      }
    });
  }

  //========================================
  //Activar o desactivar
  //========================================

  cambiarEstado(
    estadistica: ObtenerEstadisticaPersonalizada
  ): void {

    if (this.guardando) {
      return;
    }

    this.guardando = true;

    this.error = '';
    this.mensajeExito = '';

    this.estadisticasService
      .cambiarEstado(
        estadistica.id,
        !estadistica.activo
      )
      .subscribe({

        next: () => {

          this.guardando = false;

          if (
            estadistica.activo &&
            this.estadisticaSeleccionada?.id ===
              estadistica.id
          ) {

            this.resultado = null;
          }

          this.mensajeExito =
            'El estado de la estadística se actualizó.';

          this.cargarEstadisticas();

          this.cdr.detectChanges();
        },

        error: (error: HttpErrorResponse) => {

          this.guardando = false;

          this.error = this.obtenerMensajeError(error);

          this.cdr.detectChanges();
        }
      });
  }

  //========================================
  //Visualizar estadística
  //========================================

  visualizar(
    estadistica: ObtenerEstadisticaPersonalizada, forzarApertura: boolean = false
  ): void {

    if (this.ejecutando) {
      return;
    }

    //Si ya está seleccionada, la ocultamos.
    if (
      !forzarApertura &&
      this.estadisticaSeleccionada?.id === estadistica.id
    ) {

      this.estadisticaSeleccionada = null;
      this.resultado = null;
      this.resultadoAnterior = null;

      this.error = '';

      this.cdr.detectChanges();

      return;
    }

    //Si es otra estadística, mostramos sus resultados.
    this.estadisticaSeleccionada = estadistica;

    this.resultado = null;
    this.resultadoAnterior = null;

    this.ejecutarSeleccionada();
  }

  ejecutarSeleccionada(): void {

    if (
    !this.estadisticaSeleccionada ||
    !this.estadisticaSeleccionada.activo ||
    this.ejecutando
  ) {
    return;
  }

  this.error = '';
  this.resultado = null;
  this.resultadoAnterior = null;

  if (
    !this.fechaInicio ||
    !this.fechaFin ||
    this.fechaInicio > this.fechaFin
  ) {

    this.error = 'Seleccioná un período válido.';
    return;
  }

  this.ejecutando = true;

  const id = this.estadisticaSeleccionada.id;

  const actual$ = this.estadisticasService.ejecutar(
    id,
    this.fechaInicio,
    this.fechaFin
  );

  const consulta$ = this.compararPeriodoAnterior
    ? (() => {

        const periodo = this.obtenerPeriodoAnterior();

        return forkJoin({
          actual: actual$,
          anterior: this.estadisticasService.ejecutar(
            id,
            periodo.inicio,
            periodo.fin
          )
        });

      })()
    : actual$.pipe(
        map(actual => ({
          actual,
          anterior: null as
            ResultadoEstadisticaPersonalizada | null
        }))
      );

  consulta$.subscribe({

    next: ({ actual, anterior }) => {

      this.ejecutando = false;

      this.resultado = actual;
      this.resultadoAnterior = anterior;

      this.prepararGraficos(actual);

      this.cdr.detectChanges();
    },

    error: (error: HttpErrorResponse) => {

      this.ejecutando = false;

      this.error = this.obtenerMensajeError(error);

      this.cdr.detectChanges();
    }
  });
  }

  //========================================
  //Preparar gráficos
  //========================================

  private prepararGraficos(
    resultado: ResultadoEstadisticaPersonalizada
  ): void {

    const etiquetas = resultado.datos.map(
      dato => dato.etiqueta
    );

    
const cantidades = resultado.datos.map(
  dato => this.valorDato(dato)
);


    //Colores procedentes de MySQL.
    //Nunca asignamos colores por posición.

    const colores = resultado.datos.map(
      dato => dato.colorHex
    );

    this.datosBarras = {
      labels: etiquetas,
      datasets: [
        {
          label: resultado.nombre,
          data: cantidades,
          backgroundColor: colores,
          borderRadius: 6
        }
      ]
    };

    this.datosLineas = {
      labels: etiquetas,
      datasets: [
        {
          label: resultado.nombre,
          data: cantidades,
          borderColor: '#988E9A',
          backgroundColor: colores,
          pointBackgroundColor: colores,
          pointBorderColor: colores,
          pointRadius: 5,
          tension: 0.3
        }
      ]
    };

    this.datosDona = {
      labels: etiquetas,
      datasets: [
        {
          label: resultado.nombre,
          data: cantidades,
          backgroundColor: colores,
          borderWidth: 2
        }
      ]
    };
  }

  //========================================
  //Mensajes de error
  //========================================

  private obtenerMensajeError(
    error: HttpErrorResponse
  ): string {

    if (error.status === 403) {
      return 'No tenés permisos para administrar estadísticas.';
    }

    if (error.status === 0) {
      return 'No se pudo conectar con el backend.';
    }

    const respuesta = error.error;

    if (
      respuesta &&
      typeof respuesta === 'object'
    ) {

      if (typeof respuesta.message === 'string') {
        return respuesta.message;
      }

      if (typeof respuesta.mensaje === 'string') {
        return respuesta.mensaje;
      }
    }

    return 'No se pudo completar la operación.';
  }


//========================================
//Valores y unidades de los resultados
//========================================

valorDato(valor: {
  cantidad: number;
  valor?: number | null;
}): number {

  return valor.valor ?? valor.cantidad;
}

valorTotal(
  resultado: ResultadoEstadisticaPersonalizada | null
): number {

  if (!resultado) {
    return 0;
  }

  return resultado.totalValor ?? resultado.total;
}

get esDinero(): boolean {

  return this.resultado?.unidad === 'DINERO' ||
         this.resultado?.unidad === 'PROMEDIO';
}

get esPorcentaje(): boolean {

  return this.resultado?.unidad === 'PORCENTAJE';
}

get variacionComparativa(): number | null {

  if (!this.resultado || !this.resultadoAnterior) {
    return null;
  }

  const anterior = this.valorTotal(this.resultadoAnterior);

  if (anterior === 0) {
    return null;
  }

  return (
    (this.valorTotal(this.resultado) - anterior) /
    Math.abs(anterior)
  ) * 100;
}

//========================================
//Calcular período anterior
//========================================

private obtenerPeriodoAnterior(): {
  inicio: string;
  fin: string;
} {

  const desde = new Date(
    `${this.fechaInicio}T12:00:00`
  );

  const hasta = new Date(
    `${this.fechaFin}T12:00:00`
  );

  const dias = Math.round(
    (hasta.getTime() - desde.getTime()) /
    (24 * 60 * 60 * 1000)
  ) + 1;

  const finAnterior = new Date(desde);
  finAnterior.setDate(finAnterior.getDate() - 1);

  const inicioAnterior = new Date(finAnterior);
  inicioAnterior.setDate(
    finAnterior.getDate() - dias + 1
  );

  return {
    inicio: this.formatearFecha(inicioAnterior),
    fin: this.formatearFecha(finAnterior)
  };
}


//========================================
//Profundizar desde categoría a servicios
//========================================

desglosarCategoria(
  clave: string,
  nombreCategoria: string
): void {

  const coincidencia =
    /^CATEGORIA:(\d+)$/.exec(clave);

  if (!coincidencia) {
    return;
  }

  const idCategoria = Number(coincidencia[1]);

  this.idEditando = null;

  this.formulario = {
    nombre: `Servicios de ${nombreCategoria}`,
    descripcion:
      `Desglose de los servicios de la categoría ${nombreCategoria}.`,
    metrica:
      MetricaEstadisticaPersonalizada.SERVICIOS_SOLICITADOS,
    dimension:
      DimensionEstadisticaPersonalizada.SERVICIO,
    tipoGrafico:
      TipoGraficoEstadistica.BARRAS,
    idCategoriaServicio: idCategoria,
    idServicio: null,
    idEmpleado:
      this.estadisticaSeleccionada?.idEmpleado ?? null
  };

  this.mostrarFormulario = true;

  this.error = '';
  this.mensajeExito = '';
}


}
