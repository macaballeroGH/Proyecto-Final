import { EstadoTipoGasto } from "../enums/estadoTipoGasto";

export interface ActualizarTipoGasto {
    nombreGasto?: string;
    descripcion?: string;
    estado?: EstadoTipoGasto;
}