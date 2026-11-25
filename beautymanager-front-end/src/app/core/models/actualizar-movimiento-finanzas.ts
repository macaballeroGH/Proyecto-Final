import { EstadoMovimiento } from "../enums/estadoMovimiento";
import { MetodoPago } from "../enums/metodoPago";
import { TipoGastoEnum } from "../enums/tipoGasto";
import { TipoMovimiento } from "../enums/tipoMovimiento";

export interface ActualizarMovimientoFinanzas {
    
    fechaGasto: string;
    monto: number;
    tipoMovimiento: TipoMovimiento;
    descripcion: string;
    estado: EstadoMovimiento;

    // Compatibilidad con el sistema anterior
    nombreGasto?: TipoGastoEnum | null;

    // Nuevo sistema dinámico
    idTipoGasto?: number | null;

    idCompra: number | null;
    metodoPago: MetodoPago;
}