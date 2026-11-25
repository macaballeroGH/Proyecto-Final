import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { EstadoEspecialidad } from '../../../core/enums/estadoEspecialidad';
import { CrearEspecialidad } from '../../../core/models/crear-especialidad';
import { Especialidad } from '../../../core/models/obtener-especialidad';
import { EspecialidadService } from '../../../core/services/especialidad';
import { Router } from '@angular/router';
import { ActualizarEspecialidad } from '../../../core/models/actualizar-especialidad';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-especialidades',
  imports: [FormsModule, MatIconModule],
  templateUrl: './especialidades.html',
  styleUrl: './especialidades.css',
})
export class EspecialidadesAdmin implements OnInit {

  especialidades: Especialidad[] = [];

    cargando = false;
    guardando = false;
    cambiandoEstado = false;

    errorCarga = '';
    errorFormulario = '';
    errorEstado = '';
    mensajeExito = '';

    textoBusqueda = '';
    filtroEstado: EstadoEspecialidad | '' = '';

    readonly estadoActivo = EstadoEspecialidad.ACTIVO;
    readonly estadoInactivo = EstadoEspecialidad.INACTIVO;

    mostrarFormulario = false;
    modoEdicion = false;
    especialidadEditandoId: number | null = null;

    formulario: CrearEspecialidad = {
        nombre: '',
        descripcion: ''
    };

    especialidadPendiente: Especialidad | null = null;

    constructor(
        private especialidadService: EspecialidadService,
        private router: Router,
        private cdr: ChangeDetectorRef
    ) {}

    ngOnInit(): void {
        this.cargarEspecialidades();
    }

    //========================================
    // Cargar especialidades
    //========================================
    cargarEspecialidades(): void {

        this.cargando = true;
        this.errorCarga = '';

        this.especialidadService.listarTodas().subscribe({

            next: (datos) => {

                this.especialidades = [...datos].sort(
                    (a, b) => a.nombre.localeCompare(
                        b.nombre,
                        'es',
                        { sensitivity: 'base' }
                    )
                );

                this.cargando = false;
                this.cdr.detectChanges();
            },

            error: (error) => {

                console.error(
                    'Error al cargar especialidades:',
                    error
                );

                this.errorCarga =
                    'No se pudieron cargar las especialidades.';

                this.cargando = false;
                this.cdr.detectChanges();
            }
        });
    }

    //========================================
    // Filtros
    //========================================
    get especialidadesFiltradas(): Especialidad[] {

        const texto = this.textoBusqueda
            .trim()
            .toLocaleLowerCase('es');

        return this.especialidades.filter(especialidad => {

            const coincideEstado =
                this.filtroEstado === '' ||
                especialidad.estado === this.filtroEstado;

            const nombre = especialidad.nombre
                .toLocaleLowerCase('es');

            const descripcion = (especialidad.descripcion ?? '')
                .toLocaleLowerCase('es');

            const coincideBusqueda =
                texto === '' ||
                nombre.includes(texto) ||
                descripcion.includes(texto);

            return coincideEstado && coincideBusqueda;
        });
    }

    get totalActivas(): number {

        return this.especialidades.filter(
            especialidad =>
                especialidad.estado === EstadoEspecialidad.ACTIVO
        ).length;
    }

    get totalInactivas(): number {

        return this.especialidades.filter(
            especialidad =>
                especialidad.estado === EstadoEspecialidad.INACTIVO
        ).length;
    }

    limpiarFiltros(): void {
        this.textoBusqueda = '';
        this.filtroEstado = '';
    }

    //========================================
    // Nueva especialidad
    //========================================
    abrirNuevaEspecialidad(): void {

        this.modoEdicion = false;
        this.especialidadEditandoId = null;

        this.errorFormulario = '';
        this.mensajeExito = '';

        this.formulario = {
            nombre: '',
            descripcion: ''
        };

        this.mostrarFormulario = true;
    }

    //========================================
    // Editar especialidad
    //========================================
    abrirEditarEspecialidad(
        especialidad: Especialidad
    ): void {

        this.modoEdicion = true;
        this.especialidadEditandoId = especialidad.id;

        this.errorFormulario = '';
        this.mensajeExito = '';

        this.formulario = {
            nombre: especialidad.nombre,
            descripcion: especialidad.descripcion ?? ''
        };

        this.mostrarFormulario = true;
    }

