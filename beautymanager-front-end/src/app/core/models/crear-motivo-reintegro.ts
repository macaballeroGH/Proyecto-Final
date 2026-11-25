import { CausaReintegro } from "../enums/causaReintegro";

export interface CrearMotivoReintegro {
  nombre: string;
  descripcion: string | null;
  causaBase: CausaReintegro;
}