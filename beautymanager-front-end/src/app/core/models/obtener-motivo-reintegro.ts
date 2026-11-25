import { CausaReintegro } from '../enums/causaReintegro';
import { EstadoMotivoReintegro } from '../enums/estadoMotivoReintegro';

export interface ObtenerMotivoReintegro {
  idMotivoReintegro: number;
  nombre: string;
  descripcion: string | null;
  causaBase: CausaReintegro;
  estado: EstadoMotivoReintegro;
}