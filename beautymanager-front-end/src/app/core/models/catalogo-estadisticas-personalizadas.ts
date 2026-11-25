import { DimensionEstadisticaPersonalizada } from "../enums/dimensionEstadisticaPersonalizada";
import { MetricaEstadisticaPersonalizada } from "../enums/metricaEstadisticaPersonalizada";

export type CatalogoEstadisticasPersonalizadas =
  Partial<Record<
    MetricaEstadisticaPersonalizada,
    DimensionEstadisticaPersonalizada[]
  >>;