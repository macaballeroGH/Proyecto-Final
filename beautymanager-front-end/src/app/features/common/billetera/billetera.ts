import { Component, OnInit, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BilleteraService } from '../../../core/services/billetera';
import { ObtenerBilletera } from '../../../core/models/obtener-billetera';
import { ObtenerMovimientoBilletera } from '../../../core/models/obtener-movimiento-billetera';
import { BancoSimuladoService } from '../../../core/services/banco-simulado';
import { ObtenerCuentaBancariaSimulada } from '../../../core/models/obtener-cuenta-bancaria-simulada';
import { RecargarDesdeBanco } from '../../../core/models/recargar-desde-banco';
import { MovimientoBilletera } from '../../../core/enums/movimientoBilletera';
import { MatIconModule } from "@angular/material/icon";
import { Router } from '@angular/router';

@Component({
  selector: 'app-billetera',
  imports: [MatIconModule, CurrencyPipe, DatePipe, FormsModule],
  templateUrl: './billetera.html',
  styleUrl: './billetera.css',
})
export class Billetera implements OnInit{

  billetera = signal<ObtenerBilletera | null>(null);

  movimientos = signal<ObtenerMovimientoBilletera[]>([]);

  ultimosMovimientos = signal<ObtenerMovimientoBilletera[]>([]);

  cargandoBilletera = signal(true);

  cargandoMovimientos = signal(true);

  errorBilletera = signal(false);

  errorMovimientos = signal(false);

  mostrarModalMovimientos = signal(false);

  mostrarSaldo = signal(true);

  mostrarModalRecarga = false;

  montoRecarga: number | null = null;

  recargandoSaldo = false;

  errorRecarga = '';

  cuentaBancaria = signal<ObtenerCuentaBancariaSimulada | null>(null);

cargandoCuentaBancaria = signal(false);

errorCuentaBancaria = signal('');

mensajeRecarga = '';

codigoOperacionRecarga: string | null = null;

montoOperacionPendiente: number | null = null;

  readonly montoMinimo = 1;

  readonly montoMaximo = 1000000;

  readonly MovimientoBilletera = MovimientoBilletera;

  private rutaAnterior: string | null = null;

  constructor(
  private billeteraService: BilleteraService,
  private router: Router, private bancoSimuladoService: BancoSimuladoService,
){

  const navegacion = this.router.currentNavigation();

  const navegacionAnterior =
    navegacion?.previousNavigation;

  const urlAnterior =
    navegacionAnterior?.finalUrl ??
    navegacionAnterior?.extractedUrl;

  if (urlAnterior) {

    const ruta = this.router.serializeUrl(urlAnterior);

    const rutaInterna =
      /^\/(cliente|admin|empleado)(\/|$|\?)/.test(ruta);

    const esBilletera =
      /^\/(cliente|admin|empleado)\/billetera(\/|$|\?)/.test(ruta);

    if (rutaInterna && !esBilletera) {
      this.rutaAnterior = ruta;
    }

  }

}

  ngOnInit(): void {

    this.cargarBilletera();

    this.cargarMovimientos();

  }

  // =========================================
  // VOLVER A LA PÁGINA ANTERIOR
  // =========================================

  volver(): void {

  // Regresar a la pantalla anterior,
  // cuando Angular pueda identificarla.

  if (this.rutaAnterior) {

    this.router.navigateByUrl(this.rutaAnterior);

    return;
  }

  // Si no existe una ruta anterior válida,
  // identificar el rol de la sesión.

  let rol: string | undefined;

  try {

    const usuarioGuardado =
      localStorage.getItem('usuario');

    if (usuarioGuardado) {

      const usuario = JSON.parse(usuarioGuardado);

      rol = usuario.rol;

    }

  } catch (error) {

    console.error(
      'No se pudo recuperar la sesión:',
      error
    );

  }

  switch (rol) {

    case 'ADMIN':
      this.router.navigate(['/admin/inicio']);
      break;

    case 'EMPLEADO':
      this.router.navigate(['/empleado/inicio']);
      break;

    case 'CLIENTE':
      this.router.navigate(['/cliente/inicio']);
      break;

    default:
      this.router.navigate(['/login']);
      break;

  }

}

  // =========================================
  // CARGAR BILLETERA
  // =========================================

  cargarBilletera(): void {

    this.cargandoBilletera.set(true);

    this.errorBilletera.set(false);

    this.billeteraService.obtenerBilletera().subscribe({

      next: (billetera) => {

        this.billetera.set(billetera);

        this.cargandoBilletera.set(false);

      },

      error: (error) => {

        console.error(
          'Error al obtener la billetera:',
          error
        );

        this.errorBilletera.set(true);

        this.cargandoBilletera.set(false);

      }

    });

  }

  // =========================================
  // CARGAR MOVIMIENTOS
  // =========================================

  cargarMovimientos(): void {

    this.cargandoMovimientos.set(true);

    this.errorMovimientos.set(false);

    this.billeteraService.obtenerMovimientos().subscribe({

      next: (movimientos) => {

        this.movimientos.set(movimientos);

        this.ultimosMovimientos.set(
          movimientos.slice(0, 3)
        );

        this.cargandoMovimientos.set(false);

      },

      error: (error) => {

        console.error(
          'Error al obtener los movimientos:',
          error
        );

        this.errorMovimientos.set(true);

        this.cargandoMovimientos.set(false);

      }

    });

  }

  // =========================================
  // MODAL DE RECARGA
  // =========================================

  
  // =========================================
  // CARGAR CUENTA BANCARIA SIMULADA
  // =========================================

