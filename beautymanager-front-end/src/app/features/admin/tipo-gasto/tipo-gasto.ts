import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { ObtenerTipoGasto } from '../../../core/models/obtener-tipo-gasto';
import { EstadoTipoGasto } from '../../../core/enums/estadoTipoGasto';
import { CrearTipoGasto } from '../../../core/models/crear-tipo-gasto';
import { TipoGastoService } from '../../../core/services/tipo-gasto';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { ActualizarTipoGasto } from '../../../core/models/actualizar-tipo-gasto';

@Component({
  selector: 'app-tipo-gasto',
  imports: [FormsModule, MatIconModule],
  templateUrl: './tipo-gasto.html',
  styleUrl: './tipo-gasto.css',
})
export class TipoGastoAdmin implements OnInit {

  tiposGasto: ObtenerTipoGasto[] = [];

    cargando = false;
    guardando = false;
    cambiandoEstado = false;

    errorCarga = '';
    errorFormulario = '';
    errorEstado = '';
    mensajeExito = '';

    //==================================
    //Filtros
    //==================================
    textoBusqueda = '';

    filtroEstado: EstadoTipoGasto | '' = '';

    readonly estadoActivo = EstadoTipoGasto.ACTIVO;
    readonly estadoInactivo = EstadoTipoGasto.INACTIVO;

    //==================================
    //Formulario
    //==================================
    mostrarFormulario = false;
    modoEdicion = false;

    tipoEditandoId: number | null = null;

    formulario: CrearTipoGasto = {
        nombreGasto: '',
        descripcion: ''
    };

    //==================================
    //Cambio de estado
    //==================================
    tipoPendiente: ObtenerTipoGasto | null = null;

    constructor(
        private tipoGastoService: TipoGastoService,
        private router: Router,
        private cdr: ChangeDetectorRef
    ) {}

    ngOnInit(): void {
        this.cargarTiposGasto();
    }

    //==================================
    //Cargar tipos de gasto
    //==================================
    cargarTiposGasto(): void {

        this.cargando = true;
        this.errorCarga = '';

        this.tipoGastoService.listarOrdenados().subscribe({

            next: (respuesta) => {

                this.tiposGasto = respuesta ?? [];
                this.cargando = false;

                this.cdr.detectChanges();
            },

            error: (error: HttpErrorResponse) => {

                console.error(
                    'Error al cargar tipos de gasto:',
                    error
                );

                this.errorCarga =
                    'No se pudieron cargar los tipos de gasto.';

                this.cargando = false;

                this.cdr.detectChanges();
            }
        });
    }

    //==================================
    //Filtros
    //==================================
    get tiposFiltrados(): ObtenerTipoGasto[] {

        const busqueda = this.textoBusqueda
            .trim()
            .toLowerCase();

        return this.tiposGasto.filter(tipo => {

            const coincideEstado =
                this.filtroEstado === '' ||
                tipo.estado === this.filtroEstado;

            const nombre = tipo.nombreGasto
                .replaceAll('_', ' ')
                .toLowerCase();

            const descripcion = (tipo.descripcion ?? '')
                .toLowerCase();

            const coincideBusqueda =
                !busqueda ||
                nombre.includes(busqueda) ||
                descripcion.includes(busqueda);

            return coincideEstado && coincideBusqueda;
        });
    }

    get cantidadActivos(): number {

        return this.tiposGasto.filter(
            tipo => tipo.estado === EstadoTipoGasto.ACTIVO
        ).length;
    }

    get cantidadInactivos(): number {

        return this.tiposGasto.filter(
            tipo => tipo.estado === EstadoTipoGasto.INACTIVO
        ).length;
    }

    limpiarFiltros(): void {

        this.textoBusqueda = '';
        this.filtroEstado = '';
    }

    obtenerNombreVisual(nombre: string): string {

        return nombre.replaceAll('_', ' ');
    }

    //==================================
    //Abrir formulario de creación
    //==================================
    abrirNuevoTipo(): void {

        this.modoEdicion = false;
        this.tipoEditandoId = null;

        this.errorFormulario = '';
        this.mensajeExito = '';

        this.formulario = {
            nombreGasto: '',
            descripcion: ''
        };

        this.mostrarFormulario = true;
    }

    //==================================
    //Abrir formulario de edición
    //==================================
    abrirEditarTipo(tipo: ObtenerTipoGasto): void {

        this.modoEdicion = true;
        this.tipoEditandoId = tipo.idTipoGasto;

        this.errorFormulario = '';
        this.mensajeExito = '';

        this.formulario = {
            nombreGasto: tipo.nombreGasto,
            descripcion: tipo.descripcion ?? ''
        };

        this.mostrarFormulario = true;
    }

