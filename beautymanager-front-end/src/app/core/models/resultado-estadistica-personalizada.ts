import { DimensionEstadisticaPersonalizada } from "../enums/dimensionEstadisticaPersonalizada";
import { MetricaEstadisticaPersonalizada } from "../enums/metricaEstadisticaPersonalizada";
import { TipoGraficoEstadistica } from "../enums/tipoGraficoEstadistica";
import { DatoResultadoEstadistica } from "./dato-resultado-estadistica";

export interface ResultadoEstadisticaPersonalizada {
  idEstadistica: number;
  nombre: string;
  metrica: MetricaEstadisticaPersonalizada;
  dimension: DimensionEstadisticaPersonalizada;
  tipoGrafico: TipoGraficoEstadistica;
  fechaInicio: string;
  fechaFin: string;
  total: number;
  datos: DatoResultadoEstadistica[];

totalValor?: number | null;

unidad?: 'DINERO' | 'PROMEDIO' | 'PORCENTAJE' |
        'HORAS_PROMEDIO' | 'MINUTOS' |
        'UNIDADES' | 'CANTIDAD' | null;

}