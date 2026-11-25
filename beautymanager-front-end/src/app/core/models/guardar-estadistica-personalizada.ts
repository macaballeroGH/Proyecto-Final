import { DimensionEstadisticaPersonalizada } from "../enums/dimensionEstadisticaPersonalizada";
import { MetricaEstadisticaPersonalizada } from "../enums/metricaEstadisticaPersonalizada";
import { TipoGraficoEstadistica } from "../enums/tipoGraficoEstadistica";

export interface GuardarEstadisticaPersonalizada {
  nombre: string;
  descripcion: string;
  metrica: MetricaEstadisticaPersonalizada;
  dimension: DimensionEstadisticaPersonalizada;
  tipoGrafico: TipoGraficoEstadistica;
  idCategoriaServicio: number | null;
  idServicio: number | null;
  idEmpleado: number | null;
}