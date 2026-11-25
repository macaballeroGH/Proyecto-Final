import { EstadoEspecialidad } from '../enums/estadoEspecialidad';

export interface Especialidad {
    id: number;
    nombre: string;
    descripcion: string | null;
    estado: EstadoEspecialidad;
}