    cerrarFormulario(): void {

        if (this.guardando) {
            return;
        }

        this.mostrarFormulario = false;
        this.especialidadEditandoId = null;
        this.errorFormulario = '';
    }

    formularioValido(): boolean {

        const nombre = this.formulario.nombre.trim();
        const descripcion = this.formulario.descripcion.trim();

        return (
            nombre.length > 0 &&
            nombre.length <= 150 &&
            descripcion.length <= 1000 &&
            !this.guardando
        );
    }

    //========================================
    // Guardar especialidad
    //========================================
    guardarEspecialidad(): void {

        if (!this.formularioValido()) {
            return;
        }

        const datos: CrearEspecialidad = {
            nombre: this.formulario.nombre.trim(),
            descripcion: this.formulario.descripcion.trim()
        };

        const esEdicion =
            this.modoEdicion &&
            this.especialidadEditandoId !== null;

        const peticion = esEdicion
            ? this.especialidadService.actualizarEspecialidad(
                this.especialidadEditandoId!,
                datos as ActualizarEspecialidad
            )
            : this.especialidadService.crearEspecialidad(datos);

        this.guardando = true;
        this.errorFormulario = '';

        peticion.subscribe({

            next: () => {

                this.guardando = false;
                this.cerrarFormulario();

                this.mensajeExito = esEdicion
                    ? 'La especialidad se actualizó correctamente.'
                    : 'La especialidad se creó correctamente.';

                this.cargarEspecialidades();
                this.cdr.detectChanges();
            },

            error: (error) => {

                console.error(
                    'Error al guardar especialidad:',
                    error
                );

                this.guardando = false;

                this.errorFormulario = this.obtenerMensajeError(
                    error,
                    'No se pudo guardar la especialidad.'
                );

                this.cdr.detectChanges();
            }
        });
    }

    //========================================
    // Solicitar cambio de estado
    //========================================
    solicitarCambioEstado(
        especialidad: Especialidad
    ): void {

        this.especialidadPendiente = especialidad;
        this.errorEstado = '';
        this.mensajeExito = '';
    }

    cerrarConfirmacion(): void {

        if (this.cambiandoEstado) {
            return;
        }

        this.especialidadPendiente = null;
        this.errorEstado = '';
    }

    //========================================
    // Activar o desactivar
    //========================================
    confirmarCambioEstado(): void {

        if (
            !this.especialidadPendiente ||
            this.cambiandoEstado
        ) {
            return;
        }

        const especialidad = this.especialidadPendiente;

        const estabaActiva =
            especialidad.estado === EstadoEspecialidad.ACTIVO;

        const peticion = estabaActiva
            ? this.especialidadService.desactivarEspecialidad(
                especialidad.id
            )
            : this.especialidadService.activarEspecialidad(
                especialidad.id
            );

        this.cambiandoEstado = true;
        this.errorEstado = '';

        peticion.subscribe({

            next: () => {

                this.cambiandoEstado = false;
                this.cerrarConfirmacion();

                this.mensajeExito = estabaActiva
                    ? 'La especialidad fue desactivada correctamente.'
                    : 'La especialidad fue activada correctamente.';

                this.cargarEspecialidades();
                this.cdr.detectChanges();
            },

            error: (error) => {

                console.error(
                    'Error al cambiar estado de especialidad:',
                    error
                );

                this.cambiandoEstado = false;

                this.errorEstado = this.obtenerMensajeError(
                    error,
                    'No se pudo cambiar el estado de la especialidad.'
                );

                this.cdr.detectChanges();
            }
        });
    }

    //========================================
    // Mensajes de error
    //========================================
    private obtenerMensajeError(
        error: unknown,
        mensajePredeterminado: string
    ): string {

        if (error instanceof HttpErrorResponse) {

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
        }

        return mensajePredeterminado;
    }

    //========================================
    // Volver
    //========================================
    volverEmpleados(): void {
        this.router.navigate(['/admin/empleados']);
    }
}
