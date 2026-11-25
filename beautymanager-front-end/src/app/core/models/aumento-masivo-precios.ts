export interface AumentoMasivoPrecios {

  porcentaje: number;

  idsProductos: number[];

  preciosEsperados?: Record<number, number>;
}