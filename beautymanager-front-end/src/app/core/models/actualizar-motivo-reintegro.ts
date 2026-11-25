import { CausaReintegro } from '../enums/causaReintegro';
import { EstadoMotivoReintegro } from '../enums/estadoMotivoReintegro';

export interface ActualizarMotivoReintegro {
  nombre?: string;
  descripcion?: string | null;
  causaBase?: CausaReintegro;
  estado?: EstadoMotivoReintegro;
}
