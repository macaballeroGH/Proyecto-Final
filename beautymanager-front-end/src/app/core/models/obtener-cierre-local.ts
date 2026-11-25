import { EstadoCierreLocal } from '../enums/estadoCierreLocal';

export interface ObtenerCierreLocal {
  idCierreLocal: number;
  inicio: string;
  fin: string;
  motivo: string;
  estado: EstadoCierreLocal;
  fechaCreacion: string;
}