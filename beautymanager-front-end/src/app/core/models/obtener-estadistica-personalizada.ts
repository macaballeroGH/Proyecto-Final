import { GuardarEstadisticaPersonalizada } from "./guardar-estadistica-personalizada";

export interface ObtenerEstadisticaPersonalizada
  extends GuardarEstadisticaPersonalizada {
  id: number;
  activo: boolean;
  fechaCreacion: string;
}