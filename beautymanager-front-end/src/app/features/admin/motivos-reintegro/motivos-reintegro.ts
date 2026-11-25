import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { MotivoReintegroService } from '../../../core/services/motivo-reintegro';

import { CrearMotivoReintegro } from '../../../core/models/crear-motivo-reintegro';
import { ActualizarMotivoReintegro } from '../../../core/models/actualizar-motivo-reintegro';
import { ObtenerMotivoReintegro } from '../../../core/models/obtener-motivo-reintegro';

import { CausaReintegro } from '../../../core/enums/causaReintegro';
import { EstadoMotivoReintegro } from '../../../core/enums/estadoMotivoReintegro';

@Component({
  selector: 'app-motivos-reintegro',
  standalone: true,
  imports: [FormsModule, MatIconModule, RouterLink],
  templateUrl: './motivos-reintegro.html',
  styleUrl: './motivos-reintegro.css',
})
export class MotivosReintegro implements OnInit {

  //========================================
  //Datos
  //========================================

  motivos: ObtenerMotivoReintegro[] = [];

  cargando = false;
  guardando = false;

  error = '';
  mensajeExito = '';

  //========================================
  //Filtros
  //========================================

  textoBusqueda = '';

  filtroEstado: 'TODOS' | EstadoMotivoReintegro = 'TODOS';

  //========================================
  //Formulario
  //========================================

  mostrarFormulario = false;
  modoEdicion = false;

  idEdicion: number | null = null;

  formulario: CrearMotivoReintegro = this.nuevoFormulario();

  errorFormulario = '';

  //========================================
  //Confirmación de estado
  //========================================

  motivoPendiente: ObtenerMotivoReintegro | null = null;

  //========================================
  //Opciones de políticas
  //========================================

  readonly EstadoMotivoReintegro = EstadoMotivoReintegro;

  readonly causasDisponibles = [
    {
      valor: CausaReintegro.CANCELACION_CLIENTE,
      etiqueta: 'Cancelación de la clienta'
    },
    {
      valor: CausaReintegro.AUSENCIA_CLIENTE,
      etiqueta: 'Ausencia de la clienta'
    },
    {
      valor: CausaReintegro.RECHAZO_EMPLEADA,
      etiqueta: 'Rechazo de la empleada'
    },
    {
      valor: CausaReintegro.RECHAZO_ADMIN,
      etiqueta: 'Rechazo de administración'
    },
    {
      valor: CausaReintegro.CANCELACION_ADMIN,
      etiqueta: 'Cancelación de administración'
    },
    {
      valor: CausaReintegro.VACACIONES_EMPLEADA,
      etiqueta: 'Vacaciones de la empleada'
    },
    {
      valor: CausaReintegro.CIERRE_NEGOCIO,
      etiqueta: 'Cierre del negocio'
    }
  ];

  constructor(
    private motivoService: MotivoReintegroService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.cargarMotivos();
  }

  //========================================
  //Formulario inicial
  //========================================

  private nuevoFormulario(): CrearMotivoReintegro {
    return {
      nombre: '',
      descripcion: '',
      causaBase: CausaReintegro.CANCELACION_CLIENTE
    };
  }

  //========================================
  //Cargar motivos
  //========================================

  cargarMotivos(): void {

    this.cargando = true;
    this.error = '';

    this.motivoService.listarTodos().subscribe({

      next: (motivos) => {

        this.motivos = motivos;

        this.cargando = false;
        this.cdr.detectChanges();
      },

      error: (error: HttpErrorResponse) => {

        this.error = this.obtenerMensajeError(
          error,
          'No se pudieron cargar los motivos de reintegro.'
        );

        this.cargando = false;
        this.cdr.detectChanges();
      }
    });
  }

  //========================================
  //Motivos filtrados
  //========================================

  get motivosFiltrados(): ObtenerMotivoReintegro[] {

    const busqueda = this.textoBusqueda
      .trim()
      .toLocaleLowerCase('es');

    return this.motivos.filter(motivo => {

      const coincideEstado =
        this.filtroEstado === 'TODOS' ||
        motivo.estado === this.filtroEstado;

      const coincideBusqueda =
        !busqueda ||
        motivo.nombre.toLocaleLowerCase('es').includes(busqueda) ||
        (motivo.descripcion ?? '')
          .toLocaleLowerCase('es')
          .includes(busqueda);

      return coincideEstado && coincideBusqueda;
    });
  }

  //========================================
  //Estadísticas
  //========================================

  get cantidadTotal(): number {
    return this.motivos.length;
  }

  get cantidadActivos(): number {
    return this.motivos.filter(
      motivo => motivo.estado === EstadoMotivoReintegro.ACTIVO
    ).length;
  }

  get cantidadInactivos(): number {
    return this.motivos.filter(
      motivo => motivo.estado === EstadoMotivoReintegro.INACTIVO
    ).length;
  }

