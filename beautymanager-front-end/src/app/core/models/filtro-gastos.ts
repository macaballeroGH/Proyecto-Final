import { TipoGastoEnum } from "../enums/tipoGasto";

export interface FiltroGastos {

  fechaDesde?: string;
  fechaHasta?: string;

  // Compatibilidad con el sistema anterior
  nombreGasto?: TipoGastoEnum;

  // Nuevo sistema dinámico
  idTipoGasto?: number;

  montoMinimo?: number;
  montoMaximo?: number;
  ordenarPor?: string;
  sentido?: string;
}