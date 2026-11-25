import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { CierreLocalService } from '../../../core/services/cierre-local';

import { CrearCierreLocal } from '../../../core/models/crear-cierre-local';
import { ObtenerCierreLocal } from '../../../core/models/obtener-cierre-local';
import { EstadoCierreLocal } from '../../../core/enums/estadoCierreLocal';

@Component({
  selector: 'app-cierre-local',
  standalone: true,
  imports: [FormsModule, RouterLink, MatIconModule],
  templateUrl: './cierre-local.html',
  styleUrl: './cierre-local.css',
})
export class CierresLocalAdmin implements OnInit {

  //========================================
  //Datos
  //========================================

  cierres: ObtenerCierreLocal[] = [];

  cargando = false;
  guardando = false;

  error = '';
  mensajeExito = '';

  readonly EstadoCierreLocal = EstadoCierreLocal;

  //========================================
  //Filtros
  //========================================

  textoBusqueda = '';

  filtroEstado: 'TODOS' | EstadoCierreLocal = 'TODOS';

  //========================================
  //Formulario
  //========================================

  mostrarFormulario = false;

  tipoCierre: 'COMPLETO' | 'PARCIAL' = 'COMPLETO';

  fechaDiaCompleto = '';

  inicioParcial = '';
  finParcial = '';

  motivoCierre = '';

  errorFormulario = '';

  //========================================
  //Confirmación de anulación
  //========================================

  cierrePendiente: ObtenerCierreLocal | null = null;

  constructor(
    private cierreLocalService: CierreLocalService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.cargarCierres();
  }

  //========================================
  //Cargar cierres
  //========================================

  cargarCierres(): void {

    this.cargando = true;
    this.error = '';

    this.cierreLocalService.listarTodos().subscribe({

      next: (cierres) => {

        this.cierres = cierres;

        this.cargando = false;

        this.cdr.detectChanges();
      },

      error: (error: HttpErrorResponse) => {

        this.error = this.obtenerMensajeError(
          error,
          'No se pudieron cargar los cierres del local.'
        );

        this.cargando = false;

        this.cdr.detectChanges();
      }
    });
  }

  //========================================
  //Listado filtrado
  //========================================

  get cierresFiltrados(): ObtenerCierreLocal[] {

    const busqueda = this.textoBusqueda
      .trim()
      .toLocaleLowerCase('es');

    return this.cierres.filter(cierre => {

      const coincideEstado =
        this.filtroEstado === 'TODOS' ||
        cierre.estado === this.filtroEstado;

      const coincideBusqueda =
        !busqueda ||
        cierre.motivo
          .toLocaleLowerCase('es')
          .includes(busqueda);

      return coincideEstado && coincideBusqueda;
    });
  }

  //========================================
  //Estadísticas
  //========================================

  get cantidadTotal(): number {
    return this.cierres.length;
  }

  get cantidadActivos(): number {

    return this.cierres.filter(
      cierre => cierre.estado === EstadoCierreLocal.ACTIVO
    ).length;
  }

  get cantidadCancelados(): number {

    return this.cierres.filter(
      cierre => cierre.estado === EstadoCierreLocal.CANCELADO
    ).length;
  }

  get cantidadProgramados(): number {

    const ahora = Date.now();

    return this.cierres.filter(cierre =>
      cierre.estado === EstadoCierreLocal.ACTIVO &&
      new Date(cierre.inicio).getTime() > ahora
    ).length;
  }

  //========================================
  //Fecha local YYYY-MM-DD
  //========================================

