import { EstadoCategoriaServicio } from "../enums/estadoCategoriaServicio";
import { Especialidad } from "./obtener-especialidad";

export interface ObtenerCategoriaServicio {
    idCategoria: number;
    nombreCategoria: string;
    descripcion: string | null;
    estado: EstadoCategoriaServicio;
    especialidades?: Especialidad[];
}