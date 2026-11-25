import { MetodoPago } from "../enums/metodoPago";
import { TipoGastoEnum } from "../enums/tipoGasto";


export interface CrearGasto {
    
    fechaGasto: string;
    monto: number;
    descripcion: string;
    metodoPago: MetodoPago;

    // Compatibilidad con el sistema anterior
    nombreGasto?: TipoGastoEnum | null;

    // Nuevo sistema dinámico
    idTipoGasto?: number | null;
}