  private formatearFechaLocal(fecha: Date): string {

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
  //Sumar días sin utilizar UTC
  //========================================

  private sumarDias(
    fecha: string,
    cantidad: number
  ): string {

    const [anio, mes, dia] = fecha
      .split('-')
      .map(Number);

    const resultado = new Date(
      anio,
      mes - 1,
      dia + cantidad
    );

    return this.formatearFechaLocal(resultado);
  }

  //========================================
  //Abrir formulario
  //========================================

  abrirFormulario(): void {

    const fechaManiana = this.sumarDias(
      this.formatearFechaLocal(new Date()),
      1
    );

    this.tipoCierre = 'COMPLETO';

    this.fechaDiaCompleto = fechaManiana;

    this.inicioParcial = `${fechaManiana}T08:00`;

    this.finParcial = `${fechaManiana}T20:00`;

    this.motivoCierre = '';

    this.errorFormulario = '';
    this.error = '';
    this.mensajeExito = '';

    this.mostrarFormulario = true;
  }

  //========================================
  //Cerrar formulario
  //========================================

  cerrarFormulario(): void {

    if (this.guardando) {
      return;
    }

    this.mostrarFormulario = false;
    this.errorFormulario = '';
  }

  //========================================
  //Cambiar tipo de cierre
  //========================================

  cambiarTipoCierre(
    tipo: 'COMPLETO' | 'PARCIAL'
  ): void {

    this.tipoCierre = tipo;
    this.errorFormulario = '';
  }

  //========================================
  //Normalizar fecha y hora
  //========================================

  private normalizarFechaHora(
    valor: string
  ): string {

    if (!valor) {
      return '';
    }

    // datetime-local generalmente entrega
    // YYYY-MM-DDTHH:mm.
    if (valor.length === 16) {
      return `${valor}:00`;
    }

    return valor;
  }

  //========================================
  //Preparar datos del cierre
  //========================================

  private prepararCierre(): CrearCierreLocal | null {

    const motivo = this.motivoCierre.trim();

    if (!motivo) {

      this.errorFormulario =
        'Debés indicar el motivo del cierre.';

      return null;
    }

    if (motivo.length > 500) {

      this.errorFormulario =
        'El motivo no puede superar los 500 caracteres.';

      return null;
    }

    let inicio = '';
    let fin = '';

    if (this.tipoCierre === 'COMPLETO') {

      if (!this.fechaDiaCompleto) {

        this.errorFormulario =
          'Debés seleccionar la fecha del cierre.';

        return null;
      }

      inicio = `${this.fechaDiaCompleto}T00:00:00`;

      const diaSiguiente = this.sumarDias(
        this.fechaDiaCompleto,
        1
      );

      fin = `${diaSiguiente}T00:00:00`;

    } else {

      if (!this.inicioParcial || !this.finParcial) {

        this.errorFormulario =
          'Debés completar las fechas y horas del cierre.';

        return null;
      }

      inicio = this.normalizarFechaHora(
        this.inicioParcial
      );

      fin = this.normalizarFechaHora(
        this.finParcial
      );
    }

    const fechaInicio = new Date(inicio).getTime();

    const fechaFin = new Date(fin).getTime();

    if (
      !Number.isFinite(fechaInicio) ||
      !Number.isFinite(fechaFin)
    ) {

      this.errorFormulario =
        'Las fechas ingresadas no son válidas.';

      return null;
    }

    if (fechaFin <= fechaInicio) {

      this.errorFormulario =
        'La fecha de finalización debe ser posterior al inicio.';

      return null;
    }

    if (fechaFin <= Date.now()) {

      this.errorFormulario =
        'El cierre debe finalizar en una fecha futura.';

      return null;
    }

    return {
      inicio,
      fin,
      motivo
    };
  }

  //========================================
  //Guardar cierre
  //========================================

  guardarCierre(): void {

    if (this.guardando) {
      return;
    }

    this.errorFormulario = '';

    const datos = this.prepararCierre();

    if (!datos) {
      return;
    }

    this.guardando = true;

    this.cierreLocalService.crearCierre(datos).subscribe({

      next: () => {

        this.guardando = false;
        this.mostrarFormulario = false;

        this.mensajeExito =
          'El cierre del local se registró correctamente.';

        this.cargarCierres();
      },

      error: (error: HttpErrorResponse) => {

        this.guardando = false;

        if (error.status === 409) {

          this.errorFormulario = this.obtenerMensajeError(
            error,
            'No se puede registrar el cierre porque el período '
            + 'tiene turnos vigentes u otro cierre activo. '
            + 'Debés resolver primero los turnos afectados.'
          );

        } else {

          this.errorFormulario = this.obtenerMensajeError(
            error,
            'No se pudo registrar el cierre del local.'
          );
        }

        this.cdr.detectChanges();
      }
    });
  }

  //========================================
  //Solicitar anulación
  //========================================

  solicitarCancelacion(
    cierre: ObtenerCierreLocal
  ): void {

    if (cierre.estado === EstadoCierreLocal.CANCELADO) {
      return;
    }

    this.cierrePendiente = cierre;

    this.error = '';
    this.mensajeExito = '';
  }

  //========================================
  //Cerrar confirmación
  //========================================

  cerrarConfirmacion(): void {

    if (this.guardando) {
      return;
    }

    this.cierrePendiente = null;
  }

  //========================================
  //Confirmar anulación
  //========================================

  confirmarCancelacion(): void {

    if (!this.cierrePendiente || this.guardando) {
      return;
    }

    const cierre = this.cierrePendiente;

    this.guardando = true;
    this.error = '';

    this.cierreLocalService
      .cancelarCierre(cierre.idCierreLocal)
      .subscribe({

        next: () => {

          this.guardando = false;
          this.cierrePendiente = null;

          this.mensajeExito =
            'El cierre fue anulado correctamente.';

          this.cargarCierres();
        },

        error: (error: HttpErrorResponse) => {

          this.guardando = false;
          this.cierrePendiente = null;

          this.error = this.obtenerMensajeError(
            error,
            'No se pudo anular el cierre.'
          );

          this.cdr.detectChanges();
        }
      });
  }

  //========================================
  //Identificar cierre de día completo
  //========================================

  esDiaCompleto(
    cierre: ObtenerCierreLocal
  ): boolean {

    const inicio = new Date(cierre.inicio);
    const fin = new Date(cierre.fin);

    const diaSiguiente = new Date(inicio);

    diaSiguiente.setDate(
      diaSiguiente.getDate() + 1
    );

    return (
      inicio.getHours() === 0 &&
      inicio.getMinutes() === 0 &&
      fin.getHours() === 0 &&
      fin.getMinutes() === 0 &&
      this.formatearFechaLocal(fin) ===
      this.formatearFechaLocal(diaSiguiente)
    );
  }

  //========================================
  //Nombre del tipo de cierre
  //========================================

  obtenerTipoCierre(
    cierre: ObtenerCierreLocal
  ): string {

    return this.esDiaCompleto(cierre)
      ? 'Día completo'
      : 'Por período';
  }

  //========================================
  //Formatear fecha y hora
  //========================================

  formatearFechaHora(
    fecha: string
  ): string {

    if (!fecha) {
      return 'Sin fecha';
    }

    const valor = new Date(fecha);

    if (Number.isNaN(valor.getTime())) {
      return fecha;
    }

    return new Intl.DateTimeFormat('es-AR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
      hour12: false
    }).format(valor);
  }

  //========================================
  //Determinar estado visual
  //========================================

  obtenerEstadoVisual(
    cierre: ObtenerCierreLocal
  ): string {

    if (cierre.estado === EstadoCierreLocal.CANCELADO) {
      return 'Cancelado';
    }

    const ahora = Date.now();

    const inicio = new Date(
      cierre.inicio
    ).getTime();

    const fin = new Date(
      cierre.fin
    ).getTime();

    if (inicio > ahora) {
      return 'Programado';
    }

    if (fin > ahora) {
      return 'En curso';
    }

    return 'Finalizado';
  }

  //========================================
  //Identificar cierre vigente
  //========================================

  estaActivo(
    cierre: ObtenerCierreLocal
  ): boolean {

    return cierre.estado === EstadoCierreLocal.ACTIVO;
  }

  //========================================
  //Mensajes del backend
  //========================================

  private obtenerMensajeError(
    error: HttpErrorResponse,
    mensajePredeterminado: string
  ): string {

    if (
      typeof error.error === 'string' &&
      error.error.trim()
    ) {
      return error.error;
    }

    if (error.error?.message) {
      return error.error.message;
    }

    if (error.error?.detail) {
      return error.error.detail;
    }

    return mensajePredeterminado;
  }
}