    //==================================
    //Cerrar formulario
    //==================================
    cerrarFormulario(): void {

        if (this.guardando) {
            return;
        }

        this.mostrarFormulario = false;
        this.tipoEditandoId = null;
        this.errorFormulario = '';
    }

    //==================================
    //Validar formulario
    //==================================
    formularioValido(): boolean {

        return (
            this.formulario.nombreGasto.trim().length > 0 &&
            this.formulario.nombreGasto.trim().length <= 150 &&
            this.formulario.descripcion.trim().length <= 500 &&
            !this.guardando
        );
    }

    //==================================
    //Crear o actualizar
    //==================================
    guardarTipo(): void {

        if (!this.formularioValido()) {
            return;
        }

        const datos: CrearTipoGasto = {
            nombreGasto: this.formulario.nombreGasto.trim(),
            descripcion: this.formulario.descripcion.trim()
        };

        const esEdicion =
            this.modoEdicion && this.tipoEditandoId !== null;

        const peticion = esEdicion
            ? this.tipoGastoService.actualizarTipoGasto(
                this.tipoEditandoId!,
                datos as ActualizarTipoGasto
            )
            : this.tipoGastoService.crearTipoGasto(datos);

        this.guardando = true;
        this.errorFormulario = '';

        peticion.subscribe({

            next: () => {

                this.guardando = false;

                this.cerrarFormulario();

                this.mensajeExito = esEdicion
                    ? 'El tipo de gasto se actualizó correctamente.'
                    : 'El tipo de gasto se creó correctamente.';

                this.cargarTiposGasto();

                this.cdr.detectChanges();
            },

            error: (error: HttpErrorResponse) => {

                console.error(
                    'Error al guardar tipo de gasto:',
                    error
                );

                this.guardando = false;

                this.errorFormulario = this.obtenerMensajeError(
                    error,
                    'No se pudo guardar el tipo de gasto.'
                );

                this.cdr.detectChanges();
            }
        });
    }

    //==================================
    //Solicitar activación/desactivación
    //==================================
    solicitarCambioEstado(tipo: ObtenerTipoGasto): void {

        this.tipoPendiente = tipo;
        this.errorEstado = '';
        this.mensajeExito = '';
    }

    cerrarConfirmacion(): void {

        if (this.cambiandoEstado) {
            return;
        }

        this.tipoPendiente = null;
        this.errorEstado = '';
    }

    //==================================
    //Confirmar cambio de estado
    //==================================
    confirmarCambioEstado(): void {

        if (!this.tipoPendiente || this.cambiandoEstado) {
            return;
        }

        const tipo = this.tipoPendiente;

        const estabaActivo =
            tipo.estado === EstadoTipoGasto.ACTIVO;

        const datos: ActualizarTipoGasto = {
            estado: estabaActivo
                ? EstadoTipoGasto.INACTIVO
                : EstadoTipoGasto.ACTIVO
        };

        this.cambiandoEstado = true;
        this.errorEstado = '';

        this.tipoGastoService
            .actualizarTipoGasto(tipo.idTipoGasto, datos)
            .subscribe({

                next: () => {

                    this.cambiandoEstado = false;

                    this.cerrarConfirmacion();

                    this.mensajeExito = estabaActivo
                        ? 'El tipo de gasto se desactivó correctamente.'
                        : 'El tipo de gasto se activó correctamente.';

                    this.cargarTiposGasto();

                    this.cdr.detectChanges();
                },

                error: (error: HttpErrorResponse) => {

                    console.error(
                        'Error al cambiar el estado:',
                        error
                    );

                    this.cambiandoEstado = false;

                    this.errorEstado = this.obtenerMensajeError(
                        error,
                        'No se pudo cambiar el estado.'
                    );

                    this.cdr.detectChanges();
                }
            });
    }

    //==================================
    //Mensajes de error
    //==================================
    private obtenerMensajeError(
        error: HttpErrorResponse,
        mensajePredeterminado: string
    ): string {

        const respuesta = error.error;

        if (
            respuesta &&
            typeof respuesta === 'object' &&
            typeof respuesta.message === 'string'
        ) {
            return respuesta.message;
        }

        if (
            typeof respuesta === 'string' &&
            respuesta.trim() &&
            !respuesta.trim().startsWith('<')
        ) {
            return respuesta;
        }

        return mensajePredeterminado;
    }

    //==================================
    //Volver a gastos
    //==================================
    volverGastos(): void {

        this.router.navigate(['/admin/gastos']);
    }
}