  //========================================
  //Nombre de la política
  //========================================

  obtenerNombrePolitica(causa: CausaReintegro): string {

    return this.causasDisponibles.find(
      item => item.valor === causa
    )?.etiqueta ?? causa;
  }

  //========================================
  //Abrir creación
  //========================================

  abrirCreacion(): void {

    this.modoEdicion = false;
    this.idEdicion = null;

    this.formulario = this.nuevoFormulario();

    this.errorFormulario = '';
    this.mensajeExito = '';

    this.mostrarFormulario = true;
  }

  //========================================
  //Abrir edición
  //========================================

  abrirEdicion(motivo: ObtenerMotivoReintegro): void {

    this.modoEdicion = true;
    this.idEdicion = motivo.idMotivoReintegro;

    this.formulario = {
      nombre: motivo.nombre,
      descripcion: motivo.descripcion ?? '',
      causaBase: motivo.causaBase
    };

    this.errorFormulario = '';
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
    this.idEdicion = null;
    this.errorFormulario = '';
  }

  //========================================
  //Guardar motivo
  //========================================

  guardarMotivo(): void {

    if (this.guardando) {
      return;
    }

    const nombre = this.formulario.nombre.trim();

    if (!nombre) {

      this.errorFormulario =
        'Debés ingresar un nombre para el motivo.';

      return;
    }

    if (nombre.length > 150) {

      this.errorFormulario =
        'El nombre no puede superar los 150 caracteres.';

      return;
    }

    const descripcion = this.formulario.descripcion?.trim() || null;

    if (descripcion && descripcion.length > 1000) {

      this.errorFormulario =
        'La descripción no puede superar los 1000 caracteres.';

      return;
    }

    const datos: CrearMotivoReintegro = {
      nombre,
      descripcion,
      causaBase: this.formulario.causaBase
    };

    this.guardando = true;
    this.errorFormulario = '';

    const solicitud =
      this.modoEdicion && this.idEdicion !== null
        ? this.motivoService.actualizarMotivo(
            this.idEdicion,
            datos as ActualizarMotivoReintegro
          )
        : this.motivoService.crearMotivo(datos);

    solicitud.subscribe({

      next: () => {

        this.guardando = false;
        this.mostrarFormulario = false;

        this.mensajeExito = this.modoEdicion
          ? 'Motivo actualizado correctamente.'
          : 'Motivo creado correctamente.';

        this.cargarMotivos();
      },

      error: (error: HttpErrorResponse) => {

        this.guardando = false;

        this.errorFormulario = this.obtenerMensajeError(
          error,
          'No se pudo guardar el motivo de reintegro.'
        );

        this.cdr.detectChanges();
      }
    });
  }

  //========================================
  //Solicitar cambio de estado
  //========================================

  solicitarCambioEstado(
    motivo: ObtenerMotivoReintegro
  ): void {

    this.motivoPendiente = motivo;
    this.error = '';
    this.mensajeExito = '';
  }

  //========================================
  //Cancelar cambio de estado
  //========================================

  cancelarCambioEstado(): void {

    if (this.guardando) {
      return;
    }

    this.motivoPendiente = null;
  }

  //========================================
  //Confirmar cambio de estado
  //========================================

  confirmarCambioEstado(): void {

    if (!this.motivoPendiente || this.guardando) {
      return;
    }

    const motivo = this.motivoPendiente;

    const nuevoEstado =
      motivo.estado === EstadoMotivoReintegro.ACTIVO
        ? EstadoMotivoReintegro.INACTIVO
        : EstadoMotivoReintegro.ACTIVO;

    this.guardando = true;
    this.error = '';

    this.motivoService.actualizarMotivo(
      motivo.idMotivoReintegro,
      { estado: nuevoEstado }
    ).subscribe({

      next: () => {

        this.guardando = false;
        this.motivoPendiente = null;

        this.mensajeExito =
          nuevoEstado === EstadoMotivoReintegro.ACTIVO
            ? 'Motivo activado correctamente.'
            : 'Motivo desactivado correctamente.';

        this.cargarMotivos();
      },

      error: (error: HttpErrorResponse) => {

        this.guardando = false;

        this.error = this.obtenerMensajeError(
          error,
          'No se pudo cambiar el estado del motivo.'
        );

        this.motivoPendiente = null;
        this.cdr.detectChanges();
      }
    });
  }

  //========================================
  //Mensajes de error
  //========================================

  private obtenerMensajeError(
    error: HttpErrorResponse,
    mensajePredeterminado: string
  ): string {

    if (typeof error.error === 'string' && error.error.trim()) {
      return error.error;
    }

    if (error.error?.message) {
      return error.error.message;
    }

    return mensajePredeterminado;
  }
}
