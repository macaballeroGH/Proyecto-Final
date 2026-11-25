import { EstadoTipoGasto } from "../enums/estadoTipoGasto";

export interface ObtenerTipoGasto {
    idTipoGasto: number;
    nombreGasto: string;
    descripcion: string | null;
    estado: EstadoTipoGasto;
    cantidadMovimientos: number;
}