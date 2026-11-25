import { EstadoEspecialidad } from '../enums/estadoEspecialidad';

export interface ActualizarEspecialidad {
    nombre?: string;
    descripcion?: string;
    estado?: EstadoEspecialidad;
}