  cargarCuentaBancaria(): void {

    this.cargandoCuentaBancaria.set(true);

    this.errorCuentaBancaria.set('');

    this.bancoSimuladoService.obtenerMiCuenta().subscribe({

      next: (cuenta) => {

        this.cuentaBancaria.set(cuenta);

        this.cargandoCuentaBancaria.set(false);
      },

      error: (error) => {

        console.error(
          'Error al cargar la cuenta bancaria simulada:',
          error
        );

        this.cuentaBancaria.set(null);

        this.errorCuentaBancaria.set(
          'No se pudo consultar la cuenta bancaria simulada.'
        );

        this.cargandoCuentaBancaria.set(false);
      }

    });
  }


  // =========================================
  // IDENTIFICADOR VISUAL DE TARJETA FICTICIA
  // =========================================

  obtenerUltimosDigitosCuenta(): string {

    const id = this.cuentaBancaria()?.idCuenta;

    if (id === undefined || id === null) {
      return '----';
    }

    return String(id).padStart(4, '0').slice(-4);
  }


  // =========================================
  // MODAL DE RECARGA
  // =========================================

  abrirModalRecarga(): void {

    //Si existe un reintento pendiente,
    //conservar el importe y su identificador.

    this.montoRecarga =
      this.montoOperacionPendiente ?? null;

    this.errorRecarga = '';

    this.mostrarModalRecarga = true;

    this.cargarCuentaBancaria();
  }


  cerrarModalRecarga(): void {

    if (this.recargandoSaldo) {
      return;
    }

    this.mostrarModalRecarga = false;

    this.montoRecarga = null;

    this.errorRecarga = '';
  }


  // =========================================
  // CAMBIAR IMPORTE DE RECARGA
  // =========================================

  alCambiarMontoRecarga(): void {

    this.errorRecarga = '';

    //Un importe diferente representa una
    //nueva operación, con otro identificador.

    if (
      this.montoRecarga !== this.montoOperacionPendiente
    ) {
      this.codigoOperacionRecarga = null;

      this.montoOperacionPendiente = null;
    }
  }


  // =========================================
  // RECARGAR DESDE BANCO SIMULADO
  // =========================================

  recargarSaldo(): void {

    if (this.recargandoSaldo) {
      return;
    }

    this.errorRecarga = '';

    const cuenta = this.cuentaBancaria();

    if (!cuenta || this.cargandoCuentaBancaria()) {

      this.errorRecarga =
        'La cuenta bancaria todavía no está disponible.';

      return;
    }

    if (
      this.montoRecarga === null ||
      !Number.isFinite(this.montoRecarga)
    ) {

      this.errorRecarga = 'Ingresá un monto válido.';

      return;
    }

    const monto = this.montoRecarga;

    if (monto < this.montoMinimo) {

      this.errorRecarga =
        `El monto mínimo es $${this.montoMinimo}.`;

      return;
    }

    if (monto > this.montoMaximo) {

      this.errorRecarga =
        `El monto máximo es $${this.montoMaximo}.`;

      return;
    }

    const centavos = monto * 100;

    if (
      Math.abs(centavos - Math.round(centavos)) > 0.000001
    ) {

      this.errorRecarga =
        'El importe no puede tener más de dos decimales.';

      return;
    }

    //======================================
    // Comprobar fondos de la cuenta
    //======================================

    if (monto > cuenta.saldo) {

      this.errorRecarga =
        'No tenés fondos suficientes en la cuenta bancaria simulada.';

      return;
    }

    //======================================
    // Identificador único de la operación
    //======================================

    if (
      !this.codigoOperacionRecarga ||
      this.montoOperacionPendiente !== monto
    ) {

      this.codigoOperacionRecarga = crypto.randomUUID();

      this.montoOperacionPendiente = monto;
    }

    const recarga: RecargarDesdeBanco = {

      monto: monto,

      codigoOperacion: this.codigoOperacionRecarga
    };

    //======================================
    // Solicitar transferencia al backend
    //======================================

    this.recargandoSaldo = true;

    this.mensajeRecarga = '';

    this.bancoSimuladoService.recargar(recarga).subscribe({

      next: (billetera) => {

        this.billetera.set(billetera);

        this.recargandoSaldo = false;

        this.mostrarModalRecarga = false;

        this.montoRecarga = null;

        this.codigoOperacionRecarga = null;

        this.montoOperacionPendiente = null;

        this.errorRecarga = '';

        this.mensajeRecarga =
          'Recarga realizada correctamente. ' +
          'El dinero fue transferido desde tu cuenta bancaria simulada.';

        this.cargarBilletera();

        this.cargarMovimientos();

        this.cargarCuentaBancaria();
      },

      error: (error) => {

        console.error(
          'Error al recargar desde el banco simulado:',
          error
        );

        this.recargandoSaldo = false;

        this.errorRecarga =
          error?.error?.mensaje ||
          error?.error?.message ||
          'No se pudo confirmar la recarga. Podés reintentar con el mismo importe.';

        //No se borra codigoOperacionRecarga.
        //Si se reintenta el mismo importe,
        //se conserva el identificador original.
      }

    });
  }


  // =========================================
  // MODAL DE MOVIMIENTOS
  // =========================================

  verTodosLosMovimientos(): void {

    this.mostrarModalMovimientos.set(true);

  }

  cerrarModalMovimientos(): void {

    this.mostrarModalMovimientos.set(false);

  }

  // =========================================
  // VISIBILIDAD DEL SALDO
  // =========================================

  alternarVisibilidadSaldo(): void {

    this.mostrarSaldo.set(!this.mostrarSaldo());

  }

  // =========================================
  // CONSULTAS AUXILIARES
  // =========================================

  hayMovimientos(): boolean {

    return this.movimientos().length > 0;

  }
}
